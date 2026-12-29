package com.aravinth.pharmacyerp.domain.usecase.accounting

import com.aravinth.pharmacyerp.domain.model.accounting.AccountingReceivable
import com.aravinth.pharmacyerp.domain.model.accounting.CustomerReceivable
import com.aravinth.pharmacyerp.domain.model.accounting.ReceivableStatus
import com.aravinth.pharmacyerp.domain.repository.crm.CrmRepository
import com.aravinth.pharmacyerp.util.roundToPaise
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetAccountingReceivableUseCase(
    private val crmRepository: CrmRepository
) {
    operator fun invoke(
        searchQuery: String = "",
        statusFilter: ReceivableStatus? = null,
        includeSettled: Boolean = false
    ): Flow<AccountingReceivable> {
        val query = searchQuery.trim()

     return crmRepository.getCustomers().map { customers ->
            val receivableItems = customers.map { customer ->
                val outstanding = customer.creditDue.roundToPaise().coerceAtLeast(0.0)
                val limit = customer.creditLimit.roundToPaise().coerceAtLeast(0.0)

                val status = when {
                    outstanding <= 0.0 -> ReceivableStatus.SETTLED
                    limit > 0.0 && outstanding > limit -> ReceivableStatus.OVER_DUE //The logic is not clear yet to me
                    else -> ReceivableStatus.ACTIVE
                }

                CustomerReceivable(
                    customerId = customer.id,
                    customerName = customer.name,
                    contactPhone = customer.contactPhone,
                    lastBillInvoiceNo = "",
                    creditLimit = limit,
                    outstandingAmount = outstanding,
                    status = status
                )
            }

         val totalReceivable = receivableItems.sumOf { it.outstandingAmount }.roundToPaise()
         val overdueAmount = receivableItems.filter { it.status == ReceivableStatus.OVER_DUE }.sumOf { it.outstandingAmount }.roundToPaise()
         val activeCustomerCount = receivableItems.count { it.status != ReceivableStatus.SETTLED }

         val filteredItems = receivableItems.filter { item ->
             val matchesSettled = includeSettled || item.status != ReceivableStatus.SETTLED
             val matchesStatus = statusFilter == null || item.status == statusFilter
             val matchesQuery = query.isBlank() ||
                     item.customerName.contains(query, ignoreCase = true) ||
                     item.contactPhone.contains(query)
             matchesSettled && matchesStatus && matchesQuery
         }.sortedByDescending { it.outstandingAmount }

         AccountingReceivable(
             items = filteredItems,
             totalReceivable = totalReceivable,
             overdueAmount = overdueAmount,
             availableCreditNotes = 0.0,
             activeCustomerCount = activeCustomerCount
         )
     }

    }
}