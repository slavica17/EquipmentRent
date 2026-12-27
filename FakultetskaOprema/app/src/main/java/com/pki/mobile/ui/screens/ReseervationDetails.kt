package com.pki.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.pki.mobile.R
import com.pki.mobile.data.*
import com.pki.mobile.ui.components.*
import com.pki.mobile.ui.theme.C
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant

@Composable
fun ReservationDetailsScreen(id: Int, onBack: () -> Unit, onPickedUp: () -> Unit) {
    var reservation by remember { mutableStateOf<Reservation?>(null) }
    var equipment by remember { mutableStateOf<Equipment?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(id) {
        try {
            val r = Api.reservation(id)
            equipment = Api.equipment(r.equipmentId)
            reservation = r
        } catch (e: ApiException) {
            error = e.message
        }
    }

    Box(Modifier.fillMaxSize().background(C.Bg)) {
        Block(29, 121, 356, 685, C.White, 25)
        Back(52, 143, onBack)
        Txt("Detalji rezervacije", 80, 142, 20, C.Brown, FontWeight.Bold)
        error?.let { CenterTxt(it, 619, 14, C.Red, x = 45, width = 324) }

        val r = reservation
        val item = equipment
        if (r != null && item != null) {
            EquipmentImage(r.equipmentPhotoUrl, 63, 210, 80)
            Txt(r.equipmentName, 159, 215, 20, C.Dark, FontWeight.SemiBold, width = 215, maxLines = 1)
            Txt(item.type, 161, 244, 16)
            Txt("${money(r.pricePerHour)} RSD/h", 165, 269, color = C.Brown, weight = FontWeight.Bold)
            Txt(statusText(r.status), 220, 318, color = statusColor(r.status), weight = FontWeight.SemiBold,
                width = 125, align = TextAlign.End)

            Icon(R.drawable.ic_calendar, 64, 368, 28)
            Txt("Datum", 96, 374, color = C.Brown, weight = FontWeight.Bold)
            Icon(R.drawable.ic_clock, 68, 417, 18)
            Txt("Vreme početka", 96, 418, color = C.Brown, weight = FontWeight.Bold)
            Icon(R.drawable.ic_clock, 68, 466, 18)
            Txt("Vreme završetka", 96, 467, color = C.Brown, weight = FontWeight.Bold)
            Block(228, 366, 140, 125, C.Panel)
            CenterTxt(r.startAt.dateText(), 372, x = 228, width = 140)
            CenterTxt(r.startAt.timeText(), 416, x = 228, width = 140)
            CenterTxt(r.endAt.timeText(), 466, x = 228, width = 140)

            val minutes = Duration.between(r.startAt, r.endAt).toMinutes()
            CenterTxt("Procenjena cena  ${rsd(minutes / 60.0 * r.pricePerHour)}", 671, 16, C.Brown,
                FontWeight.Bold, x = 29, width = 356)

            if (r.status == ReservationState.RESERVED) {
                // preuzimanje je moguće od sat vremena pre početka
                val opensAt = r.startAt.minus(Duration.ofMinutes(60))
                Icon(R.drawable.ic_info, 56, 571, 25)
                Txt("Dugme za potvrdu biće aktivno sat vremena pre početka rezervacije", 89, 566, 16, C.Info,
                    width = 280)

                PillButton("Potvrdi preuzimanje", 115, 726, 170, 35) {
                    if (Instant.now().isBefore(opensAt)) {
                        error = "Preuzimanje je moguće od ${opensAt.dateText()} u ${opensAt.timeText()}."
                    } else {
                        scope.launch {
                            try {
                                Api.pickUp(r.id)
                                onPickedUp()
                            } catch (e: ApiException) {
                                error = e.message
                            }
                        }
                    }
                }
            } else if (r.status == ReservationState.EXPIRED) {
                CenterTxt("Rezervacija je istekla.", 571, 16, C.Expired)
            }
        }
    }
}