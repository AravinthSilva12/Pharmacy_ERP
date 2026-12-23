package com.aravinth.pharmacyerp.domain.usecase.accounting

import com.aravinth.pharmacyerp.domain.model.accounting.SourceTransactionType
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

          val reversalSourceType = when (originalEntry.sourceType) {
              SourceTransactionType.POS_SALE -> SourceTransactionType.BILL_VOID
              SourceTransactionType.GRN_PURCHASE -> SourceTransactionType.PURCHASE_RETURN
              SourceTransactionType.KHATA_PAYMENT -> SourceTransactionType.KHATA_PAYMENT_REVERSAL
              SourceTransactionType.VENDOR_PAYMENT -> SourceTransactionType.VENDOR_PAYMENT_REVERSAL
              SourceTransactionType.EXPENSE -> SourceTransactionType.EXPENSE_REVERSAL
              SourceTransactionType.STOCK_ADJUSTMENT -> SourceTransactionType.STOCK_ADJUSTMENT

              SourceTransactionType.BILL_VOID, SourceTransactionType.SALES_RETURN, SourceTransactionType.PURCHASE_RETURN,
              SourceTransactionType.KHATA_PAYMENT_REVERSAL, SourceTransactionType.VENDOR_PAYMENT_REVERSAL, SourceTransactionType.EXPENSE_REVERSAL
                       -> return Result.failure(IllegalArgumentException("Cannot reverse a ${originalEntry.sourceType} entry (ID: ${originalEntry.sourceType})"))
          }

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
            sourceType = reversalSourceType,
            narration = narration,
            entryDateIso = entryDateIso,
            lines = reversedLines
        )

        return postJournalEntryUseCase(reversalEntry)
    }
}