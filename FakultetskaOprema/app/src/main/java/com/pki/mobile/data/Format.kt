package com.pki.mobile.data

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// 1000.0 -> "1.000"
fun money(value: Double): String {
    val symbols = DecimalFormatSymbols().apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    return DecimalFormat("#,##0.##", symbols).format(value)
}

fun rsd(value: Double) = "${money(value)} RSD"

fun Instant.local(): LocalDateTime = LocalDateTime.ofInstant(this, ZoneId.systemDefault())
fun LocalDate.text(): String = format(DateTimeFormatter.ofPattern("d.M.yyyy."))
fun LocalDateTime.timeText(): String = format(DateTimeFormatter.ofPattern("HH:mm"))
fun LocalDateTime.instant(): Instant = atZone(ZoneId.systemDefault()).toInstant()

// 45 -> "45 min", 120 -> "2h", 150 -> "2h 30 min"
fun durationText(minutes: Long): String {
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h == 0L -> "$m min"
        m == 0L -> "${h}h"
        else -> "${h}h $m min"
    }
}

fun Instant.dateText(): String = local().toLocalDate().text()
fun Instant.timeText(): String = local().timeText()