package com.aravinth.pharmacyerp.domain.model.billing

data class SubstituteItem(
    val productId: Long,
    val batchId: Long,
    val brandName: String,
    val genericComposition: String,
    val manufacturer: String,
    val rackLocation: String,
    val batchNumber: String,
    val expiryIso: String,
    val availableQty: Int,
    val mrp: Double,
    val marginPercent: Double
)