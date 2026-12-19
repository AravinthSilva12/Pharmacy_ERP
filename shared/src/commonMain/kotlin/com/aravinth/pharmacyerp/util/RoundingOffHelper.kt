package com.aravinth.pharmacyerp.util

fun Double.roundToPaise(): Double = kotlin.math.round(this * 100.0) / 100.0