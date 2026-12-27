package com.pki.mobile.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pki.mobile.R
import com.pki.mobile.data.*
import com.pki.mobile.ui.components.*
import com.pki.mobile.ui.theme.C
import kotlinx.coroutines.launch

@Composable
fun IssueScreen(id: Int, onBack: () -> Unit) {
    var reservation by remember { mutableStateOf<Reservation?>(null) }
    var description by remember { mutableStateOf("") }
    var photo by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var choosing by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }
    var sent by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val camera = rememberCamera { photo = it; error = null }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            photo = uri.toString()
            error = null
        }
    }

    LaunchedEffect(id) {
        try {
            reservation = Api.reservation(id)
        } catch (e: ApiException) {
            error = e.message
        }
    }

    Box(Modifier.fillMaxSize().background(C.Bg)) {
        Block(23, 104, 365, 689, C.White, 25)
        Back(50, 141, onBack)
        Txt("Prijava problema", 79, 138, 24, C.Brown, FontWeight.Bold)
        error?.let { CenterTxt(it, 639, 14, C.Red) }

        val r = reservation
        if (r != null) {
            EquipmentImage(r.equipmentPhotoUrl, 58, 229, 80)
            Txt(r.equipmentName, 154, 234, 16, C.Dark, FontWeight.SemiBold, width = 220, maxLines = 1)
            Txt("${r.startAt.dateText()} ${r.startAt.timeText()} - ${r.endAt.timeText()}", 156, 262, 12)

            Txt("Opis problema *", 59, 366, color = C.Brown, weight = FontWeight.SemiBold)
            InputField(
                description, { if (it.length <= 300) { description = it; error = null } },
                "Unesite opis problema", 59, 399, 295, 80, textStart = 17, radius = 8, singleLine = false,
            )
            Txt("${description.length}/300", 250, 483, width = 92, align = TextAlign.End)

            Txt("Fotografije *", 59, 513, color = C.Brown, weight = FontWeight.SemiBold)
            Block(53, 540, 301, 85, C.Field, onClick = { choosing = true }) {
                val uri = photo
                if (uri == null) Icon(R.drawable.ic_add_photo, 129, 27, 30)
                else LocalPhoto(uri, Modifier.align(Alignment.Center).size(110.dp, 73.dp))
            }

            PillButton(if (sending) "Šaljem..." else "Prijavi problem", 61, 668, 295, 35, textSize = 20,
                enabled = !sending) {
                val uri = photo
                if (description.isBlank() || uri == null) {
                    error = "Unesite obavezna polja."
                } else {
                    sending = true
                    scope.launch {
                        try {
                            val bytes = jpegBytes(context, uri) ?: throw ApiException("Fotografija se ne može učitati.")
                            Api.reportIssue(id, description.trim(), Api.uploadPhoto("issues", bytes))
                            sent = true
                        } catch (e: ApiException) {
                            error = e.message
                            sending = false
                        }
                    }
                }
            }
        }
    }

    if (choosing) {
        DesignDialog({ choosing = false }, 250, 140) {
            CenterTxt("Dodaj fotografiju", 16, 17, C.Brown, FontWeight.Bold, x = 0, width = 250)
            PillButton("Kamera", 50, 52, 150, 32) {
                choosing = false
                camera()
            }
            PillButton("Galerija", 50, 94, 150, 32, primary = false) {
                choosing = false
                gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        }
    }

    if (sent) {
        DesignDialog(onBack, 250, 120) {
            CenterTxt("Prijava je poslata", 24, 17, C.Brown, FontWeight.Bold, x = 0, width = 250)
            PillButton("U redu", 75, 72, 100, 28, onClick = onBack)
        }
    }
}