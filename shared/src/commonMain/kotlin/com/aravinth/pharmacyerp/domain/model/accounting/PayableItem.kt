package com.aravinth.pharmacyerp.domain.model.accounting

data class PayableItem(
    val payable: SupplierPayable,
    val balance: Double,
    val agingDays: Int,
    val agingBucket: AgingBucket,
    val effectiveStatus: PayableStatus
)