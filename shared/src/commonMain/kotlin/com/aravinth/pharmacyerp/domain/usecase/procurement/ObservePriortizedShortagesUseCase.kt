package com.aravinth.pharmacyerp.domain.usecase.procurement

import com.aravinth.pharmacyerp.domain.model.procurement.ShortageItem
import com.aravinth.pharmacyerp.domain.repository.procurement.ProcurementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObservePrioritizedShortagesUseCase(private val procurementRepository: ProcurementRepository) {
    operator fun invoke(): Flow<List<ShortageItem>> {
         return procurementRepository.getShortageItems().map { shortages ->
             shortages.sortedBy { item ->
                 item.urgency.ordinal
             }
         }
    }
}