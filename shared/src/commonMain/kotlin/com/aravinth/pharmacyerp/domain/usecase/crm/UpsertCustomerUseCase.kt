package com.aravinth.pharmacyerp.domain.usecase.crm

import com.aravinth.pharmacyerp.domain.model.crm.Customer
import com.aravinth.pharmacyerp.domain.repository.crm.CrmRepository

class UpsertCustomerUseCase(
    private val crmRepository: CrmRepository) {
    suspend operator fun invoke(customer: Customer): Result<Long> {

        val cleanPhone = customer.contactPhone.trim()

        if(customer.name.isBlank()) {
            return Result.failure(IllegalArgumentException("Customer name cannot be empty"))
        }

        if(cleanPhone.isBlank()) {
            return Result.failure(IllegalArgumentException("Customer's Phone number is not entered"))
        }

        if(cleanPhone.length != 10 || !cleanPhone.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit mobile number"))
        }

        if(customer.creditLimit < 0.0 || customer.creditDue < 0.0) {
            return Result.failure(IllegalArgumentException("Credit limit & Credit due cannot be entered negative"))
        }

        val sanitizedCustomer = customer.copy(
              name = customer.name.trim(),
              contactPhone = cleanPhone,
              address = customer.address.trim()
        )

        return runCatching {
            crmRepository.upsertCustomer(customer = sanitizedCustomer)
        }
    }
}