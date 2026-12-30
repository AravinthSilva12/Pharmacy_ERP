package com.aravinth.pharmacyerp.domain.usecase.accounting

import com.aravinth.pharmacyerp.domain.model.accounting.AccountingDashboardSummary
import com.aravinth.pharmacyerp.domain.model.accounting.PayableStatus
import com.aravinth.pharmacyerp.domain.repository.accounting.AccountingRepository
import com.aravinth.pharmacyerp.domain.repository.crm.CrmRepository
import com.aravinth.pharmacyerp.util.roundToPaise
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class SummaryDashboardUseCase(
    private val accountingRepository: AccountingRepository,
    private val crmRepository: CrmRepository
) {
    operator fun invoke(
        todayIso: String,
        cashAccountId: Long,
        bankAccountId: Long
    ): Flow<AccountingDashboardSummary>
    {
        val targetDate = todayIso.trim()

        return combine(
            accountingRepository.getSupplierPayables(),
            accountingRepository.getJournalEntries(),
            crmRepository.getCustomers()
        ) { payables, journalEntries, customers ->
        val pendingPayables = payables.filter { it.status != PayableStatus.SETTLED }.sumOf { (it.totalAmount - it.paidAmount).coerceAtLeast(0.0) }.roundToPaise()
        val pendingReceivables = customers.sumOf { (it.creditDue.coerceAtLeast(0.0)) }.roundToPaise()
        val todayEntries = journalEntries.filter { it.entryDateIso == targetDate }
        val todayLines = todayEntries.flatMap { it.lines }
        val cashInDrawer = todayLines.filter { it.accountId == cashAccountId }.sumOf { it.debitAmount - it.creditAmount }.roundToPaise()
        val todayUpiCardTotal = todayLines.filter { it.accountId == bankAccountId }.sumOf { it.debitAmount - it.creditAmount }.roundToPaise()

        val netCashInFlow = (cashInDrawer + todayUpiCardTotal).roundToPaise()

            AccountingDashboardSummary(
               cashInDrawer = cashInDrawer,
                todayUpiCardTotal = todayUpiCardTotal,
                pendingPayablesTotal = pendingPayables,
                pendingReceivablesTotal = pendingReceivables,
                grossRevenue = 0.0,
                cogsTotal = 0.0,
                grossProfit = 0.0,
                netCashInflow = netCashInFlow
            )
        }
    }
}