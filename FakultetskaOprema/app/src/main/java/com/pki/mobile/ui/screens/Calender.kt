package com.pki.mobile.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pki.mobile.R
import com.pki.mobile.data.BusySlot
import com.pki.mobile.data.local
import com.pki.mobile.data.text
import com.pki.mobile.data.timeText
import com.pki.mobile.ui.components.*
import com.pki.mobile.ui.theme.C
import java.time.LocalDate
import java.time.LocalDateTime

private data class Slot(val start: LocalDateTime, val end: LocalDateTime, val free: Boolean)

// Zauzeti termini + slobodni blokovi po 2 sata od 08 do 20h
private fun slotsFor(day: LocalDate, busy: List<BusySlot>): List<Slot> {
    val now = LocalDateTime.now()
    val dayStart = day.atStartOfDay()
    val dayEnd = dayStart.plusDays(1)
    val taken = busy.map { it.startAt.local() to it.endAt.local() }
        .filter { it.first < dayEnd && it.second > dayStart }
        .map { maxOf(it.first, dayStart) to minOf(it.second, dayEnd) }
        .sortedBy { it.first }

    val result = mutableListOf<Slot>()
    taken.forEach { result += Slot(it.first, it.second, false) }

    var cursor = day.atTime(8, 0)
    val close = day.atTime(20, 0)
    fun fill(until: LocalDateTime) {
        while (cursor < until) {
            val end = minOf(cursor.plusHours(2), until)
            result += Slot(cursor, end, cursor > now)
            cursor = end
        }
    }
    taken.forEach { (from, to) ->
        fill(minOf(from, close))
        if (to > cursor) cursor = to
    }
    fill(close)
    return result.sortedBy { it.start }
}

fun LocalDateTime.endText(start: LocalDateTime) =
    if (toLocalDate() != start.toLocalDate()) "24:00" else timeText()

@Composable
fun ReservationCalendar(busy: List<BusySlot>, onReserve: (LocalDateTime, LocalDateTime) -> Unit) {
    val today = remember { LocalDate.now() }
    var day by remember { mutableStateOf(today) }
    var from by remember(day) { mutableStateOf<LocalDateTime?>(null) }
    var to by remember(day) { mutableStateOf<LocalDateTime?>(null) }
    var error by remember(day) { mutableStateOf<String?>(null) }

    CenterTxt("Kalendar rezervacija", 476, color = C.Brown, weight = FontWeight.Bold, x = 29, width = 356)

    // strelice menjaju nedelju
    Block(136, 520, 140, 22, C.Field)
    Icon(R.drawable.ic_prev, 144, 525, 6, 12)
    Box(Modifier.at(134, 516).size(28.dp, 30.dp).clickable { day = maxOf(today, day.minusWeeks(1)) })
    val months = listOf(
        "Januar", "Februar", "Mart", "April", "Maj", "Jun",
        "Jul", "Avgust", "Septembar", "Oktobar", "Novembar", "Decembar",
    )
    CenterTxt("${months[day.monthValue - 1]} ${day.year}", 524, 11, C.Dark, FontWeight.SemiBold, x = 156, width = 100)
    Icon(R.drawable.ic_next, 262, 525, 6, 12)
    Box(Modifier.at(250, 516).size(28.dp, 30.dp).clickable { day = day.plusWeeks(1) })

    // dani u nedelji
    val monday = day.minusDays((day.dayOfWeek.value - 1).toLong())
    val columns = listOf(62, 103, 145, 188, 230, 272, 316)
    listOf("Pon", "Uto", "Sre", "Čet", "Pet", "Sub", "Ned").forEachIndexed { i, name ->
        val date = monday.plusDays(i.toLong())
        val past = date < today
        CenterTxt(name, 560, 11, Color(0xFF7F3401), FontWeight.Bold, x = columns[i], width = 40)
        Block(
            columns[i], 579, 40, 20,
            color = if (date == day) Color(0xFFDFC29C) else C.Field,
            radius = 6,
            onClick = if (past) null else ({ day = date }),
        ) {
            BasicText(
                date.dayOfMonth.toString(), Modifier.align(Alignment.Center),
                style = textStyle(10, FontWeight.Normal, if (past) C.Muted else C.Dark),
            )
        }
    }

    Txt("Termini za ${day.text()}", 58, 641, 16, weight = FontWeight.Bold)

    // izabrani susedni termini spajaju se u jedan
    val f = from
    val t = to
    val chips = mutableListOf<Pair<Slot, Boolean>>()
    var merged = false
    slotsFor(day, busy).forEach { slot ->
        val selected = slot.free && f != null && t != null && slot.start >= f && slot.end <= t
        if (!selected) {
            chips += slot to false
        } else if (!merged) {
            chips += Slot(f!!, t!!, true) to true
            merged = true
        }
    }

    val rows = chips.chunked(4)
    Box(Modifier.at(0, 673).fillMaxWidth().height(46.dp).verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height((rows.size * 24).dp)) {
            rows.forEachIndexed { row, list ->
                list.forEachIndexed { column, (slot, selected) ->
                    val color = when {
                        !slot.free -> Color(0xFFD8D5D1)
                        selected -> Color(0xFFF2BE7A)
                        else -> Color(0xFFFBE8D0)
                    }
                    Block(
                        63 + column * 74, row * 24, 62, 20, color, 6,
                        onClick = if (!slot.free) null else ({
                            error = null
                            when {
                                selected -> { from = null; to = null }
                                f != null && t != null && slot.start == t -> to = slot.end
                                f != null && slot.end == f -> from = slot.start
                                else -> { from = slot.start; to = slot.end }
                            }
                        }),
                    ) {
                        if (!slot.free) {
                            Canvas(Modifier.fillMaxSize()) {
                                drawLine(Color(0xFFA5A5A5), Offset(3f, size.height - 3f), Offset(size.width - 3f, 3f), density)
                            }
                        }
                        BasicText(
                            "${slot.start.timeText()}-${slot.end.endText(slot.start)}",
                            Modifier.align(Alignment.Center),
                            style = textStyle(8, FontWeight.Normal, C.Dark),
                        )
                    }
                }
            }
        }
    }

    error?.let { CenterTxt(it, 723, 11, C.Red) }
    PillButton("Rezerviši termin", 115, 744, 170, 28, textSize = 16) {
        val start = from
        val end = to
        if (start == null || end == null) error = "Izaberite termin."
        else onReserve(start, end)
    }
}