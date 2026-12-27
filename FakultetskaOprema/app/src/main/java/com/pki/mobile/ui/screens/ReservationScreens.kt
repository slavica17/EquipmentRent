package com.pki.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pki.mobile.data.*
import com.pki.mobile.ui.components.*
import com.pki.mobile.ui.theme.C

fun statusText(state: ReservationState) = when (state) {
    ReservationState.RESERVED -> "Rezervisano"
    ReservationState.ACTIVE -> "Aktivno"
    ReservationState.FINISHED -> "Završeno"
    ReservationState.EXPIRED -> "Isteklo"
}

fun statusColor(state: ReservationState): Color = when (state) {
    ReservationState.RESERVED -> C.Orange
    ReservationState.ACTIVE, ReservationState.FINISHED -> C.Green
    ReservationState.EXPIRED -> C.Expired
}

// jedna kartica u listi
@Composable
fun ReservationRow(r: Reservation, showPrice: Boolean, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(137.dp)) {
        Block(57, 0, 295, 120, C.Field, 10, C.Border, onClick) {
            EquipmentImage(r.equipmentPhotoUrl, 19, 20, 60)
            Txt(r.equipmentName, 87, 24, 16, C.Dark, FontWeight.SemiBold, width = 180, maxLines = 1)
            Txt("${r.startAt.dateText()} ${r.startAt.timeText()}-${r.endAt.timeText()}", 89, 50, 13)
            if (showPrice && r.totalPrice != null) Txt(rsd(r.totalPrice), 89, 66, 13)
            Txt(">", 272, 46, 15, C.Arrow)
            Txt(statusText(r.status), 140, 83, 15, statusColor(r.status), FontWeight.SemiBold,
                width = 138, align = TextAlign.End)
        }
    }
}

@Composable
fun MyReservationsScreen(onOpen: (Reservation) -> Unit, onHistory: () -> Unit) {
    var list by remember { mutableStateOf<List<Reservation>>(emptyList()) }
    var message by remember { mutableStateOf<String?>("Učitavanje...") }

    LaunchedEffect(Unit) {
        try {
            list = Api.myReservations()
                .filter { it.status == ReservationState.ACTIVE || it.status == ReservationState.RESERVED }
                .sortedBy { it.startAt }
                .sortedBy { it.status != ReservationState.ACTIVE } // aktivna je prva
            message = if (list.isEmpty()) "Nemate aktivnih rezervacija." else null
        } catch (e: ApiException) {
            message = e.message
        }
    }

    Box(Modifier.fillMaxSize().background(C.Bg)) {
        Block(27, 143, 356, 659, C.White, 25)
        CenterTxt("Moje rezervacije", 191, 20, C.Brown, FontWeight.Bold, x = 27, width = 356)
        PillButton("Aktivne", 101, 264, 100, 25) {}
        PillButton("Završene", 216, 264, 100, 25, primary = false, onClick = onHistory)
        message?.let { CenterTxt(it, 360, 16) }

        LazyColumn(Modifier.at(0, 317).fillMaxWidth().height(420.dp)) {
            items(list, key = { it.id }) { r ->
                ReservationRow(r, showPrice = false) { onOpen(r) }
            }
        }
        PillButton("Pogledaj istoriju", 123, 750, 150, 35, primary = false, onClick = onHistory)
    }
}