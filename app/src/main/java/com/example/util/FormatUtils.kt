package com.example.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

fun formatInr(amount: Double, forceDecimals: Boolean = false): String {
    val isNegative = amount < 0
    val absAmount = abs(amount)
    val roundedTwoDecimals = (absAmount * 100.0).roundToLong()
    val wholePart = roundedTwoDecimals / 100L
    val fracPart = (roundedTwoDecimals % 100L).toInt()

    val formattedWhole = formatIndianInteger(wholePart)
    val prefix = if (isNegative) "-₹" else "₹"
    return if (forceDecimals || fracPart != 0) {
        val fracStr = fracPart.toString().padStart(2, '0')
        "$prefix$formattedWhole.$fracStr"
    } else {
        "$prefix$formattedWhole"
    }
}

private fun formatIndianInteger(value: Long): String {
    val digits = value.toString()
    if (digits.length <= 3) return digits
    val lastThree = digits.takeLast(3)
    val remaining = digits.dropLast(3)
    val grouped = StringBuilder()
    var i = remaining.length
    while (i > 0) {
        val start = (i - 2).coerceAtLeast(0)
        if (grouped.isNotEmpty()) grouped.insert(0, ',')
        grouped.insert(0, remaining.substring(start, i))
        i = start
    }
    return "$grouped,$lastThree"
}

fun formatWeightKg(weightKg: Double): String {
    val whole = weightKg.roundToLong()
    return if (abs(weightKg - whole) < 0.05) {
        "${formatIndianInteger(whole)} kg"
    } else {
        String.format(Locale.ENGLISH, "%.1f kg", weightKg)
    }
}

fun formatDateShort(millis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
    return formatter.format(Date(millis))
}
