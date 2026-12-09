package com.aravinth.pharmacyerp.domain.model.accounting

data class JournalEntry(
    val id: Long = 0L,
    val voucherNumber: String,
    val sourceType: SourceTransactionType,
    val sourceReferenceId: String,
    val narration: String = "",
    val entryDateIso: String,
    val lines: List<JournalLine>,
)