package com.aravinth.pharmacyerp.domain.model.accounting

data class EodShiftAudit(
    val id: Long = 0L,
    val auditDateIso: String,
    val expectedCash: Double,
    val actualPhysicalCash: Double,
    val upiCardTotal: Double,
    val varianceAmount: Double,
    val notes: String = "",
    val isLocked: Boolean = false
)