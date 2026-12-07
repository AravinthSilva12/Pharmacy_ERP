package com.aravinth.pharmacyerp.domain.usecase.procurement
import com.aravinth.pharmacyerp.domain.model.procurement.Vendor
import com.aravinth.pharmacyerp.domain.repository.procurement.ProcurementRepository

class SaveVendorUseCase(private val procurementRepository: ProcurementRepository) {
    suspend operator fun invoke(vendorData: Vendor): Result<Long> {
        if(vendorData.name.isBlank() ||
            vendorData.contactPhone.isBlank() ||
            vendorData.gstin.isBlank() ||
            vendorData.drugLicenseNo.isBlank() ||
            vendorData.dlExpiryIso.isBlank()
            ){
            return Result.failure(IllegalArgumentException("These fields must not be empty"))
        }

        if(vendorData.gstin.length != 15) {
            return Result.failure(IllegalArgumentException("GSTIN must be exactly 15 characters"))
        }

        if(vendorData.outstandingPayable < 0.0 || vendorData.creditPeriodDays < 0) {
            return Result.failure(IllegalArgumentException("Outstanding payable and credit period cannot be negative"))
        }

        val sanitizedVendor = vendorData.copy(
            name = vendorData.name.trim(),
            contactPhone = vendorData.contactPhone.trim(),
            gstin = vendorData.gstin.trim().uppercase(),
            drugLicenseNo = vendorData.drugLicenseNo.trim().uppercase(),
            dlExpiryIso = vendorData.dlExpiryIso.trim().uppercase()
        )

        return runCatching {
            procurementRepository.upsertVendor(sanitizedVendor)
        }
    }
}