package com.aravinth.pharmacyerp.domain.model.procurement

enum class DemandSource {
    MISSED_POS_SALE,
    MANUAL_REQUEST,
    LOW_STOCK
}

enum class DemandUrgency {
    CRITICAL,
    HIGH,
    NORMAL
}

enum class PurchaseOrderStatus {
    DRAFT,
    ORDERED,
    FULFILLED,
    CANCELLED
}

enum class DealScheme(val label: String, val buyQty: Int, val freeQty: Int) {
    NONE("None", 1, 0),
    TEN_PLUS_ONE("10+1 Free", 10, 1),
    ONE_PLUS_ONE("1+1 Free", 1, 1)
}

enum class GstRateSlab(val percentage: Double) {
    GST_0(0.0),
    GST_5(5.0),
    GST_12(12.0),
    GST_18(18.0)
}