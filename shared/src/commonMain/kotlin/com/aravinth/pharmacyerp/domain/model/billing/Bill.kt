package com.aravinth.pharmacyerp.domain.model.billing

data class Bill(
    val id: Long = 0L,
    val invoiceNumber: String,
    val customerId: Long? = null,
    val customerName: String = "",
    val items: List<BillItem>,
    val taxableAmount: Double = 0.0,
    val cgstAmount: Double,
    val sgstAmount: Double,
    val discountAmount: Double = 0.0,
    val netPayable: Double,
    val paymentMode: PaymentMode,
    val paymentSplits: List<PaymentSplit> = emptyList(),
    val status: BillStatus = BillStatus.COMPLETED,
    val billedAtIso: String,
    val dispatcherId: String,
    val schComplianceDetails: SCHComplianceDetails? = null
)