package com.aravinth.pharmacyerp.domain.model.accounting

enum class CaExportType {
    GSTR_1,
    PURCHASE_REGISTER,
    TALLY_SUMMARY,
}

enum class ExportFileFormat {
    CSV,
    PDF,
    XML
}