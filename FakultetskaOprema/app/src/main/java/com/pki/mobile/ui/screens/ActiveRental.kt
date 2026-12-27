package com.pki.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.pki.mobile.R
import com.pki.mobile.data.*
import com.pki.mobile.ui.components.*
import com.pki.mobile.ui.theme.C
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.Instant

@Composable
fun ActiveRentalScreen(id: Int, onBack: () -> Unit, onReturn: () -> Unit, onIssue: () -> Unit) {
    var reservation by remember { mutableStateOf<Reservation?>(null) }
    var equipment by remember { mutableStateOf<Equipment?>(null) }
    var message by remember { mutableStateOf("Učitavanje...") }
    var now by remember { mutableStateOf(Instant.now()) }

    // cena se osvežava sa servera na svakih 30 sekundi
    LaunchedEffect(id) {
        while (true) {
            try {
                val r = Api.reservation(id)
                equipment = Api.equipment(r.equipmentId)
                reservation = r
            } catch (e: ApiException) {
                message = e.message ?: "Greška."
            }
            delay(30_000)
        }
    }
    // proteklo vreme se osvežava svake sekunde
    LaunchedEffect(Unit) {
        while (true) {
            now = Instant.now()
            delay(1_000)
        }
    }

    Box(Modifier.fillMaxSize().background(C.Bg)) {
        Block(27, 118, 356, 685, C.White, 25)
        Back(52, 142, onBack)
        Txt("Aktivno iznajmljivanje", 76, 143, 20, C.Brown, FontWeight.Bold)

        val r = reservation
        val item = equipment
        if (r == null || item == null) {
            CenterTxt(message, 300)
        } else {
            val since = r.pickedUpAt ?: r.startAt

            EquipmentImage(r.equipmentPhotoUrl, 62, 215, 80)
            Txt(r.equipmentName, 158, 220, 20, C.Dark, FontWeight.SemiBold, width = 215, maxLines = 1)
            Txt(item.type, 160, 249, 16)
            Txt("${money(r.pricePerHour)} RSD/h", 164, 274, color = C.Brown, weight = FontWeight.Bold)
            Txt("Aktivno", 265, 326, color = C.Green, weight = FontWeight.SemiBold)

            Icon(R.drawable.ic_calendar, 64, 364, 28)
            Txt("Datum preuzimanja", 96, 370, color = C.Brown, weight = FontWeight.Bold)
            Icon(R.drawable.ic_clock, 66, 404, 18)
            Txt("Vreme preuzimanja", 96, 405, color = C.Brown, weight = FontWeight.Bold)
            Icon(R.drawable.ic_timer, 63, 433, 28)
            Txt("Proteklo vreme", 96, 438, color = C.Brown, weight = FontWeight.Bold)
            Txt(since.dateText(), 257, 371)
            Txt(since.timeText(), 275, 405)
            Txt(durationText(Duration.between(since, now).toMinutes().coerceAtLeast(0)), 275, 441)

            Block(55, 531, 296, 111, C.Panel)
            CenterTxt("Trenutna cena", 545, 20, C.Brown, FontWeight.Bold, x = 55, width = 296)
            CenterTxt(rsd(r.totalPrice ?: 0.0), 577, 20, weight = FontWeight.SemiBold, x = 55, width = 296)
            CenterTxt("Cena se ažurira tokom korišćenja.", 610, 14, x = 55, width = 296)

            PillButton("Vrati opremu", 75, 729, 130, 35, onClick = onReturn)
            PillButton("Prijavi problem", 214, 729, 130, 35, primary = false, onClick = onIssue)
        }
    }
}