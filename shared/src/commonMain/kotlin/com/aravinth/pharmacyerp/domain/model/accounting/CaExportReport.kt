package com.aravinth.pharmacyerp.domain.model.accounting

data class CaExportReport(
    val id: Long = 0L,
    val caExportType: CaExportType,
    val exportFileFormat: ExportFileFormat,
    val periodStartIso: String,
    val periodEndIso: String,
    val fileName: String,
    val recordCount: Int = 0,
    val totalTaxableAmount: Double = 0.0,
    val totalTaxAmount: Double = 0.0,
    val generatedAtIso: String
)