package com.pki.mobile.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pki.mobile.R
import com.pki.mobile.data.*
import com.pki.mobile.ui.components.*
import com.pki.mobile.ui.theme.C
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun NotificationsScreen() {
    var list by remember { mutableStateOf<List<AppNotification>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    suspend fun load() {
        try {
            list = Api.notifications()
            error = null
        } catch (e: ApiException) {
            error = e.message
        }
    }

    // osvežava se na svakih 30 sekundi
    LaunchedEffect(Unit) {
        while (true) {
            load()
            delay(30_000)
        }
    }

    Block(27, 144, 356, 659, C.White, 25)
    Block(54, 194, 70, 70, C.Circle, 35)
    Icon(R.drawable.ic_nav_bell, 71, 211, 36)
    Txt("Obaveštenja", 149, 216, 24, C.Brown, FontWeight.Bold)

    val all = list
    error?.let { CenterTxt(it, 290, 14, C.Red) }
    if (all != null && all.isEmpty()) {
        Icon(R.drawable.ic_info, 53, 337, 25, tint = C.Muted)
        Txt("Trenutno nema obaveštenja.", 83, 340, 16, Color(0xFF676767), FontWeight.SemiBold)
    }

    if (all != null) {
        LazyColumn(Modifier.at(0, 319).fillMaxWidth().height(470.dp)) {
            items(all, key = { it.id }) { n ->
                NotificationRow(n) {
                    if (!n.read) scope.launch {
                        try {
                            Api.markRead(n.id)
                            load()
                        } catch (e: ApiException) {
                            error = e.message
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationRow(n: AppNotification, onClick: () -> Unit) {
    val started = n.message.startsWith("Započeto")
    val background = if (started) Color(0xFFFBEAE8) else Color(0xFFE5F6E0)
    val border = if (started) Color(0xFFFEC07E) else Color(0xFF0D8B04)

    Box(Modifier.fillMaxWidth().height(96.dp)) {
        Block(46, 0, 320, 82, background, 8, border, onClick) {
            Icon(R.drawable.ic_info, 7, 18, 25, tint = C.Muted)
            Txt(
                n.message.replace("\n", " "), 37, 14, 13,
                if (n.read) C.Muted else C.Dark,
                if (n.read) FontWeight.Normal else FontWeight.SemiBold,
                width = 272, maxLines = 3,
            )
            Txt(n.createdAt.dateText(), 39, 64, 12)
            if (!n.read) Block(306, 66, 8, 8, C.Info, 4)
        }
    }
}