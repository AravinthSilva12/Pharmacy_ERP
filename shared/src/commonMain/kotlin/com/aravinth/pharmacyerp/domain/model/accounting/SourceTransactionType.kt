package com.aravinth.pharmacyerp.domain.model.accounting

enum class SourceTransactionType {
    POS_SALE,
    GRN_PURCHASE,
    KHATA_PAYMENT,
    VENDOR_PAYMENT,
    STOCK_ADJUSTMENT,
    EXPENSE,
    BILL_VOID,
    SALES_RETURN,
    PURCHASE_RETURN,
    KHATA_PAYMENT_REVERSAL,
    VENDOR_PAYMENT_REVERSAL,
    EXPENSE_REVERSAL
}