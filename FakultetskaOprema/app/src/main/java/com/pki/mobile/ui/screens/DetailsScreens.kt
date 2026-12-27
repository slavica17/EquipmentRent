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
import com.pki.mobile.data.Api
import com.pki.mobile.data.ApiException
import com.pki.mobile.data.BusySlot
import com.pki.mobile.data.Equipment
import com.pki.mobile.data.rsd
import com.pki.mobile.ui.components.*
import com.pki.mobile.ui.theme.C
import java.time.LocalDateTime

@Composable
fun EquipmentDetailsScreen(id: Int, onBack: () -> Unit, onReserve: (LocalDateTime, LocalDateTime) -> Unit) {
    var equipment by remember { mutableStateOf<Equipment?>(null) }
    var message by remember { mutableStateOf("Učitavanje...") }
    var busy by remember { mutableStateOf<List<BusySlot>>(emptyList()) }

    LaunchedEffect(id) {
        try {
            busy = Api.busy(id)
            equipment = Api.equipment(id)
        } catch (e: ApiException) {
            message = e.message ?: "Greška."
        }
    }

    Box(Modifier.fillMaxSize().background(C.Bg)) {
        Block(29, 118, 356, 682, C.White, 25)
        Back(52, 148, onBack)
        Txt("Detalji opreme", 82, 146, 20, C.Brown, FontWeight.Bold)

        val item = equipment
        if (item == null) {
            CenterTxt(message, 300)
        } else {
            EquipmentImage(item.photoUrl, 58, 210, 80)
            Txt(item.name, 154, 224, 20, C.Dark, FontWeight.SemiBold, width = 220, maxLines = 1)
            Txt(item.type, 156, 253, 16)
            if (item.status == "AVAILABLE") {
                Txt("Dostupna", 292, 288, color = C.Green, weight = FontWeight.SemiBold)
            } else {
                Txt("Nedostupna", 280, 288, color = C.Red, weight = FontWeight.SemiBold)
            }
            Txt(item.description, 58, 320, width = 312, maxLines = 4)
            Txt("Cena po satu: ${rsd(item.pricePerHour)}", 55, 400, color = C.Brown, weight = FontWeight.Bold)
            Block(51, 445, 320, 1, C.Muted, 0)
            ReservationCalendar(busy, onReserve)
        }
    }
}