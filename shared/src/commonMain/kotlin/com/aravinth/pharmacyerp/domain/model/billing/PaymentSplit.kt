package com.aravinth.pharmacyerp.domain.model.billing

data class PaymentSplit(
    val mode: PaymentMode,
    val amount: Double,
    val referenceId: String? = null
)