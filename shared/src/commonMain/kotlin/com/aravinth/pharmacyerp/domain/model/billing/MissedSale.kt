package com.aravinth.pharmacyerp.domain.model.billing

data class MissedSale(
    val id: Long = 0L,
    val requestedMedicineName: String,
    val genericSalt: String = "",
    val preferredManufacturer: String = "",
    val requestedQty: Int,
    val isUrgent: Boolean = false,
    val customerPhone: String = "",
    val procurementNote: String = "",
    val loggedAtIso: String
)