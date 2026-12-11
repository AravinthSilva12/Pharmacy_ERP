package com.aravinth.pharmacyerp.domain.repository.accounting

import com.aravinth.pharmacyerp.domain.model.accounting.Account
import com.aravinth.pharmacyerp.domain.model.accounting.EodShiftAudit
import com.aravinth.pharmacyerp.domain.model.accounting.JournalEntry
import com.aravinth.pharmacyerp.domain.model.accounting.SupplierPayable
import kotlinx.coroutines.flow.Flow

interface AccountingRepository {
    suspend fun upsertAccount(account: Account): Long
    fun getAccounts(): Flow<List<Account>>
    suspend fun getAccountById(id: Long): Account?
    suspend fun postJournalEntry(journalEntry: JournalEntry): Long
    fun getJournalEntries(): Flow<List<JournalEntry>>
    suspend fun getJournalEntryById(id: Long): JournalEntry?
    suspend fun upsertSupplierPayable(payable: SupplierPayable): Long
    fun getSupplierPayables(): Flow<List<SupplierPayable>>
    suspend fun getSupplierPayableById(id: Long): SupplierPayable?
    suspend fun saveEodAudit(audit: EodShiftAudit): Long
    fun getEod(): Flow<List<EodShiftAudit>>
    suspend fun getEodByDay(auditDateIso: String): EodShiftAudit?
}

