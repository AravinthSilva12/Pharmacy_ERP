package com.aravinth.pharmacyerp.domain.model.billing

data class SCHComplianceDetails(
    val prescriptionDateIso: String = "",
    val doctorName: String = "",
    val doctorRegisterNumber: String = "",
    val doctorAddress: String = "",
    val patientName: String = "",
    val patientAddress: String = "",
    val verifiedByPharmacistId: String = ""
)