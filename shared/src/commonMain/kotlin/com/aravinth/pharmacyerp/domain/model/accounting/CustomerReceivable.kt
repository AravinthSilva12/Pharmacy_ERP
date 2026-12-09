package com.aravinth.pharmacyerp.domain.model.accounting

data class CustomerReceivable(
    val customerId: Long,
    val customerName: String,
    val contactPhone: String,
    val lastBillInvoiceNo: String = "",
    val creditLimit: Double,
    val outstandingAmount: Double,
    val status: ReceivableStatus
)