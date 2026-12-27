package com.pki.mobile.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pki.mobile.R
import com.pki.mobile.data.*
import com.pki.mobile.ui.components.*
import com.pki.mobile.ui.theme.C
import java.time.Duration

@Composable
fun HistoryScreen(onBack: () -> Unit, onExpired: (Int) -> Unit) {
    var all by remember { mutableStateOf<List<Reservation>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf<Reservation?>(null) }

    LaunchedEffect(Unit) {
        try {
            all = Api.myReservations()
        } catch (e: ApiException) {
            error = e.message
        }
    }

    // detalji izabranog iznajmljivanja
    val chosen = selected
    if (chosen != null) {
        BackHandler { selected = null }
        RentalDetails(chosen, onBack = { selected = null })
        return
    }

    Block(27, 129, 356, 674, C.White, 25)
    Back(54, 174, onBack)
    Txt("Istorija iznajmljivanja", 82, 173, 19, C.Brown, FontWeight.Bold)

    val list = all?.filter {
        it.status == ReservationState.FINISHED || it.status == ReservationState.EXPIRED
    }
    error?.let { CenterTxt(it, 300, 14, C.Red) }
    if (list != null && list.isEmpty()) CenterTxt("Još niste iznajmljivali opremu.", 340, 16)

    if (list != null) {
        LazyColumn(Modifier.at(0, 272).fillMaxWidth().height(520.dp)) {
            items(list, key = { it.id }) { r ->
                ReservationRow(r, showPrice = true) {
                    if (r.status == ReservationState.FINISHED) selected = r else onExpired(r.id)
                }
            }
        }
    }
}

@Composable
private fun RentalDetails(r: Reservation, onBack: () -> Unit) {
    var type by remember { mutableStateOf("") }

    LaunchedEffect(r.equipmentId) {
        try {
            type = Api.equipment(r.equipmentId).type
        } catch (e: ApiException) {
            // tip opreme nije obavezan za prikaz
        }
    }

    val from = r.pickedUpAt ?: r.startAt
    val to = r.returnedAt ?: r.endAt

    Block(27, 123, 356, 680, C.White, 25)
    Back(57, 161, onBack)
    Txt("Detalji iznajmljene opreme", 84, 159, 18, C.Brown, FontWeight.Bold)

    EquipmentImage(r.equipmentPhotoUrl, 58, 221, 80)
    Txt(r.equipmentName, 159, 234, 20, C.Dark, FontWeight.SemiBold, width = 215)
    Txt(type, 159, 262, 16)
    Txt("Završeno", 220, 314, 18, C.Green, FontWeight.SemiBold, width = 116, align = TextAlign.End)

    Icon(R.drawable.ic_calendar, 64, 375, 28)
    Txt("Datum", 96, 381, color = C.Brown, weight = FontWeight.Bold)
    Icon(R.drawable.ic_clock, 68, 416, 18)
    Txt("Vreme početka", 96, 416, color = C.Brown, weight = FontWeight.Bold)
    Icon(R.drawable.ic_clock, 68, 451, 18)
    Txt("Vreme završetka", 96, 452, color = C.Brown, weight = FontWeight.Bold)

    Block(227, 371, 140, 110, C.Panel)
    CenterTxt(from.dateText(), 378, weight = FontWeight.SemiBold, x = 227, width = 140)
    CenterTxt(from.timeText(), 411, weight = FontWeight.SemiBold, x = 227, width = 140)
    CenterTxt(to.timeText(), 451, weight = FontWeight.SemiBold, x = 227, width = 140)

    CenterTxt("Fotografije pri vraćanju", 528, color = C.Dark, weight = FontWeight.SemiBold, x = 27, width = 356)
    Block(72, 569, 281, 91, C.Panel)
    r.returnPhotoUrls.take(3).forEachIndexed { i, path ->
        ServerPhoto(path, Modifier.at(86 + i * 88, 588).size(78.dp, 50.dp))
    }

    val price = r.totalPrice
    if (price != null) {
        CenterTxt("Konačna cena  ${rsd(price)}", 700, 16, C.Brown, FontWeight.Bold, x = 27, width = 356)
    }
    val minutes = Duration.between(from, to).toMinutes()
    CenterTxt("trajanje ${durationText(minutes)}", 725, 16, x = 27, width = 356)
}