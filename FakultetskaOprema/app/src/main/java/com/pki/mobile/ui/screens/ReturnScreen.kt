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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import com.pki.mobile.data.*
import com.pki.mobile.ui.components.*
import com.pki.mobile.ui.theme.C
import kotlinx.coroutines.launch
import java.time.Duration

@Composable
fun ReturnScreen(id: Int, onBack: () -> Unit, onDone: () -> Unit) {
    var reservation by remember { mutableStateOf<Reservation?>(null) }
    var photos by remember { mutableStateOf(listOf<String>()) }
    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<Reservation?>(null) }
    var sending by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val camera = rememberCamera { photos = photos + it; error = null }

    LaunchedEffect(id) {
        try {
            reservation = Api.reservation(id)
        } catch (e: ApiException) {
            error = e.message
        }
    }

    Box(Modifier.fillMaxSize().background(C.Bg)) {
        Block(27, 116, 356, 685, C.White, 25)
        Back(55, 147, onBack)
        Txt("Vrati opremu", 83, 146, 20, C.Brown, FontWeight.Bold)
        error?.let { CenterTxt(it, 511, 12, C.Red, x = 62, width = 289) }

        val r = reservation
        if (r != null) {
            EquipmentImage(r.equipmentPhotoUrl, 62, 217, 80)
            Txt(r.equipmentName, 158, 222, 16, C.Dark, FontWeight.SemiBold, width = 215, maxLines = 1)
            Txt("${r.startAt.dateText()} ${r.startAt.timeText()} - ${r.endAt.timeText()}", 158, 250, 12)

            Txt("Fotografije pri vraćanju *", 62, 356, 16, C.Brown, FontWeight.Bold)
            Block(62, 391, 289, 111, C.Panel)
            PhotoStrip(62, 421, 289, photos, onAdd = camera, onRemove = { photos = photos - it })

            PillButton(if (sending) "Šaljem..." else "Potvrdi vraćanje", 127, 540, 150, 35, enabled = !sending) {
                if (photos.isEmpty()) {
                    error = "Dodajte najmanje jednu fotografiju."
                } else {
                    sending = true
                    scope.launch {
                        try {
                            val paths = photos.map {
                                val bytes = jpegBytes(context, it) ?: throw ApiException("Fotografija se ne može učitati.")
                                Api.uploadPhoto("returns", bytes)
                            }
                            result = Api.giveBack(id, paths)
                        } catch (e: ApiException) {
                            error = e.message
                            sending = false
                        }
                    }
                }
            }
        }
    }

    // prozor sa konačnom cenom
    result?.let { r ->
        val minutes = Duration.between(r.pickedUpAt ?: r.startAt, r.returnedAt ?: r.endAt).toMinutes()
        DesignDialog(onDone, 250, 140) {
            CenterTxt("Oprema uspešno vraćena", 13, 16, C.Brown, FontWeight.Bold, x = 0, width = 250)
            Txt("Trajanje: ${durationText(minutes)}", 17, 43, 16, weight = FontWeight.SemiBold)
            Txt("Konačna cena: ${rsd(r.totalPrice ?: 0.0)}", 17, 70, 16, weight = FontWeight.SemiBold)
            PillButton("U redu", 69, 100, 100, 25, onClick = onDone)
        }
    }
}