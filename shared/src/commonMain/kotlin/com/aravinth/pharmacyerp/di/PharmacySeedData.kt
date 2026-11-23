package com.aravinth.pharmacyerp.di
import com.aravinth.pharmacyerp.domain.model.inventory.*

object PharmacySeedData {

    //November 23, :2026 in Epoch Days & Epoch Millis
    private const val BASE_EPOCH_DAYS = 20_780L
    private const val BASE_EPOCH_MILLIS = 1_795_392_000_000L

  val items: List<Item> = listOf(
      // 1. High-volume OTC analgesic — ideal for multi-batch FEFO & expired-stock exclusion
      Item(
          id = 1L,
          medicine = "Dolo 650",
          composition = "Paracetamol 650mg",
          manufacturer = "Micro Labs Ltd",
          schedule = DrugSchedule.OTC,
          medicineType = DrugType.GENERIC,
          formulation = Formulation.ORAL_TABLET,
          storage = Storage.AMBIENT,
          lightProtection = LightProtection.NONE,
          measurementUnit = UnitMeasurement.STRIP,
          hsnCode = "30049099",
          eanBarcode = "8901234567890",
          rack = Rack.A1,
          shelf = Shelf.S01,
          minSafetyStock = 30,
          minReorderLevel = 60,
          maxHoldingGap = 300,
          eoq = 150,
          gstSlabPercentage = 12.0
      ),

      // 2. Schedule H broad-spectrum antibiotic — corrected composition, manufacturer & shelf
      Item(
          id = 2L,
          medicine = "Augmentin 625 Duo",
          composition = "Amoxicillin 500mg + Clavulanic Acid 125mg",
          manufacturer = "GSK Pharmaceuticals",
          schedule = DrugSchedule.SCHEDULE_H,
          medicineType = DrugType.GENERIC,
          formulation = Formulation.ORAL_TABLET,
          storage = Storage.AMBIENT,
          lightProtection = LightProtection.NONE,
          measurementUnit = UnitMeasurement.STRIP,
          hsnCode = "30041030",
          eanBarcode = "8901234566690",
          rack = Rack.A1,
          shelf = Shelf.S02,
          minSafetyStock = 20,
          minReorderLevel = 40,
          maxHoldingGap = 180,
          eoq = 80,
          gstSlabPercentage = 12.0
      ),

      // 3. Gastro-resistant capsule — resolves Batch 3's itemId = 3L & tests low-stock reorder alerts
      Item(
          id = 3L,
          medicine = "Pan-D",
          composition = "Pantoprazole 40mg + Domperidone 30mg",
          manufacturer = "Alkem Laboratories",
          schedule = DrugSchedule.SCHEDULE_H,
          medicineType = DrugType.GENERIC,
          formulation = Formulation.ORAL_CAPSULE, // or your Capsule enum constant
          storage = Storage.AMBIENT,
          lightProtection = LightProtection.NONE,
          measurementUnit = UnitMeasurement.STRIP,
          hsnCode = "30049039",
          eanBarcode = "8901234568812",
          rack = Rack.B1,
          shelf = Shelf.S01,
          minSafetyStock = 25,
          minReorderLevel = 50,
          maxHoldingGap = 200,
          eoq = 100,
          gstSlabPercentage = 12.0
      ),

      // 4. Chronic hypertension care — higher reorder threshold for continuous patient refills
      Item(
          id = 4L,
          medicine = "Telma 40",
          composition = "Telmisartan 40mg",
          manufacturer = "Glenmark Pharmaceuticals",
          schedule = DrugSchedule.SCHEDULE_H,
          medicineType = DrugType.GENERIC,
          formulation = Formulation.ORAL_TABLET,
          storage = Storage.AMBIENT,
          lightProtection = LightProtection.NONE,
          measurementUnit = UnitMeasurement.STRIP,
          hsnCode = "30049099",
          eanBarcode = "8901234569925",
          rack = Rack.B1,
          shelf = Shelf.S02,
          minSafetyStock = 40,
          minReorderLevel = 80,
          maxHoldingGap = 350,
          eoq = 160,
          gstSlabPercentage = 12.0
      )
  )

    val batches: List<Batch> = listOf(
        Batch(
            id = 1L,
            itemId = 1L,
            batchNumber = "DL650-A1",
            expiryDateEpochDays = BASE_EPOCH_DAYS + 400L,
            currentStock = 120,
            vendor = "Sri Balaji Pharma Distributions",
            priceToRetailer = 22.50,
            priceToStockist = 20.25,
            landedCost = 21.80,
            maximumRetailPrice = 30.76,
            tradeDiscountPercentage = 10.0,
            cashDiscountPercentage = 2.0,
            freightCost = 0.0,
            belongsToNlem = true,
            isPriceCapped = true,
            isQuarantined = false,
            shelfLife = 24
        ),

        Batch(
            id = 2L,
            itemId = 1L,
            batchNumber = "DL650-A2",
            expiryDateEpochDays = BASE_EPOCH_DAYS + 90L,
            currentStock = 45,
            vendor = "Arasan Pharma Distributions",
            priceToRetailer = 20.50,
            priceToStockist = 18.25,
            landedCost = 20.00,
            maximumRetailPrice = 30.76,
            tradeDiscountPercentage = 10.0,
            cashDiscountPercentage = 2.0,
            freightCost = 0.50,
            belongsToNlem = true,
            isPriceCapped = true,
            isQuarantined = false,
            shelfLife = 24

        ),

        Batch(
            id = 3L,
            itemId = 3L,
            batchNumber = "PAND-C1",
            expiryDateEpochDays = BASE_EPOCH_DAYS + 400L,
            currentStock = 15,
            vendor = "Devi Pharma Distributions",
            priceToRetailer = 22.50,
            priceToStockist = 20.25,
            landedCost = 21.80,
            maximumRetailPrice = 30.76,
            tradeDiscountPercentage = 10.0,
            cashDiscountPercentage = 2.0,
            freightCost = 0.0,
            belongsToNlem = true,
            isPriceCapped = false,
            isQuarantined = false,
            shelfLife = 24
        ),

        Batch(
            id = 4L,
            itemId = 2L,
            batchNumber = "AUG625-B1",
            expiryDateEpochDays = BASE_EPOCH_DAYS + 20L,
            currentStock = 25,
            vendor = "Sri Balaji Pharma Distributions",
            priceToRetailer = 160.00,
            priceToStockist = 144.00,
            landedCost = 155.20,
            maximumRetailPrice = 223.40,
            tradeDiscountPercentage = 10.0,
            cashDiscountPercentage = 3.0,
            freightCost = 1.50,
            belongsToNlem = true,
            isPriceCapped = true,
            isQuarantined = false,
            shelfLife = 18
        ),

        Batch(
            id = 5L,
            itemId = 4L,
            batchNumber = "TEL40-D1",
            expiryDateEpochDays = BASE_EPOCH_DAYS - 10L,
            currentStock = 12,
            vendor = "Arasan Pharma Distributions",
            priceToRetailer = 165.00,
            priceToStockist = 148.50,
            landedCost = 161.70,
            maximumRetailPrice = 232.00,
            tradeDiscountPercentage = 10.0,
            cashDiscountPercentage = 2.0,
            freightCost = 0.0,
            belongsToNlem = true,
            isPriceCapped = true,
            isQuarantined = false,
            shelfLife = 36
        )
    )

    val stockLogs: List<StockLog> = listOf(
        StockLog(
            id = 1L,
            itemId = 2L,
            batchId = 4L,
            timeStampEpochMillis = BASE_EPOCH_MILLIS - (7 * 86_400_000L),
            stockEventType = EventType.STOCK_INWARD,
            operatorName = "Aravinth",
            voucherRef = "GRN-2026-002",
            batchNumber = "AUG625-B1",
            quantityShift = 25.0
        ),

        StockLog(
            id = 2L,
            itemId = 1L,
            batchId = 2L,
            timeStampEpochMillis = BASE_EPOCH_MILLIS - (2 * 3_600_000L),
            stockEventType = EventType.POS_BILLING,
            operatorName = "Aravinth",
            voucherRef = "BILL-2026-104",
            batchNumber = "DL650-A2",
            quantityShift = -5.0
        ),

        StockLog(
            id = 3L,
            itemId = 3L,
            batchId = 3L,
            timeStampEpochMillis = BASE_EPOCH_MILLIS - 1_800_000L,
            stockEventType = EventType.ADJUSTMENT,
            operatorName = "Aravinth",
            voucherRef = "ADJ-2026-001",
            batchNumber = "PAND-C1",
            quantityShift = -2.0
        )
    )
}