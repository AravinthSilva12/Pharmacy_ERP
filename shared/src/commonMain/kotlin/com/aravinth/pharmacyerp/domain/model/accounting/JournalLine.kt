package com.aravinth.pharmacyerp.domain.model.accounting

data class JournalLine(
    val id: Long = 0L,
    val journalEntryId: Long = 0L,
    val accountId: Long,
    val accountName: String,
    val debitAmount: Double = 0.0,
    val creditAmount: Double = 0.0
)