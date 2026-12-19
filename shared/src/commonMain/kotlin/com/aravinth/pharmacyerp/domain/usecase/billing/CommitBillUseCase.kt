package com.aravinth.pharmacyerp.domain.usecase.billing

import com.aravinth.pharmacyerp.domain.model.accounting.JournalEntry
import com.aravinth.pharmacyerp.domain.model.accounting.JournalLine
import com.aravinth.pharmacyerp.domain.model.accounting.SourceTransactionType
import com.aravinth.pharmacyerp.domain.model.billing.Bill
import com.aravinth.pharmacyerp.domain.model.billing.PaymentMode
import com.aravinth.pharmacyerp.domain.model.billing.PosSalesAccounts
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

class CommitBillUseCase(
    private val batchRepository: BatchRepository,
    private val stockLogRepository: StockLogRepository,
    private val crmRepository: CrmRepository,
    private val billRepository: BillingRepository,
    private val accountingRepository: AccountingRepository,
    private val validateScheduleCompliance: ValidateScheduleComplianceUseCase,
    private val paymentValidate: ValidatePaymentUseCase
) {
    suspend operator fun invoke(
        bill: Bill,
        posSalesAccounts: PosSalesAccounts,
        currentEpochDays: Long,
        timestampEpochMillis: Long,
        isPinOverrideVerified: Boolean = false
    ): Result<Long> {
        if(bill.invoiceNumber.isBlank()) return Result.failure(IllegalArgumentException("The invoice number cannot be blank"))
        if(bill.billedAtIso.isBlank()) return Result.failure(IllegalArgumentException("Billed date is empty"))
        if(bill.dispatcherId.isBlank()) return Result.failure(IllegalArgumentException("Dispatcher Id is mandatory"))
        if(bill.items.isEmpty()) return Result.failure(IllegalArgumentException("No item is added"))

        bill.items.forEach { item ->
            if(item.quantity <= 0) return Result.failure(IllegalArgumentException("An item's quantity cannot be zero or negative"))
            if(item.mrp < 0.0) return Result.failure(IllegalArgumentException("MRP cannot be less than zero"))
            if(item.lineTotal < 0.0) return Result.failure(IllegalArgumentException("Line total cannot be less than zero"))
        }

        val roundedNetPayable = bill.netPayable.roundToPaise()
        if(roundedNetPayable <= 0.0) return Result.failure(IllegalArgumentException("Net payable amount cannot be zero or negative"))

        val roundedCgst = bill.cgstAmount.roundToPaise()
        val roundedSgst = bill.sgstAmount.roundToPaise()
        if(roundedCgst < 0.0 || roundedSgst < 0.0) return Result.failure(IllegalArgumentException("Tax amounts cannot be negative"))

        val roundedSalesRevenue = (roundedNetPayable - roundedCgst - roundedSgst).roundToPaise()
        if(roundedSalesRevenue < 0.0) return Result.failure(IllegalArgumentException("Sales revenue cannot be negative"))

        validateScheduleCompliance(bill.items, bill.schComplianceDetails).getOrElse { return Result.failure(it)}

        val customer = bill.customerId?.let { id ->
            crmRepository.getCustomerById(id) ?: return Result.failure(IllegalArgumentException("Customer Id not found"))
        }

        val paymentResult = paymentValidate(
            billTotal = roundedNetPayable,
            payments = bill.paymentSplits,
            hasLinkedCustomer = customer != null,
            customerCurrentDue = customer?.creditDue ?: 0.0,
            customerCreditLimit = customer?.creditLimit ?: 0.0,
            isPinOverrideVerified = isPinOverrideVerified
        ).getOrElse { return Result.failure(it) }

        val verifiedBatches = mutableListOf<Pair<Batch, Int>>()
        for( (batchId, lines) in bill.items.groupBy {it.batchId} ) {
            val batch = batchRepository.getBatchById(batchId) ?: return Result.failure(
                IllegalArgumentException("Batch not found")
            )

            if (batch.isQuarantined) {
                return Result.failure(IllegalArgumentException("Batch ${batch.batchNumber} is Quarantined"))
            }

            if (batch.expiryDateEpochDays <= currentEpochDays) {
                return Result.failure(IllegalArgumentException("Batch ${batch.batchNumber} is Expired"))
            }

            val requiredQty = lines.sumOf { it.quantity }
            if (batch.currentStock < requiredQty) {
                return Result.failure(IllegalArgumentException("Insufficient stock in batch ${batch.batchNumber}"))
            }
            verifiedBatches.add(batch to requiredQty)
        }

        val grossCash = bill.paymentSplits.filter { it.mode == PaymentMode.CASH}
            .sumOf { it.amount }.roundToPaise()
        val netCash = (grossCash - paymentResult.changeDue).roundToPaise()

        val digitalAmount = bill.paymentSplits.filter { it.mode == PaymentMode.UPI || it.mode == PaymentMode.CARD}
            .sumOf { it.amount }.roundToPaise()

        val khataAmount = paymentResult.khataAmount

        val journalLines = buildList {
            //Debits: (cash comes in, UPI amount adds to bank, debtor's khata)
            if(netCash > 0.0) {
                add(
                    JournalLine(
                        accountId = posSalesAccounts.cash.id,
                        accountName = posSalesAccounts.cash.name,
                        debitAmount = netCash
                    )
                )
            }
            if(digitalAmount > 0.0) {
                add(
                    JournalLine(
                        accountId = posSalesAccounts.bankDigital.id,
                        accountName = posSalesAccounts.bankDigital.name,
                        debitAmount = digitalAmount
                    )
                )
            }
            if(khataAmount > 0.0) {
                add(
                    JournalLine(
                        accountId = posSalesAccounts.khataReceivable.id,
                        accountName = posSalesAccounts.khataReceivable.name,
                        debitAmount = khataAmount
                    )
                )
            }

            //Credits: (revenue, taxes)
            if(roundedSalesRevenue > 0.0) {
                 add(
                     JournalLine(
                         accountId = posSalesAccounts.salesRevenue.id,
                         accountName = posSalesAccounts.salesRevenue.name,
                         creditAmount = roundedSalesRevenue
                         )
                 )
            }
            if(roundedCgst > 0.0) {
                add(
                    JournalLine(
                        accountId = posSalesAccounts.outputCgst.id,
                        accountName = posSalesAccounts.outputCgst.name,
                        creditAmount = roundedCgst
                    )
                )
            }
            if(roundedSgst > 0.0) {
                add(
                    JournalLine(
                        accountId = posSalesAccounts.outputSgst.id,
                        accountName = posSalesAccounts.outputSgst.name,
                        creditAmount = roundedSgst
                    )
                )
            }
        }

        val totalDebit = journalLines.sumOf { it.debitAmount }.roundToPaise()
        val totalCredit = journalLines.sumOf { it.creditAmount }.roundToPaise()
        if(totalDebit != totalCredit) {
            return Result.failure(IllegalArgumentException("Unbalanced journal entry: debit=$totalDebit credit=$totalCredit"))
        }

            for((batch, requiredQty) in verifiedBatches) {
                batchRepository.updateQuantity(batch.id, batch.currentStock - requiredQty)
                stockLogRepository.insertStockLog(
                    StockLog(
                        itemId = batch.itemId,
                        batchId = batch.id,
                        timeStampEpochMillis = timestampEpochMillis,
                        stockEventType = EventType.POS_BILLING,
                        operatorName = bill.dispatcherId,
                        voucherRef = bill.invoiceNumber,
                        batchNumber = batch.batchNumber,
                        quantityShift = -requiredQty.toDouble()
                    )
                )
            }

        val savedBillId = billRepository.saveBill(
            bill.copy(
                netPayable = roundedNetPayable,
                cgstAmount = roundedCgst,
                sgstAmount = roundedSgst
            )
        )

        if(customer != null) {
           val updatedCreditDue = (customer.creditDue + paymentResult.khataAmount).roundToPaise()
           crmRepository.upsertCustomer(
               customer.copy(creditDue = updatedCreditDue,
                   totalLifetimeValue = (customer.totalLifetimeValue + roundedNetPayable).roundToPaise()
               )
           )
            val khataNote = if(paymentResult.khataAmount > 0.0) " (Khata due: ₹${paymentResult.khataAmount})" else ""
            val interactionLog = InteractionLog(
                 customerId = customer.id,
                 type = InteractionType.NOTE,
                 message = "Bill #${bill.invoiceNumber} | Total: ₹$roundedNetPayable$khataNote",
                 timestampEpochMillis = timestampEpochMillis
            )
          crmRepository.addInteractionLog(interactionLog)
        }

        accountingRepository.postJournalEntry(
            JournalEntry(
                 voucherNumber = "JV-${bill.invoiceNumber}",
                 sourceType = SourceTransactionType.POS_SALE,
                 sourceReferenceId = savedBillId.toString(),
                 narration = "Bill #${bill.invoiceNumber} | Total: ₹${roundedNetPayable}",
                 entryDateIso = bill.billedAtIso,
                 lines = journalLines
            )
        )

        return Result.success(savedBillId)
    }
}