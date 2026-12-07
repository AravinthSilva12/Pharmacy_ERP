package com.aravinth.pharmacyerp.domain.usecase.procurement

import com.aravinth.pharmacyerp.domain.model.procurement.DealScheme
import com.aravinth.pharmacyerp.domain.model.procurement.GstRateSlab
import com.aravinth.pharmacyerp.domain.model.procurement.PurchaseOrderItem
import com.aravinth.pharmacyerp.domain.model.procurement.ShortageItem

class PreparePoDraftFromShortageUseCase {
    operator fun invoke(selectedShortages: List<ShortageItem>): List<PurchaseOrderItem> {
        return selectedShortages.map {shortageItem ->
             PurchaseOrderItem(
                 productId = shortageItem.productId,
                 productName = shortageItem.productName,
                 orderedQty = shortageItem.suggestedQty.coerceAtLeast(1),
                 scheme = DealScheme.NONE,
                 unitPurchaseRate = 0.0,
                 gstSlab = GstRateSlab.GST_12,
             )
        }
    }
}