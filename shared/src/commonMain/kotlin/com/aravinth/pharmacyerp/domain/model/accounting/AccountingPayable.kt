package com.aravinth.pharmacyerp.domain.model.accounting

data class AccountingPayable(
    val items: List<PayableItem>,
    val totalPayable: Double,
    val overdueAmount: Double,
    val bucketTotals: Map<AgingBucket, Double>,
    val availableDebitNotes: Double = 0.0,
)