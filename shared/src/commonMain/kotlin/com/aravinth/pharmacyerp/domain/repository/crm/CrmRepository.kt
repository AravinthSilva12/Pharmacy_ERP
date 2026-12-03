package com.aravinth.pharmacyerp.domain.repository.crm

import com.aravinth.pharmacyerp.domain.model.crm.Customer
import com.aravinth.pharmacyerp.domain.model.crm.InteractionLog
import kotlinx.coroutines.flow.Flow

interface CrmRepository {
    //Master customer directory & profile
    fun getCustomers(): Flow<List<Customer>>
    suspend fun getCustomerById(id: Long): Customer?
    suspend fun upsertCustomer(customer: Customer): Long

    //Customer Interaction & Khata audit trail
    fun getInteractionLogs(customerId: Long): Flow<List<InteractionLog>>
    suspend fun addInteractionLog(log: InteractionLog): Long
}