package com.aravinth.pharmacyerp.domain.usecase.crm

import com.aravinth.pharmacyerp.domain.model.crm.Customer
import com.aravinth.pharmacyerp.domain.model.crm.CustomerFilter
import com.aravinth.pharmacyerp.domain.repository.crm.CrmRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveFilteredCustomersUseCase(
    private val crmRepository: CrmRepository
) {
    operator fun invoke(
        searchQuery: String = "",
        customerFilter: CustomerFilter = CustomerFilter.ALL
    ): Flow<List<Customer>> {
        val cleanQuery = searchQuery.trim()

        return crmRepository.getCustomers().map { customers ->
            customers
                .filter { customer ->
                    when (customerFilter) {
                        CustomerFilter.ALL -> true
                        CustomerFilter.AR_PENDING -> customer.creditDue > 0.0
                        CustomerFilter.RECENT_BUYERS -> true
                    }
                }
                .filter { customer ->
                    cleanQuery.isBlank() || customer.name.contains(cleanQuery, ignoreCase = true) ||
                            customer.contactPhone.contains(cleanQuery)
                }
        }
    }
}