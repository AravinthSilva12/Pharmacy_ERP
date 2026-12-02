package com.aravinth.pharmacyerp.domain.model.procurement

data class PurchaseOrder(
    val id: Long = 0L,
    val poNumber: String,
    val vendorId: Long,
    val issuedDateIso: String,
    val expectedDeliveryIso: String,
    val fulfilledDateIso: String? = null,
    val status: PurchaseOrderStatus = PurchaseOrderStatus.DRAFT,
    val items: List<PurchaseOrderItem>
) {
    val subTotal: Double
        get() = items.sumOf { it.taxableAmount }
    val gradTotal: Double
        get() = items.sumOf { it.totalAmount }
}