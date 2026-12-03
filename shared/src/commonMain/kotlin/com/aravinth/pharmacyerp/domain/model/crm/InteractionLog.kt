package com.aravinth.pharmacyerp.domain.model.crm

data class InteractionLog(
    val id: Long = 0L,
    val customerId: Long,
    val type: InteractionType = InteractionType.NOTE,
    val message: String,
    val timestampEpochMillis: Long
)