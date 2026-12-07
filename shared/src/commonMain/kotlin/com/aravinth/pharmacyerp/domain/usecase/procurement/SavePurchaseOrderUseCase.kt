package com.aravinth.pharmacyerp.domain.usecase.procurement

import com.aravinth.pharmacyerp.domain.model.procurement.PurchaseOrder
import com.aravinth.pharmacyerp.domain.model.procurement.PurchaseOrderStatus
import com.aravinth.pharmacyerp.domain.repository.procurement.ProcurementRepository

class SavePurchaseOrderUseCase(
    private val procurementRepository: ProcurementRepository
) {
    suspend operator fun invoke(purchaseOrder: PurchaseOrder): Result<Long> {
          if (purchaseOrder.vendorId <= 0L) {
              return Result.failure(IllegalArgumentException("Vendor must be selected"))
          }

          if(purchaseOrder.items.isEmpty()) {
              return Result.failure(IllegalArgumentException("Please add at least one item on the list"))
          }

          if(purchaseOrder.items.any { item -> item.orderedQty <= 0 || item.unitPurchaseRate < 0.0 }){
              return Result.failure(IllegalArgumentException("An item quantity & its unit purchase rate must be greater than zero and cannot be negative"))
          }

          if(procurementRepository.getVendorById(purchaseOrder.vendorId) == null) {
              return Result.failure(IllegalArgumentException("Selected vendor does not exist"))
          }

          val sanitizedOrder = purchaseOrder.copy(
              poNumber = purchaseOrder.poNumber.trim().uppercase(),
              fulfilledDateIso = if (purchaseOrder.status == PurchaseOrderStatus.FULFILLED){
                  purchaseOrder.fulfilledDateIso
              } else {
                  null
              }
          )

        return runCatching {
            procurementRepository.savePurchaseOrder(sanitizedOrder)
        }
    }

}