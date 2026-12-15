package com.aravinth.pharmacyerp.domain.model.billing

data class PaymentValidationResult(
    val totalPaid: Double,
    val changeDue: Double,
    val amountTendered: Double,
    val khataAmount: Double,
)