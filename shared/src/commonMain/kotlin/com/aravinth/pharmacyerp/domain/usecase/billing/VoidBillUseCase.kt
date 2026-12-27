package com.aravinth.pharmacyerp.domain.usecase.billing

import com.aravinth.pharmacyerp.domain.model.accounting.JournalEntry
import com.aravinth.pharmacyerp.domain.model.accounting.JournalLine
import com.aravinth.pharmacyerp.domain.model.accounting.SourceTransactionType
import com.aravinth.pharmacyerp.domain.model.billing.BillStatus
import com.aravinth.pharmacyerp.domain.model.billing.PaymentMode
import com.aravinth.pharmacyerp.domain.model.billing.RBACUsers
import com.aravinth.pharmacyerp.domain.model.crm.InteractionLog
import com.aravinth.pharmacyerp.domain.model.crm.InteractionType
import com.aravinth.pharmacyerp.domain.model.inventory.Batch
import com.aravinth.pharmacyerp.domain.model.inventory.EventType
import com.aravinth.pharmacyerp.domain.model.inventory.StockLog
import com.aravinth.pharmacyerp.domain.repository.accounting.AccountingRepository
import com.aravinth.pharmacyerp.domain.repository.billing.BillingRepository
import com.aravinth.pharmacyerp.domain.repository.crm.CrmRepository
import com.aravinth.pharmacyerp.domain.repository.inventory.BatchRepository
import com.aravinth.pharmacyerp.domain.repository.inventory.StockLogRepository
import com.aravinth.pharmacyerp.util.roundToPaise
import kotlinx.coroutines.flow.first

class VoidBillUseCase(
    private val billingRepository: BillingRepository,
    private val accountingRepository: AccountingRepository,
    private val crmRepository: CrmRepository,
    private val batchRepository: BatchRepository,
    private val stockLogRepository: StockLogRepository
) {
    suspend operator fun invoke(
        billId: Long,
        operatorId: String,
        operatorRole: RBACUsers,
        reason: String,
        voidedAtIso: String,
        timestampEpochMillis: Long,
        isPinOverrideVerified: Boolean = false
    ): Result<Long> {

        //String fields blank check:
        if(operatorId.isBlank()) {
            return Result.failure(IllegalArgumentException("Operator Id is required"))
        }
        if(reason.isBlank()) {
            return Result.failure(IllegalArgumentException("Reason for the bill void is not mentioned"))
        }
        if(voidedAtIso.isBlank()) {
            return Result.failure(IllegalArgumentException("Voided time is not recorded or mentioned"))
        }

        //RBAC based PIN check:
        when(operatorRole) {
            RBACUsers.OWNER, RBACUsers.MANAGER -> Unit
            RBACUsers.CASHIER -> if(!isPinOverrideVerified) return Result.failure(IllegalArgumentException("PIN approval required from the Owner or Manager"))
            RBACUsers.DISPATCHER, RBACUsers.OTHERS -> return Result.failure(IllegalArgumentException("Access not granted"))
        }

        //Fetch Bill:
        val bill = billingRepository.getBillById(billId) ?: return Result.failure(IllegalArgumentException("Bill not found"))

        if(bill.status != BillStatus.COMPLETED) {
            return Result.failure(IllegalStateException("Only a bill that has status of 'COMPLETED' is eligible for voiding"))
        }

        //Fetch Batches:
        val verifiedBatches = mutableListOf<Pair<Batch, Int>>()
        for([batchId, lines] in bill.items.groupBy { it.batchId }) {
            val batch = batchRepository.getBatchById(batchId) ?: return Result.failure(IllegalArgumentException("Batch not found (id=$batchId)"))
            val restoredQty = lines.sumOf { it.quantity }
            verifiedBatches.add(batch to restoredQty)
        }

        //Fetch Customer:
        val customer = bill.customerId?.let { id ->
            crmRepository.getCustomerById(id) ?: return Result.failure(IllegalArgumentException("Customer not found (id=$id)"))
        }

        //Amounts reversal:
        val khataToReverse = bill.paymentSplits.filter { it.mode == PaymentMode.KHATA }.sumOf { it.amount }.roundToPaise()
        val roundedBillTotal = bill.netPayable.roundToPaise()

        val updatedCreditDue = if(customer != null) {
            (customer.creditDue - khataToReverse).roundToPaise().coerceAtLeast(0.0)
        } else 0.0

        val updatedLifetimeValue = if(customer != null) {
            (customer.totalLifetimeValue - roundedBillTotal).roundToPaise().coerceAtLeast(0.0)
        } else 0.0

        //Journal Entry reversal:
        val originalEntry = accountingRepository.getJournalEntries()
            .first().find { entry ->
                        entry.sourceReferenceId == bill.id.toString() &&
                        entry.sourceType == SourceTransactionType.POS_SALE &&
                        entry.voucherNumber == "JV-${bill.invoiceNumber}"
            } ?: return Result.failure(IllegalStateException("Original journal entry not found for bill #${bill.invoiceNumber}"))

        val reversedLines = originalEntry.lines.map { line ->
            JournalLine(
                accountId = line.accountId,
                accountName = line.accountName,
                debitAmount = line.creditAmount,
                creditAmount = line.debitAmount
            )
        }
        if(reversedLines.isEmpty()) {
            return Result.failure(IllegalStateException("Original journal entry has no lines"))
        }

        //Debit and Credit balance check:
        val totalDebit = reversedLines.sumOf { it.debitAmount }.roundToPaise()
        val totalCredit = reversedLines.sumOf { it.creditAmount }.roundToPaise()
        if(totalDebit != totalCredit) {
            return Result.failure(IllegalStateException("Unbalanced reversal entry found"))
        }

        billingRepository.updateBillStatus(billId = bill.id, billStatus = BillStatus.VOIDED)
        for([batch, restoredQty] in verifiedBatches) {
           batchRepository.updateQuantity(batch.id, batch.currentStock + restoredQty)
           stockLogRepository.insertStockLog(
               StockLog(
                  itemId = batch.itemId,
                  batchId = batch.id,
                   timeStampEpochMillis = timestampEpochMillis,
                   stockEventType = EventType.VOID_BILL,
                   operatorName = operatorId,
                   voucherRef = bill.invoiceNumber,
                   batchNumber = batch.batchNumber,
                   quantityShift = restoredQty.toDouble()
               )
           )
        }

        if(customer != null) {
            crmRepository.upsertCustomer(
                customer.copy(
                    creditDue = updatedCreditDue,
                    totalLifetimeValue = updatedLifetimeValue
                )
            )

            val khataNote: String = if(khataToReverse > 0.0) " (Khata reversed: ₹$khataToReverse)" else ""

                crmRepository.addInteractionLog(
                    InteractionLog(
                        customerId = customer.id,
                        type = InteractionType.NOTE,
                        message = "Voided Bill #${bill.invoiceNumber} | Reversed: ₹$roundedBillTotal | Reason: $reason",
                        timestampEpochMillis = timestampEpochMillis
                    )
                )
        }

       val reversedEntryId = accountingRepository.postJournalEntry(
           JournalEntry(
               voucherNumber = "REV-${bill.invoiceNumber}",
               sourceType = SourceTransactionType.BILL_VOID,
               sourceReferenceId = bill.id.toString(),
               narration = "Void Bill #${bill.invoiceNumber} | Reason: $reason | By: $operatorId",
               entryDateIso = voidedAtIso,
               lines = reversedLines
           )
       )

       return Result.success(reversedEntryId)
    }
}