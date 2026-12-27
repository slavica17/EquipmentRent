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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pki.mobile.R
import com.pki.mobile.data.Api
import com.pki.mobile.data.ApiException
import com.pki.mobile.data.Equipment
import com.pki.mobile.ui.components.*
import com.pki.mobile.ui.theme.C

@Composable
fun CatalogScreen(onOpen: (Int) -> Unit) {
    var list by remember { mutableStateOf<List<Equipment>>(emptyList()) }
    var message by remember { mutableStateOf<String?>("Učitavanje...") }

    // izvršava se jednom, kad se ekran otvori
    LaunchedEffect(Unit) {
        try {
            list = Api.equipment()
            message = if (list.isEmpty()) "Trenutno nema dostupne opreme." else null
        } catch (e: ApiException) {
            message = e.message
        }
    }

    Box(Modifier.fillMaxSize().background(C.Bg)) {
        Block(48, 175, 75, 75, C.Circle, 38)
        Icon(R.drawable.ic_logo, 68, 195, 35)
        Txt("Katalog opreme", 146, 198, 24, C.Brown, FontWeight.Bold)
        CenterTxt("Izaberi opremu koju želiš da rezervišeš", 286, 16, x = 20, width = 372)
        message?.let { CenterTxt(it, 370, 16) }

        LazyColumn(Modifier.at(0, 347).fillMaxWidth().height(465.dp)) {
            items(list, key = { it.id }) { item ->
                Box(Modifier.fillMaxWidth().height(138.dp)) {
                    Block(30, 0, 352, 110, radius = 14, onClick = { onOpen(item.id) }) {
                        EquipmentImage(item.photoUrl, 30, 24, 50)
                        Txt(item.name, 108, 25, 20, C.Dark, FontWeight.SemiBold, width = 210, maxLines = 1)
                        Txt("Pogledajte detalje", 108, 59, 16)
                        Icon(R.drawable.ic_chevron, 326, 46, 15)
                    }
                }
            }
        }
    }
}