package com.aravinth.pharmacyerp.domain.usecase.accounting

import com.aravinth.pharmacyerp.domain.model.accounting.Account
import com.aravinth.pharmacyerp.domain.model.accounting.AccountType
import com.aravinth.pharmacyerp.domain.model.accounting.JournalEntry
import com.aravinth.pharmacyerp.domain.repository.accounting.AccountingRepository
import com.aravinth.pharmacyerp.util.roundToPaise
import kotlinx.coroutines.flow.first

class PostJournalEntryUseCase(private val accountingRepository: AccountingRepository) {
    @Suppress("SuspiciousIndentation")
    suspend operator fun invoke(journalEntry: JournalEntry): Result<Long> {
if(journalEntry.voucherNumber.isBlank()) return Result.failure(IllegalArgumentException("Voucher number cannot be empty"))
if(journalEntry.sourceReferenceId.isBlank()) return Result.failure(IllegalArgumentException("Source reference Id cannot be empty"))
if(journalEntry.entryDateIso.isBlank()) return Result.failure(IllegalArgumentException("Entry Date is empty"))
if(journalEntry.narration.isBlank()) return Result.failure(IllegalArgumentException("Narration is empty"))
if(journalEntry.lines.size < 2) return Result.failure(IllegalArgumentException("Journal entry must have at least 2 lines"))

        journalEntry.lines.forEach { line ->
            if(line.accountName.isBlank()) {
                return Result.failure(IllegalArgumentException("Account name cannot be blank"))
            }
            val roundedDebit = line.debitAmount.roundToPaise()
            val roundedCredit = line.creditAmount.roundToPaise()

            if(roundedDebit < 0.0 || roundedCredit < 0.0) {
                return Result.failure(IllegalArgumentException("Debit and Credit amounts cannot be negative for ${line.accountName}"))
            }
            if(roundedDebit > 0.0 && roundedCredit > 0.0) {
                return Result.failure(IllegalArgumentException("Line for ${line.accountName} cannot have both debit and credit"))
            }
            if(roundedDebit == 0.0 && roundedCredit == 0.0) {
                return Result.failure(IllegalArgumentException("Line for ${line.accountName} must have either a debit or credit amount"))
            }
        }

        val totalDebit = journalEntry.lines.sumOf { it.debitAmount.roundToPaise() }.roundToPaise()
        val totalCredit = journalEntry.lines.sumOf { it.creditAmount.roundToPaise() }.roundToPaise()
            if(totalDebit != totalCredit) {
                return Result.failure(IllegalArgumentException("Debit and Credit must be equal to each other"))
            }

        val alreadyExists = accountingRepository.getJournalEntries().first().any { it.voucherNumber == journalEntry.voucherNumber}
        if(alreadyExists) {
            return Result.failure(IllegalArgumentException("Voucher ${journalEntry.voucherNumber} already exists"))
        }

        val updatedAccounts = mutableListOf<Account>()
        for((accountId, accountLines) in journalEntry.lines.groupBy { it.accountId }) {
            val account = accountingRepository.getAccountById(accountId) ?: return Result.failure(IllegalArgumentException("Account not found for id: $accountId"))
            val debitSum = accountLines.sumOf { it.debitAmount.roundToPaise()}.roundToPaise()
            val creditSum = accountLines.sumOf { it.creditAmount.roundToPaise() }.roundToPaise()

            val delta = when(account.type) {
                AccountType.ASSET, AccountType.EXPENSE -> debitSum - creditSum
                AccountType.LIABILITY, AccountType.EQUITY, AccountType.REVENUE -> creditSum - debitSum
            }
            updatedAccounts.add(account.copy(balance = (account.balance + delta).roundToPaise()))
        }

        for(update in updatedAccounts) {
            accountingRepository.upsertAccount(update)
        }

        val roundedJournalEntry = journalEntry.copy(
            lines = journalEntry.lines.map {line ->
                line.copy(
                    debitAmount = line.debitAmount.roundToPaise(),
                    creditAmount = line.creditAmount.roundToPaise()
                )
            }
        )
        val entryId = accountingRepository.postJournalEntry(roundedJournalEntry)

        return Result.success(entryId)
    }
}