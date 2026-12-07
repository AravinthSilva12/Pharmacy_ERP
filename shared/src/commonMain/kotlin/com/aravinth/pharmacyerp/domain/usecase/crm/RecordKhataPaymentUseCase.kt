package com.aravinth.pharmacyerp.domain.usecase.crm

import com.aravinth.pharmacyerp.domain.model.crm.InteractionLog
import com.aravinth.pharmacyerp.domain.model.crm.InteractionType
import com.aravinth.pharmacyerp.domain.repository.crm.CrmRepository

class RecordKhataPaymentUseCase(private val crmRepository: CrmRepository) {
    suspend operator fun invoke(customerId: Long,
                                amountPaid: Double,
                                note: String = "",
                                timestampEpochMillis: Long): Result<Unit> {

        if (customerId <= 0L) {
            return Result.failure(IllegalArgumentException("Customer Id cannot be zero or negative"))
        }

        if (amountPaid <= 0.0) {
            return Result.failure(IllegalArgumentException("Amount cannot be 0.0 or negative"))
        }

        if(timestampEpochMillis <= 0L) {
            return Result.failure(IllegalArgumentException("TimeStamp cannot be zero or negative"))
        }

        val customer = crmRepository.getCustomerById(customerId)
            ?: return Result.failure(IllegalArgumentException("Customer does not exist"))

        if (amountPaid > customer.creditDue) {
            return Result.failure(IllegalArgumentException("Customer has paid extra credit amount, it must be returned to the customer"))
        }

        val newBalance = (customer.creditDue - amountPaid).coerceAtLeast(0.0)

        val updatedCustomer = customer.copy(
               creditDue = newBalance
        )

        val auditMessage = if (note.isBlank()) {
            "Khata payment received: ₹$amountPaid"
        } else {
            "Khata payment received: ₹$amountPaid (${note.trim()})"
        }

        val paymentLog = InteractionLog(
            customerId = customerId,
            type = InteractionType.PAYMENT_RECEIVED,
            message = auditMessage,
            timestampEpochMillis = timestampEpochMillis
        )

        return runCatching {
            crmRepository.upsertCustomer(updatedCustomer)
            crmRepository.addInteractionLog(paymentLog)
            Unit
        }
    }
}