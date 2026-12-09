package com.aravinth.pharmacyerp.domain.model.accounting

data class Account(
    val id: Long = 0L,
    val code: String,
    val name: String,
    val type: AccountType,
    val balance: Double = 0.0
)