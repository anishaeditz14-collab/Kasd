package com.example.ui

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDecimal(value: Double): String {
    return if (value == value.toLong().toDouble() && value == 0.0) {
        "0"
    } else {
        String.format(Locale.US, "%.2f", value)
    }
}

fun formatCurrencyInt(value: Double): String {
    return if (value % 1.0 == 0.0) {
        String.format(Locale.US, "%.0f", value)
    } else {
        String.format(Locale.US, "%.2f", value)
    }
}

fun formatTimestamp(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
    return sdf.format(Date(millis))
}
