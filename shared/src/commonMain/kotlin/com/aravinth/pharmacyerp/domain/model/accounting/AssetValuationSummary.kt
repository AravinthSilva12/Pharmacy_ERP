package com.aravinth.pharmacyerp.domain.model.accounting

data class AssetValuationSummary(
    val totalStockValue: Double = 0.0,
    val stagnantStockValue60Days: Double = 0.0,
    val nearExpiryRiskValue90Days: Double = 0.0
)