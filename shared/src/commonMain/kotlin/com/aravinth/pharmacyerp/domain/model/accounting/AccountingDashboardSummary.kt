package com.aravinth.pharmacyerp.domain.model.accounting

data class AccountingDashboardSummary(
    val cashInDrawer: Double = 0.0,
    val todayUpiCardTotal: Double = 0.0,
    val pendingPayablesTotal: Double = 0.0,
    val pendingReceivablesTotal: Double = 0.0,
    val grossRevenue: Double = 0.0,
    val cogsTotal: Double = 0.0,
    val grossProfit: Double = 0.0,
    val netCashInflow: Double = 0.0
)