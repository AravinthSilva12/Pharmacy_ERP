package com.aravinth.pharmacyerp.domain.model.billing

data class BillItem(
    val id: Long = 0L,
    val billId: Long = 0L,
    val productId: Long,
    val batchId: Long,
    val productName: String,
    val batchNumber: String,
    val expiryIso: String,
    val hsnCode: String,
    val schedule: SCHCategory,
    val quantity: Int,
    val mrp: Double,
    val gstPercent: Double,
    val lineTotal: Double
    )