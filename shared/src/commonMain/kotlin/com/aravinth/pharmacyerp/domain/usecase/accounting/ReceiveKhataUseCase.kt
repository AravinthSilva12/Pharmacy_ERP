package com.aravinth.pharmacyerp.domain.usecase.accounting

import com.aravinth.pharmacyerp.domain.model.accounting.Account
import com.aravinth.pharmacyerp.domain.model.accounting.JournalEntry
import com.aravinth.pharmacyerp.domain.model.accounting.JournalLine
import com.aravinth.pharmacyerp.domain.model.accounting.SourceTransactionType
import com.aravinth.pharmacyerp.domain.model.billing.PaymentMode
import com.aravinth.pharmacyerp.domain.model.billing.PaymentMode.CARD
import com.aravinth.pharmacyerp.domain.model.billing.PaymentMode.CASH
import com.aravinth.pharmacyerp.domain.model.billing.PaymentMode.UPI
import com.aravinth.pharmacyerp.domain.model.crm.InteractionLog
import com.aravinth.pharmacyerp.domain.model.crm.InteractionType
import com.aravinth.pharmacyerp.domain.repository.crm.CrmRepository
import com.aravinth.pharmacyerp.util.roundToPaise
import kotlinx.datetime.LocalDate

class ReceiveKhataUseCase(
    private val crmRepository: CrmRepository,
    private val postJournalEntryUseCase: PostJournalEntryUseCase
) {
    suspend operator fun invoke(
        customerId: Long,
        paymentAmount: Double,
        paymentMode: PaymentMode,
        paymentDateIso: String,
        timestampEpochMillis: Long,
        voucherNumber: String,
        accountsReceivableAccount: Account,
        cashAccount: Account,
        bankAccount: Account,
        note: String = ""
        ): Result<Long> {

        //CustomerId check:
        if(customerId <= 0L) {
            return Result.failure(IllegalArgumentException("Customer Id not found"))
        }

        //Rounding payment after check:
        if(!paymentAmount.isFinite() || paymentAmount <= 0.0) {
            return Result.failure(IllegalArgumentException("Payment must be finite and cannot be zero or negative"))
        }
        val roundedAmount = paymentAmount.roundToPaise()

        //Parsing PaymentDateIso after check:
        val trimmedDate = paymentDateIso.trim()
        if(trimmedDate.isBlank()) {
            return Result.failure(IllegalArgumentException("Payment date is required"))
        }
        try {
          LocalDate.parse(trimmedDate)
        } catch(_:IllegalArgumentException) {
            return Result.failure(IllegalArgumentException("Payment date must be in YYYY-MM-DD format"))
        }

        //VoucherNumber check:
        val trimmedVoucher = voucherNumber.trim()
        if(trimmedVoucher.isBlank()) {
            return Result.failure(IllegalArgumentException("Voucher number is required"))
        }

        //TimestampEpochMillis check:
        if(timestampEpochMillis <= 0L) {
            return Result.failure(IllegalArgumentException("Timestamp must be greater than zero"))
        }

        //Fetching the customer:
        val customer = crmRepository.getCustomerById(customerId) ?: return Result.failure(IllegalArgumentException("Customer not found for the customerId: $customerId"))
        val currentDue = customer.creditDue.roundToPaise()
        if (currentDue <= 0.0) {
            return Result.failure(IllegalArgumentException("Credit due cannot be zero or negative"))
        }
        if (roundedAmount <= 0.0) {
           return Result.failure(IllegalArgumentException("Total amount cannot be zero or less than zero"))
        }
        if (roundedAmount > currentDue) {
            return Result.failure(IllegalArgumentException("Total amount cannot exceed the due amount"))
        }

        //Journal Entry:
        val debitAccount = when (paymentMode) {
            CASH -> cashAccount
            CARD, UPI -> bankAccount
            PaymentMode.KHATA -> return Result.failure(IllegalArgumentException("Cannot settle Khata balance using KHATA mode"))
            PaymentMode.SPLIT -> return Result.failure(IllegalArgumentException("Split payment is not supported for Khata settlement"))
        }

        val finalNote = note.trim().ifBlank { "Khata payment received via $paymentMode (Voucher: $trimmedVoucher)" }

        val entry = JournalEntry(
            voucherNumber = trimmedVoucher,
            sourceType = SourceTransactionType.KHATA_PAYMENT,
            sourceReferenceId = customer.id.toString(),
            narration = finalNote,
            entryDateIso = trimmedDate,
            lines = listOf(
                JournalLine(
                    accountId = debitAccount.id,
                    accountName = debitAccount.name,
                    debitAmount = roundedAmount
                ),
                JournalLine(
                    accountId = accountsReceivableAccount.id,
                    accountName = accountsReceivableAccount.name,
                    creditAmount = roundedAmount
                )
            )
        )

        val journalEntryId = postJournalEntryUseCase(entry)
            .getOrElse { return Result.failure(it) }

        //Updating new Credit due:
        val updatedDue = (currentDue - roundedAmount).roundToPaise().coerceAtLeast(0.0)
        crmRepository.upsertCustomer(
            customer.copy(
                creditDue = updatedDue
            )
        )
        //updating interaction log:
        crmRepository.addInteractionLog(
            InteractionLog(
                customerId = customerId,
                type = InteractionType.PAYMENT_RECEIVED,
                message = finalNote,
                timestampEpochMillis = timestampEpochMillis
            )
        )
        return Result.success(journalEntryId)
    }
}