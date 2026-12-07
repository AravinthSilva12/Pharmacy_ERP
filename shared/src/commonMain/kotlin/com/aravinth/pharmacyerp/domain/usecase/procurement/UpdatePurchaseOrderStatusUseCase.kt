package com.aravinth.pharmacyerp.domain.usecase.procurement

import com.aravinth.pharmacyerp.domain.model.procurement.PurchaseOrderStatus
import com.aravinth.pharmacyerp.domain.repository.procurement.ProcurementRepository

class UpdatePurchaseOrderStatusUseCase(private val procurementRepository: ProcurementRepository) {

    suspend operator fun invoke(poId: Long,
                               newStatus: PurchaseOrderStatus,
                               fulfilledDateIso: String? = null): Result<Unit> {
          if(poId <= 0L) {
              return Result.failure(IllegalArgumentException("Invalid Purchase Order ID"))
          }

          if(newStatus == PurchaseOrderStatus.FULFILLED && fulfilledDateIso.isNullOrBlank()) {
              return Result.failure(IllegalArgumentException("Fulfilled date is required"))
          }

          val cleanFulfilledDate = if(newStatus == PurchaseOrderStatus.FULFILLED){
                                       fulfilledDateIso?.trim()
                                   } else { null }

       return runCatching {
           procurementRepository.updatePurchaseOrderStatus(poId, newStatus, cleanFulfilledDate)
       }
   }
}



