package com.aravinth.pharmacyerp.domain.repository.procurement

import com.aravinth.pharmacyerp.domain.model.procurement.PurchaseOrder
import com.aravinth.pharmacyerp.domain.model.procurement.PurchaseOrderStatus
import com.aravinth.pharmacyerp.domain.model.procurement.ShortageItem
import com.aravinth.pharmacyerp.domain.model.procurement.Vendor
import kotlinx.coroutines.flow.Flow

interface ProcurementRepository {
    //1.Shortage & Demand
    fun getShortageItems(): Flow<List<ShortageItem>>
    suspend fun addShortageItem(item: ShortageItem): Long

    //2. Vendor Directory
    fun getVendors(): Flow<List<Vendor>>
    suspend fun getVendorById(id: Long): Vendor?
    suspend fun upsertVendor(vendor: Vendor): Long

    //3. Purchase Orders
    fun getPurchaseOrders(): Flow<List<PurchaseOrder>>
    suspend fun getPurchaseOrderById(id: Long): PurchaseOrder?
    suspend fun savePurchaseOrder(order: PurchaseOrder): Long
    suspend fun updatePurchaseOrderStatus(
        poId: Long,
        status: PurchaseOrderStatus,
        fulfilledDateIso: String? = null
    )
}