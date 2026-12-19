package com.aravinth.pharmacyerp.domain.model.crm

data class Customer(
    val id: Long = 0L,
    val name: String,
    val contactPhone: String,
    val address: String = "",
    val creditLimit: Double = 0.0,
    val creditDue: Double = 0.0,
    val totalLifetimeValue: Double = 0.0,
    val totalTransactions: Int = 0
) {
    val hasPendingKhata: Boolean
        get() = creditDue > 0.0

    val creditUtilizationPercent: Double
        get() = if (creditLimit > 0.0) (creditDue/creditLimit) * 100.0 else 0.0
}