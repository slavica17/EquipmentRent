package com.pki.mobile.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pki.mobile.R
import com.pki.mobile.ui.theme.C

enum class Tab(val route: String) {
    CATALOG("catalog"), RESERVATIONS("reservations"), NOTIFICATIONS("notifications"), PROFILE("profile")
}

@Composable
fun BottomBar(active: Tab, onTab: (Tab) -> Unit, onLogout: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().navigationBarsPadding().height(74.dp)) {
        Block(21, 0, 370, 57) {
            NavItem(R.drawable.ic_nav_catalog, "Katalog", 0, 26, 5, 78, active == Tab.CATALOG) { onTab(Tab.CATALOG) }
            NavItem(R.drawable.ic_nav_calendar, "Rezervacije", 74, 103, 8, 90, active == Tab.RESERVATIONS) { onTab(Tab.RESERVATIONS) }
            NavItem(R.drawable.ic_nav_bell, "Obaveštenja", 164, 191, 8, 92, active == Tab.NOTIFICATIONS) { onTab(Tab.NOTIFICATIONS) }
            NavItem(R.drawable.ic_nav_user, "Profil", 252, 266, 8, 54, active == Tab.PROFILE) { onTab(Tab.PROFILE) }
            NavItem(R.drawable.ic_nav_logout, "Odjava", 306, 330, 10, 60, false, 15, 22, onLogout)
        }
    }
}

@Composable
private fun NavItem(
    @DrawableRes icon: Int, label: String,
    x: Int, iconX: Int, iconY: Int, width: Int,
    active: Boolean,
    iconWidth: Int = 25, iconHeight: Int = 25,
    onClick: () -> Unit,
) {
    Box(Modifier.at(x, 0).size(width.dp, 57.dp).clickable(onClick = onClick)) {
        Icon(icon, iconX - x, iconY, iconWidth, iconHeight)
        Txt(
            label, 0, 31, 13, if (label == "Katalog") Color(0xFF947456) else C.Muted,
            FontWeight.SemiBold, width = width, align = TextAlign.Center,
        )
        if (active) Block((width - 20) / 2, 51, 20, 3, C.Button, 1)
    }
}