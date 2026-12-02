package com.aravinth.pharmacyerp.domain.model.procurement

data class Vendor(
    val id: Long = 0L,
    val name: String,
    val contactPhone: String,
    val gstin: String,
    val drugLicenseNo: String,
    val dlExpiryIso: String,
    val creditPeriodDays: Int = 30,
    val outstandingPayable: Double = 0.0
)