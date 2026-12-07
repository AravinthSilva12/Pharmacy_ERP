package com.aravinth.pharmacyerp.data.repository.crm

import com.aravinth.pharmacyerp.domain.model.crm.Customer
import com.aravinth.pharmacyerp.domain.model.crm.InteractionLog
import com.aravinth.pharmacyerp.domain.model.crm.InteractionType
import com.aravinth.pharmacyerp.domain.repository.crm.CrmRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class InMemoryCrmRepository : CrmRepository {

    private var nextCustomerId = 4L
    private var nextLogId = 3L

    private val customersFlow = MutableStateFlow(
        listOf(
            Customer(
                id = 1L,
                name = "Ramesh Kumar",
                contactPhone = "9876543210",
                address = "Medical College Rd, Thanjavur",
                creditLimit = 5000.0,
                creditDue = 1250.0
            ),
            Customer(
                id = 2L,
                name = "Priya Sundaram",
                contactPhone = "9123456780",
                address = "South Rampart, Thanjavur",
                creditLimit = 2000.0,
                creditDue = 0.0
            ),
            Customer(
                id = 3L,
                name = "Karthik Subramanian",
                contactPhone = "9944112233",
                address = "Membalam, Thanjavur",
                creditLimit = 3000.0,
                creditDue = 840.0
            )
        )
    )

    private val logsFlow = MutableStateFlow(
        listOf(
            InteractionLog(
                id = 1L,
                customerId = 1L,
                type = InteractionType.NOTE,
                message = "Regular monthly BP & Diabetes refill customer.",
                timestampEpochMillis = 1733500000000L
            ),
            InteractionLog(
                id = 2L,
                customerId = 3L,
                type = InteractionType.NOTE,
                message = "Requested WhatsApp reminder before 10th of month.",
                timestampEpochMillis = 1733550000000L
            )
        )
    )

    override fun getCustomers(): Flow<List<Customer>> = customersFlow

    override suspend fun getCustomerById(customerId: Long): Customer? {
        return customersFlow.value.find { it.id == customerId }
    }

    override suspend fun upsertCustomer(customer: Customer): Long {
        return if (customer.id == 0L) {
            val assignedId = nextCustomerId++
            val newCustomer = customer.copy(id = assignedId)
            customersFlow.update { current -> current + newCustomer }
            assignedId
        } else {
            customersFlow.update { current ->
                current.map { existing ->
                    if (existing.id == customer.id) customer else existing
                }
            }
            customer.id
        }
    }

    override suspend fun addInteractionLog(log: InteractionLog): Long {
        val assignedId = nextLogId++
        val newLog = log.copy(id = assignedId)
        logsFlow.update { current -> current + newLog }
        return assignedId
    }

    override fun getInteractionLogs(customerId: Long): Flow<List<InteractionLog>> {
        return logsFlow.map { logs ->
            logs.filter { it.customerId == customerId }
                .sortedByDescending { it.timestampEpochMillis }
        }
    }
}