package com.pki.mobile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.pki.mobile.R

// Boje iz Figme
object C {
    val Bg = Color(0xFFF8F3ED)
    val White = Color(0xFFFFFFFF)
    val Field = Color(0xFFFAF7F3)
    val Border = Color(0xFFE8DDD0)
    val Button = Color(0xFFAA896C)
    val Brown = Color(0xFF76583F)
    val Dark = Color(0xFF29231F)
    val Muted = Color(0xFF8B8178)
    val Circle = Color(0xFFF0E5D9)
    val Panel = Color(0xFFF6EAE0)
    val Red = Color(0xFFE71111)
    val RedBorder = Color(0xFFFF0808)
    val Green = Color(0xFF429218)
    val Orange = Color(0xFFCD5201)
    val Info = Color(0xFFE36C02)
    val Expired = Color(0xFF4C4C4E)
    val Arrow = Color(0xFF746B5D)
}

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

val InstrumentSans = FontFamily(Font(R.font.instrument_sans_bold, FontWeight.Bold))

@Composable
fun FakultetskaOpremaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = C.Button, background = C.Bg, surface = C.White),
        content = content,
    )
}