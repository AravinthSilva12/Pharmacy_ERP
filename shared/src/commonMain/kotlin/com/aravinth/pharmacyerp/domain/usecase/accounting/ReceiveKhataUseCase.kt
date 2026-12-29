package com.aravinth.pharmacyerp.domain.usecase.accounting

import com.aravinth.pharmacyerp.domain.model.accounting.Account
import com.aravinth.pharmacyerp.domain.model.billing.PaymentMode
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
        if(paymentAmount.isFinite() && paymentAmount > 0.0) {
            val roundedAmount = paymentAmount.roundToPaise()
        }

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
        if(timestampEpochMillis > 0L) {
            return Result.failure(IllegalArgumentException("Time stamp cannot be greater than zero"))
        }

    }
}