package com.aravinth.pharmacyerp.data.repository.procurement

import com.aravinth.pharmacyerp.domain.model.procurement.DemandSource
import com.aravinth.pharmacyerp.domain.model.procurement.DemandUrgency
import com.aravinth.pharmacyerp.domain.model.procurement.PurchaseOrder
import com.aravinth.pharmacyerp.domain.model.procurement.PurchaseOrderStatus
import com.aravinth.pharmacyerp.domain.model.procurement.ShortageItem
import com.aravinth.pharmacyerp.domain.model.procurement.Vendor
import com.aravinth.pharmacyerp.domain.repository.procurement.ProcurementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class InMemoryProcurementRepository : ProcurementRepository {

    private var nextShortageId = 4L
    private var nextVendorId = 3L
    private var nextPoId = 2L

    private val shortagesFlow = MutableStateFlow(
        listOf(
            ShortageItem(
                id = 1L,
                productId = 101L,
                productName = "Telma 40mg Tablet",
                currentStock = 2,
                suggestedQty = 20,
                source = DemandSource.MISSED_POS_SALE,
                urgency = DemandUrgency.CRITICAL
            ),
            ShortageItem(
                id = 2L,
                productId = 102L,
                productName = "Dolo 650mg Strip",
                currentStock = 8,
                suggestedQty = 50,
                source = DemandSource.LOW_STOCK,
                urgency = DemandUrgency.HIGH
            ),
            ShortageItem(
                id = 3L,
                productId = 103L,
                productName = "Becosules Z Capsule",
                currentStock = 12,
                suggestedQty = 15,
                source = DemandSource.MANUAL_REQUEST,
                urgency = DemandUrgency.NORMAL
            )
        )
    )

    private val vendorsFlow = MutableStateFlow(
        listOf(
            Vendor(
                id = 1L,
                name = "Sri Balaji Pharma Distributors",
                gstin = "33AABCS1429B1Z5",
                drugLicenseNo = "TN-THJ-20B-00142",
                dlExpiryIso = "2028-12-31",
                contactPhone = "9842411223"
            ),
            Vendor(
                id = 2L,
                name = "Cauvery Medical Agencies",
                gstin = "33AAACC4120D1Z8",
                drugLicenseNo = "TN-THJ-21B-00289",
                dlExpiryIso = "2029-06-30",
                contactPhone = "9443199887"
            )
        )
    )

    private val purchaseOrdersFlow = MutableStateFlow<List<PurchaseOrder>>(emptyList())

    override fun getShortageItems(): Flow<List<ShortageItem>> = shortagesFlow

    override suspend fun addShortageItem(item: ShortageItem): Long {
        val assignedId = nextShortageId++
        val newItem = item.copy(id = assignedId)
        shortagesFlow.update { current -> current + newItem }
        return assignedId
    }

    override fun getVendors(): Flow<List<Vendor>> = vendorsFlow

    override suspend fun getVendorById(id: Long): Vendor? {
        return vendorsFlow.value.find { it.id == id }
    }

    override suspend fun upsertVendor(vendor: Vendor): Long {
        return if (vendor.id == 0L) {
            val assignedId = nextVendorId++
            val newVendor = vendor.copy(id = assignedId)
            vendorsFlow.update { current -> current + newVendor }
            assignedId
        } else {
            vendorsFlow.update { current ->
                current.map { existing ->
                    if (existing.id == vendor.id) vendor else existing
                }
            }
            vendor.id
        }
    }

    override fun getPurchaseOrders(): Flow<List<PurchaseOrder>> = purchaseOrdersFlow

    override suspend fun getPurchaseOrderById(id: Long): PurchaseOrder? {
        return purchaseOrdersFlow.value.find { it.id == id }
    }

    override suspend fun savePurchaseOrder(order: PurchaseOrder): Long {
        return if (order.id == 0L) {
            val assignedId = nextPoId++
            val newPo = order.copy(id = assignedId)
            purchaseOrdersFlow.update { current -> current + newPo }
            assignedId
        } else {
            purchaseOrdersFlow.update { current ->
                current.map { existing ->
                    if (existing.id == order.id) order else existing
                }
            }
            order.id
        }
    }

    override suspend fun updatePurchaseOrderStatus(
        poId: Long,
        status: PurchaseOrderStatus,
        fulfilledDateIso: String?
    ) {
        purchaseOrdersFlow.update { current ->
            current.map { po ->
                if (po.id == poId) {
                    po.copy(status = status, fulfilledDateIso = fulfilledDateIso)
                } else {
                    po
                }
            }
        }
    }
}