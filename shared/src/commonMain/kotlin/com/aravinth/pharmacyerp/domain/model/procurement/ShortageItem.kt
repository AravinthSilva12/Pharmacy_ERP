package com.aravinth.pharmacyerp.domain.model.procurement

data class ShortageItem(
    val id: Long = 0L,
    val productId: Long,
    val productName: String,
    val currentStock: Int,
    val suggestedQty: Int,
    val source: DemandSource,
    val urgency: DemandUrgency,
    val preferredVendorId: Long? = null
)