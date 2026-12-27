package com.pki.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pki.mobile.R
import com.pki.mobile.data.*
import com.pki.mobile.ui.components.*
import com.pki.mobile.ui.theme.C
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Composable
fun ConfirmScreen(
    id: Int,
    initialStart: LocalDateTime,
    initialEnd: LocalDateTime,
    onBack: () -> Unit,
    onDone: () -> Unit,
) {
    var equipment by remember { mutableStateOf<Equipment?>(null) }
    var start by remember { mutableStateOf(initialStart) }
    var end by remember { mutableStateOf(initialEnd) }
    var picking by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(id) {
        try {
            equipment = Api.equipment(id)
        } catch (e: ApiException) {
            error = e.message
        }
    }

    Box(Modifier.fillMaxSize().background(C.Bg)) {
        Block(27, 119, 356, 684, C.White, 25)
        Back(52, 155, onBack)
        Txt("Potvrda rezervacije", 80, 152, 20, C.Brown, FontWeight.Bold)
        error?.let { CenterTxt(it, 493, 16, C.Red) }

        val item = equipment
        if (item != null) {
            EquipmentImage(item.photoUrl, 63, 235, 80)
            Txt(item.name, 159, 237, 20, C.Dark, FontWeight.SemiBold, width = 215, maxLines = 1)
            Txt(item.type, 161, 266, 16)
            Txt("${money(item.pricePerHour)} RSD/h", 165, 291, color = C.Brown, weight = FontWeight.Bold)

            Icon(R.drawable.ic_calendar, 60, 374, 22)
            Txt("Datum", 92, 376, color = C.Brown, weight = FontWeight.Bold)
            Icon(R.drawable.ic_clock, 63, 413, 18)
            Txt("Vreme početka", 91, 414, color = C.Brown, weight = FontWeight.Bold)
            Icon(R.drawable.ic_clock, 63, 452, 18)
            Txt("Vreme završetka", 89, 453, color = C.Brown, weight = FontWeight.Bold)

            ValueBox(start.toLocalDate().text(), 221, 374, null)
            ValueBox(start.timeText(), 225, 412) { picking = "start" }
            ValueBox(end.endText(start), 224, 453) { picking = "end" }

            val minutes = Duration.between(start, end).toMinutes()
            if (minutes > 0) {
                Block(63, 568, 295, 120, C.Field, 10, C.Border)
                Icon(R.drawable.ic_duration, 83, 586, 24)
                Txt("Trajanje: ${durationText(minutes)}", 116, 590, 15, C.Brown, FontWeight.Bold)
                Txt("Ukupna cena: ${rsd(minutes / 60.0 * item.pricePerHour)}", 116, 635, 16, C.Brown, FontWeight.Bold)
            }

            PillButton("Potvrdi rezervaciju", 115, 716, 170, 32) {
                if (end <= start || start <= LocalDateTime.now()) {
                    error = "Unesite ispravne podatke."
                } else {
                    scope.launch {
                        try {
                            Api.reserve(id, start.instant(), end.instant())
                            onDone()
                        } catch (e: ApiException) {
                            error = e.message
                        }
                    }
                }
            }
        }
    }

    // lista vremena na svakih 30 minuta
    picking?.let { field ->
        val dayStart = start.toLocalDate().atStartOfDay()
        val first = if (field == "start") 0L else ChronoUnit.MINUTES.between(dayStart, start) / 30 + 1
        val last = if (field == "start") 47L else 48L
        DesignDialog({ picking = null }, 220, 360) {
            CenterTxt("Izaberi vreme", 16, 17, C.Brown, FontWeight.Bold, x = 0, width = 220)
            LazyColumn(Modifier.at(0, 50).fillMaxWidth().height(300.dp)) {
                items((first..last).toList()) { half ->
                    val time = dayStart.plusMinutes(half * 30)
                    Box(
                        Modifier.fillMaxWidth().height(40.dp).clickable {
                            error = null
                            if (field == "start") {
                                val length = maxOf(Duration.between(start, end).toMinutes(), 30L)
                                start = time
                                end = minOf(time.plusMinutes(length), dayStart.plusDays(1))
                            } else {
                                end = time
                            }
                            picking = null
                        },
                        Alignment.Center,
                    ) {
                        BasicText(
                            if (half == 48L) "24:00" else time.timeText(),
                            style = textStyle(16, FontWeight.Normal, C.Dark),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ValueBox(text: String, x: Int, y: Int, onClick: (() -> Unit)?) {
    Block(x, y, 140, 25, C.Panel, 5, onClick = onClick) {
        BasicText(text, Modifier.align(Alignment.Center), style = textStyle(15, FontWeight.Normal, C.Muted))
    }
}