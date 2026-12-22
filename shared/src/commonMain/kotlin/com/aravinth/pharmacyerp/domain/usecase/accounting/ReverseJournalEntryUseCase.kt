package com.aravinth.pharmacyerp.domain.usecase.accounting

import com.aravinth.pharmacyerp.domain.repository.accounting.AccountingRepository

class ReverseJournalEntryUseCase(
    private val accountingRepository: AccountingRepository,
    private val postJournalEntryUseCase: PostJournalEntryUseCase
) {
    suspend operator fun invoke(
        originalEntryId: Long,
        reversalVoucherNumber: String,
        narration: String,
        entryDateIso: String
    ): Result<Long> {
          val originalEntry = accountingRepository.getJournalEntryById(originalEntryId)
              ?: return Result.failure(IllegalArgumentException("Journal entry not found for Id: $originalEntryId"))

          val reversedLines = originalEntry.lines.map {line ->
              line.copy(
                  id = 0L,
                  journalEntryId = 0L,
                  debitAmount = line.creditAmount,
                  creditAmount = line.debitAmount
              )
          }

        val reversalEntry = originalEntry.copy(
            id = 0L,
            voucherNumber = reversalVoucherNumber,
            narration = narration,
            entryDateIso = entryDateIso,
            lines = reversedLines
        )

        return postJournalEntryUseCase(reversalEntry)
    }
}