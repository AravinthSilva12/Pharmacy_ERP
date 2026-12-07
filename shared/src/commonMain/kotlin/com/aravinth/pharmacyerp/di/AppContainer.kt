package com.aravinth.pharmacyerp.di

import com.aravinth.pharmacyerp.data.repository.inventory.InMemoryBatchRepository
import com.aravinth.pharmacyerp.data.repository.inventory.InMemoryItemRepository
import com.aravinth.pharmacyerp.data.repository.inventory.InMemoryStockLogRepository
import com.aravinth.pharmacyerp.domain.repository.inventory.BatchRepository
import com.aravinth.pharmacyerp.domain.repository.inventory.ItemRepository
import com.aravinth.pharmacyerp.domain.repository.inventory.StockLogRepository
import com.aravinth.pharmacyerp.domain.usecase.inventory.AdjustBatchStockUseCase
import com.aravinth.pharmacyerp.domain.usecase.inventory.GetFefoBatchUseCase
import com.aravinth.pharmacyerp.domain.usecase.inventory.GetInventoryAlertsUseCase

class AppContainer() {
    val itemRepository: ItemRepository = InMemoryItemRepository()
    val batchRepository: BatchRepository = InMemoryBatchRepository()
    val stockLogRepository: StockLogRepository = InMemoryStockLogRepository()

    val getFefoBatchUseCase = GetFefoBatchUseCase(batchRepository)
    val getInventoryAlertsUseCase = GetInventoryAlertsUseCase(itemRepository, batchRepository)
    val adjustBatchStockUseCase = AdjustBatchStockUseCase(batchRepository, stockLogRepository)

}