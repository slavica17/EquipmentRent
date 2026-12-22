package com.pki.services

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/** 1000.0 → "1.000 RSD", 375.5 → "375,5 RSD" */
fun formatMoney(value: Double): String {
    val format = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.GERMANY))
    return "${format.format(value)} RSD"
}