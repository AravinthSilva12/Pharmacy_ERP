package com.aravinth.pharmacyerp.domain.model.accounting

data class AccountingReceivable(
    val items: List<CustomerReceivable>,
    val totalReceivable: Double,
    val overdueAmount: Double,
    val availableCreditNotes: Double = 0.0,
    val activeCustomerCount: Int
)