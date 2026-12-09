package com.aravinth.pharmacyerp.domain.model.accounting

data class SupplierPayable(
    val id: Long = 0L,
    val vendorId: Long,
    val vendorName: String,
    val invoiceNumber: String,
    val grnDateIso: String,
    val dueDateIso: String,
    val totalAmount: Double,
    val paidAmount: Double = 0.0,
    val status: PayableStatus = PayableStatus.PENDING
)