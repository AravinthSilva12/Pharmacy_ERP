package com.aravinth.pharmacyerp.domain.usecase.accounting

import com.aravinth.pharmacyerp.domain.model.accounting.AccountingPayable
import com.aravinth.pharmacyerp.domain.model.accounting.AgingBucket
import com.aravinth.pharmacyerp.domain.model.accounting.PayableItem
import com.aravinth.pharmacyerp.domain.model.accounting.PayableStatus
import com.aravinth.pharmacyerp.domain.repository.accounting.AccountingRepository
import com.aravinth.pharmacyerp.util.roundToPaise
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

class GetAccountingPayablesUseCase(
    private val accountingRepository: AccountingRepository
) {
    operator fun invoke(
        todayIso: String,
        statusFilter: PayableStatus? = null,
        searchQuery: String = ""
    ): Flow<AccountingPayable> {
        val today = LocalDate.parse(todayIso)

        return accountingRepository.getSupplierPayables().map { payables ->
            val payableItems = payables.map { payable ->
                val balance =
                    (payable.totalAmount - payable.paidAmount).roundToPaise().coerceAtLeast(0.0)
                val grnDate = LocalDate.parse(payable.grnDateIso)
                val dueDate = LocalDate.parse(payable.dueDateIso)
                val agingDays = grnDate.daysUntil(today).coerceAtLeast(0)
                val daysUntilDue = today.daysUntil(dueDate)
                val agingBucket = when (agingDays) {
                    in 0..30 -> AgingBucket.DAYS_0_TO_30
                    in 31..60 -> AgingBucket.DAYS_31_TO_60
                    in 61..90 -> AgingBucket.DAYS_61_TO_90
                    else -> AgingBucket.DAYS_90_PLUS
                }
                val effectiveStatus = when {
                    balance <= 0.0 -> PayableStatus.SETTLED
                    daysUntilDue < 0 -> PayableStatus.OVER_DUE
                    daysUntilDue in 0..7 -> PayableStatus.DUE_IN_WEEK
                    else -> PayableStatus.PENDING
                }

                PayableItem(
                    payable = payable,
                    balance = balance,
                    agingDays = agingDays,
                    agingBucket = agingBucket,
                    effectiveStatus = effectiveStatus
                )
            }

            val unpaidItems = payableItems.filter { it.effectiveStatus != PayableStatus.SETTLED }

            val totalPayable = unpaidItems.sumOf { it.balance }.roundToPaise()
            val overdueAmount = unpaidItems.filter { it.effectiveStatus == PayableStatus.OVER_DUE }
                .sumOf { it.balance }.roundToPaise()
            val bucketTotals = AgingBucket.entries.associateWith { bucket ->
                unpaidItems.filter { it.agingBucket == bucket }.sumOf { it.balance }.roundToPaise()
            }

            val query = searchQuery.trim()
            val filteredItems = payableItems.filter { item ->
                val matchesStatus = (statusFilter == null) || (item.effectiveStatus == statusFilter)

                val matchesQuery =
                    query.isBlank() || item.payable.vendorName.contains(query, ignoreCase = true) ||
                            item.payable.invoiceNumber.contains(query, ignoreCase = true)
                matchesStatus && matchesQuery
            }

            val sortedUnpaid = filteredItems.filter {
                it.effectiveStatus != PayableStatus.SETTLED
            }.sortedBy { it.payable.dueDateIso }

            val sortedSettled = filteredItems.filter {
                it.effectiveStatus == PayableStatus.SETTLED
            }.sortedByDescending { it.payable.dueDateIso }

            val sortedItems = sortedUnpaid + sortedSettled

            AccountingPayable(
                items = sortedItems,
                totalPayable = totalPayable,
                overdueAmount = overdueAmount,
                bucketTotals = bucketTotals,
            )
        }
    }
}
