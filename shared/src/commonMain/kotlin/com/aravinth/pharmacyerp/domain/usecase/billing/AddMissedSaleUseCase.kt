package com.aravinth.pharmacyerp.domain.usecase.billing

import com.aravinth.pharmacyerp.domain.model.billing.MissedSale
import com.aravinth.pharmacyerp.domain.repository.billing.BillingRepository

class AddMissedSaleUseCase(
    private val billingRepository: BillingRepository
) {
    suspend operator fun invoke(requestedMedicineName: String,
                                requestedQty: Int,
                                genericSalt: String = "",
                                preferredManufacturer: String = "",
                                isUrgent: Boolean = false,
                                customerPhone: String = "",
                                procurementNote: String = "",
                                loggedAtIso: String
    ): Result<Long> {

        if(requestedMedicineName.isBlank()) return Result.failure(IllegalArgumentException("Medicine name cannot be blank"))

        if(requestedQty <= 0) return Result.failure(IllegalArgumentException("Requested quantity cannot be zero or less than zero"))

        if(loggedAtIso.isBlank()) return Result.failure(IllegalArgumentException("Logged at Iso cannot be blank"))

        val digitsOnly = customerPhone.filter { it.isDigit() }
        if(customerPhone.isNotBlank() && digitsOnly.length < 10 ) return Result.failure(IllegalArgumentException("Phone number must contain 10 digits"))

        val missedSale = MissedSale(
            requestedMedicineName = requestedMedicineName.trim(),
            genericSalt = genericSalt.trim(),
            preferredManufacturer = preferredManufacturer,
            requestedQty = requestedQty,
            isUrgent = isUrgent,
            customerPhone = customerPhone.trim(),
            procurementNote = procurementNote.trim(),
            loggedAtIso = loggedAtIso.trim()
        )

        return runCatching {
            billingRepository.addMissedSale(missedSale)
        }
    }
}