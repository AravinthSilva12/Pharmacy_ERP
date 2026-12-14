package com.aravinth.pharmacyerp.domain.usecase.billing

import com.aravinth.pharmacyerp.domain.model.billing.SubstituteItem
import com.aravinth.pharmacyerp.domain.model.billing.SubstituteSortOption
import com.aravinth.pharmacyerp.domain.repository.inventory.BatchRepository
import com.aravinth.pharmacyerp.domain.repository.inventory.ItemRepository
import com.aravinth.pharmacyerp.util.DateUtils.formatEpochDaysToIso
import kotlinx.coroutines.flow.first

class GetValidSubstitutesUseCase(
    private val batchRepository: BatchRepository,
    private val itemRepository: ItemRepository
) {
    suspend operator fun invoke(
        salt: String,
        itemId: Long,
        todayEpochDays: Long,
        inStockOnly: Boolean = true,
        minMarginPercent: Double? = null,
        sortBy: SubstituteSortOption = SubstituteSortOption.PROFIT_MARGIN
    ): Result<List<SubstituteItem>> {

        //Validate salt
        val normalizedSalt = salt.trim()
        if(normalizedSalt.isBlank()) {
            return Result.failure(IllegalArgumentException("No Salt name is selected to find out its alternatives"))
        }

        //Find other catalog brands matching the exact salt
        val matchingItems = itemRepository.getItems().first().filter {
            it.composition.trim().equals(normalizedSalt, ignoreCase = true) && it.id != itemId
        }

        if(matchingItems.isEmpty()) {
            return Result.success(emptyList())
        }

        //For each matching brand, filter valid batches, pick FEFO, and map to SubstituteItem
        val substitutes = matchingItems.mapNotNull {candidate ->
            val validBatches = batchRepository.getBatchesByItemId(candidate.id)
                .first().filter { batch ->
                    !batch.isQuarantined &&
                            batch.expiryDateEpochDays >= todayEpochDays &&
                            batch.currentStock > 0
                }.sortedBy{ batch -> batch.expiryDateEpochDays }

            if(validBatches.isEmpty() && inStockOnly) {
                return@mapNotNull null
            }

            val topBatch = validBatches.firstOrNull()
            val totalAvailableStock = validBatches.sumOf { it.currentStock }
            val mrp = topBatch?.maximumRetailPrice ?: 0.0
            val ptr = topBatch?.priceToRetailer ?: 0.0
            val marginPercent = if (mrp > 0.0) ((mrp - ptr) / mrp) * 100.0 else 0.0

            if(minMarginPercent != null && marginPercent <= minMarginPercent) {
                return@mapNotNull null
            }

            SubstituteItem(
                productId = candidate.id,
                batchId = topBatch?.id ?: 0L,
                brandName = candidate.medicine,
                genericComposition = candidate.composition,
                manufacturer = candidate.manufacturer,
                rackLocation = "${candidate.rack.name} ${candidate.shelf.name}",
                batchNumber = topBatch?.batchNumber ?: "OUT_OF_STOCK",
                expiryIso = topBatch?.let { formatEpochDaysToIso(it.expiryDateEpochDays) } ?: "",
                availableQty = totalAvailableStock,
                mrp = mrp,
                marginPercent = marginPercent
            )
        }

        //Sort across surviving brands
        val sorted = when (sortBy) {
            SubstituteSortOption.PROFIT_MARGIN -> substitutes.sortedWith(
                compareByDescending<SubstituteItem> { it.marginPercent}
                    .thenBy { it.expiryIso.ifEmpty { "9999-12-31"} }
            )

            SubstituteSortOption.HIGHEST_STOCK -> substitutes.sortedWith(
                compareByDescending<SubstituteItem> { it.availableQty}
                    .thenBy { it.expiryIso.ifEmpty { "9999-12-31"} }
            )

            SubstituteSortOption.LOWEST_MRP -> substitutes.sortedWith(
                compareBy<SubstituteItem> { if(it.mrp > 0.0) it.mrp else Double.MAX_VALUE}
                    .thenBy { it.expiryIso.ifEmpty { "9999-12-31" } }
            )
        }

        return Result.success(sorted)
    }
}