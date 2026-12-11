package com.aravinth.pharmacyerp.domain.repository.billing
import com.aravinth.pharmacyerp.domain.model.billing.Bill
import com.aravinth.pharmacyerp.domain.model.billing.BillStatus
import com.aravinth.pharmacyerp.domain.model.billing.MissedSale
import com.aravinth.pharmacyerp.domain.model.billing.SubstituteItem
import kotlinx.coroutines.flow.Flow

interface BillingRepository {
    suspend fun saveBill(bill: Bill): Long
    suspend fun getSubstitutes(genericSalt: String, excludeProductId: Long ): List<SubstituteItem>
    suspend fun addMissedSale(missedItem: MissedSale): Long
    fun getMissedSales(): Flow<List<MissedSale>>
    fun getBills(): Flow<List<Bill>>
    suspend fun getBillById(billId: Long): Bill?
    suspend fun updateBillStatus(billId: Long, billStatus: BillStatus)
}
