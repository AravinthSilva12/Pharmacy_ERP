package com.aravinth.pharmacyerp.domain.usecase.procurement

import com.aravinth.pharmacyerp.domain.model.procurement.DemandSource
import com.aravinth.pharmacyerp.domain.model.procurement.ShortageItem
import com.aravinth.pharmacyerp.domain.repository.procurement.ProcurementRepository

class AddManualShortageUseCase(
    private val procurementRepository: ProcurementRepository
) {
    suspend operator fun invoke(shortageItem: ShortageItem): Result<Long> {
        if (shortageItem.productName.isBlank()) {
            return Result.failure(IllegalArgumentException("Medicine name cannot be empty"))
        }

        if (shortageItem.suggestedQty <= 0) {
            return Result.failure(IllegalArgumentException("Requested quantity must be greater than zero"))
        }

        val manualRequest = shortageItem.copy(
                id = 0L,
                productName = shortageItem.productName.trim(),
                source = DemandSource.MANUAL_REQUEST
        )

        return runCatching {
            procurementRepository.addShortageItem(manualRequest)
        }
    }
}