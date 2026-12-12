package com.aravinth.pharmacyerp.domain.usecase.billing

import com.aravinth.pharmacyerp.domain.model.billing.BillItem
import com.aravinth.pharmacyerp.domain.model.billing.SCHCategory
import com.aravinth.pharmacyerp.domain.model.billing.SCHComplianceDetails

class ValidateScheduleComplianceUseCase {

    operator fun invoke(
        items: List<BillItem>,
        complianceDetails: SCHComplianceDetails?
    ): Result<Unit> {

        //Variable containing the filtered items
        val filteredItems = items.filter {
            it.schedule == SCHCategory.SCHEDULE_H ||
                    it.schedule == SCHCategory.SCHEDULE_H1
        }

        //Empty check on filtered items
        if (filteredItems.isEmpty()) {
            return Result.success(Unit)
        }

        //Null check on compliance object
        if (complianceDetails == null) {
            return Result.failure(IllegalArgumentException("Compliance details are not filled"))
        }

        //Base check on compliance fields
        if (complianceDetails.doctorName.isBlank()) {
            return Result.failure(IllegalArgumentException("Doctor name is required"))
        }
        if (complianceDetails.doctorRegisterNumber.isBlank()) {
            return Result.failure(IllegalArgumentException("Doctor register number is required"))
        }
        if (complianceDetails.patientName.isBlank()) {
            return Result.failure(IllegalArgumentException("Patient name is required"))
        }
        if (complianceDetails.prescriptionDateIso.isBlank()) {
            return Result.failure(IllegalArgumentException("Prescription date is not entered"))
        }

        val hasScheduleH1 = filteredItems.any { it.schedule == SCHCategory.SCHEDULE_H1 }

        if (hasScheduleH1) {
            if (complianceDetails.patientAddress.isBlank()) {
                return Result.failure(IllegalArgumentException("Patient address is required for Schedule H1"))
            }
        }
        return Result.success(Unit)
    }
}