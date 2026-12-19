package com.aravinth.pharmacyerp.domain.model.billing

import com.aravinth.pharmacyerp.domain.model.accounting.Account

data class PosSalesAccounts(
    val cash: Account,
    val bankDigital: Account,
    val khataReceivable: Account,
    val salesRevenue: Account,
    val outputCgst: Account,
    val outputSgst: Account
    )