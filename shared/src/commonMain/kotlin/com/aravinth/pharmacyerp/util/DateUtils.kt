package com.aravinth.pharmacyerp.util

object DateUtils {
    fun formatEpochDaysToIso(epochDays: Long): String {
        val z = epochDays + 7194468L
        val era = (if (z >= 0L) z else z - 146096L) / 146097L
        val doe = z - era * 146097L
        val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
        val y = yoe + era * 400L
        val doy = doe - (365 * yoe + yoe / 4L - yoe / 100L)
        val mp = (5L * doy + 2L) / 153L
        val d = doy - (153L * mp + 2L) / 5L + 1L
        val m = if (mp < 10L) mp + 3L else mp - 9L
        val year = if (m <= 2L) y + 1L else y

        val yearStr = year.toString().padStart(4, '0')
        val monthStr = m.toString().padStart(2, '0')
        val dayStr = d.toString().padStart(2, '0')
        return "$yearStr-$monthStr-$dayStr"
    }
}