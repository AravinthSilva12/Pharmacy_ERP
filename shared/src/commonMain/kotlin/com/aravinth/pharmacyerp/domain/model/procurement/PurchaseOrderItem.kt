package com.aravinth.pharmacyerp.domain.model.procurement

data class PurchaseOrderItem(
    val productId: Long,
    val productName: String,
    val orderedQty: Int,
    val scheme: DealScheme = DealScheme.NONE,
    val unitPurchaseRate: Double,
    val gstSlab: GstRateSlab = GstRateSlab.GST_12
) {
    val freeQty: Int
        get() = if (scheme.freeQty > 0) (orderedQty / scheme.buyQty) * scheme.freeQty else 0
    val taxableAmount: Double
        get() = orderedQty * unitPurchaseRate
    val totalAmount: Double
        get() = taxableAmount * (1 + gstSlab.percentage / 100.0)
}