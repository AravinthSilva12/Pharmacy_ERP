package com.aravinth.pharmacyerp.domain.usecase.accounting

import com.aravinth.pharmacyerp.domain.model.accounting.Account
import com.aravinth.pharmacyerp.domain.model.accounting.JournalEntry
import com.aravinth.pharmacyerp.domain.model.accounting.JournalLine
import com.aravinth.pharmacyerp.domain.model.accounting.PayableStatus
import com.aravinth.pharmacyerp.domain.model.accounting.SourceTransactionType
import com.aravinth.pharmacyerp.domain.model.accounting.SupplierPaymentMode
import com.aravinth.pharmacyerp.domain.model.billing.RBACUsers
import com.aravinth.pharmacyerp.domain.repository.accounting.AccountingRepository
import com.aravinth.pharmacyerp.util.roundToPaise
import kotlinx.datetime.LocalDate

class SettleSupplierPaymentUseCase(
    private val accountingRepository: AccountingRepository,
    private val postJournalEntryUseCase: PostJournalEntryUseCase
) {
    suspend operator fun invoke(
        payableId: Long,
        paymentAmount: Double,
        supplierPaymentMode: SupplierPaymentMode,
        paymentDateIso: String,
        voucherNumber: String,
        accountsPayableAccount: Account,
        cashAccount: Account,
        bankAccount: Account,
        operatorRole: RBACUsers,
        isPinOverrideVerified: Boolean = false
        ): Result<Long> {

//RBACK check:
        when(operatorRole) {
            RBACUsers.OWNER -> Unit
            RBACUsers.MANAGER, RBACUsers.CASHIER -> {
                if(!isPinOverrideVerified) {
                    return Result.failure(IllegalArgumentException("Owner PIN approval required to settle supplier payment"))
                }
            }
            RBACUsers.DISPATCHER, RBACUsers.OTHERS -> {
                return Result.failure(IllegalArgumentException("Role $operatorRole cannot settle supplier payment"))
            }
        }

//Date check:
val trimmedDate = paymentDateIso.trim()
if(trimmedDate.isBlank()) {
    return Result.failure(IllegalArgumentException("Payment Date is required"))
}
try {
    LocalDate.parse(trimmedDate)
} catch(_: IllegalArgumentException) {
    return Result.failure(IllegalArgumentException("Payment date must be in YYYY-MM-DD format"))
}

//Voucher number check:
val trimmedVoucher = voucherNumber.trim()
if(trimmedVoucher.isBlank()) {
    return Result.failure(IllegalArgumentException("Voucher number is required"))
}

//Payment check:
val roundedPayment = paymentAmount.roundToPaise()
if(!paymentAmount.isFinite() || roundedPayment <= 0.0) {
    return Result.failure(IllegalArgumentException("Payment amount cannot be zero or negative"))
}

//Fetching supplier payable with payableId:
val supplierDetail =
  accountingRepository.getSupplierPayableById(payableId) ?: return Result.failure(IllegalArgumentException("Payable not found"))

//Payment status cross-checking:
if(supplierDetail.status == PayableStatus.SETTLED) {
    return Result.failure(IllegalStateException("Payable is already settled (No remaining balance)"))
}

//Current Balance check:
val currentBalance = (supplierDetail.totalAmount - supplierDetail.paidAmount).roundToPaise().coerceAtLeast(0.0)
if(currentBalance <= 0.0) {
    return Result.failure(IllegalArgumentException("No remaining balance on this payable"))
}
if(roundedPayment > currentBalance ) {
    return Result.failure(IllegalArgumentException("Payment ₹$paymentAmount exceeds balance ₹$currentBalance"))
}

//Credit account selection based on payment mode:
val creditAccount = when (supplierPaymentMode) {
    SupplierPaymentMode.CASH -> cashAccount
    SupplierPaymentMode.UPI, SupplierPaymentMode.CARD, SupplierPaymentMode.BANK_TRANSFER -> bankAccount
}

val journalEntry = JournalEntry(
    voucherNumber = trimmedVoucher,
    sourceType = SourceTransactionType.VENDOR_PAYMENT,
    sourceReferenceId = supplierDetail.id.toString(),
    narration = "Supplier payment to ${supplierDetail.vendorName} (Inv #${supplierDetail.invoiceNumber}) via $supplierPaymentMode",
    entryDateIso = trimmedDate,
    lines = listOf(
        JournalLine(
            accountId = accountsPayableAccount.id,
            accountName = accountsPayableAccount.name,
            debitAmount = roundedPayment
        ),
        JournalLine(
            accountId = creditAccount.id,
            accountName = creditAccount.name,
            creditAmount = roundedPayment
        )
    )
)

val journalEntryId = postJournalEntryUseCase(journalEntry)
    .getOrElse { return Result.failure(it) }

val newPaidAmount = (supplierDetail.paidAmount + roundedPayment).roundToPaise()
val remainingAfter = (supplierDetail.totalAmount - newPaidAmount).roundToPaise()
val newStatus = if (remainingAfter <= 0.0) {
    PayableStatus.SETTLED
} else {
    supplierDetail.status
}

accountingRepository.upsertSupplierPayable(
    supplierDetail.copy(
        paidAmount = newPaidAmount,
        status = newStatus
    )
)

        return Result.success(journalEntryId)
    }
}