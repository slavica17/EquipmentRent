package com.pki.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.pki.mobile.data.Api
import com.pki.mobile.data.ReservationState
import com.pki.mobile.ui.components.BottomBar
import com.pki.mobile.ui.components.CenterTxt
import com.pki.mobile.ui.components.DesignScale
import com.pki.mobile.ui.components.Tab
import com.pki.mobile.ui.screens.ActiveRentalScreen
import com.pki.mobile.ui.screens.CatalogScreen
import com.pki.mobile.ui.screens.ConfirmScreen
import com.pki.mobile.ui.screens.EquipmentDetailsScreen
import com.pki.mobile.ui.screens.LoginScreen
import com.pki.mobile.ui.screens.MyReservationsScreen
import com.pki.mobile.ui.screens.RegisterScreen
import com.pki.mobile.ui.screens.ReservationDetailsScreen
import com.pki.mobile.ui.theme.C
import com.pki.mobile.ui.theme.FakultetskaOpremaTheme
import java.time.LocalDateTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FakultetskaOpremaTheme {
                DesignScale {
                    var screen by remember { mutableStateOf("login") }
                    var equipmentId by remember { mutableStateOf(0) }
                    var start by remember { mutableStateOf(LocalDateTime.now()) }
                    var end by remember { mutableStateOf(LocalDateTime.now()) }
                    var reservationId by remember { mutableStateOf(0) }

                    BackHandler(enabled = screen != "login" && screen != "catalog") {
                        screen = when (screen) {
                            "register" -> "login"
                            "confirm" -> "equipment"
                            "reservation", "active", "history" -> "reservations"
                            "return", "issue" -> "active"
                            else -> "catalog"
                        }
                    }

                    Box(Modifier.fillMaxSize().background(C.Bg)) {
                        when (screen) {
                            "login" -> LoginScreen(
                                onLoggedIn = { screen = "catalog" },
                                onRegister = { screen = "register" },
                            )
                            "register" -> RegisterScreen(onBack = { screen = "login" })
                            "catalog" -> CatalogScreen(onOpen = { id ->
                                equipmentId = id
                                screen = "equipment"
                            })
                            "equipment" -> EquipmentDetailsScreen(
                                equipmentId,
                                onBack = { screen = "catalog" },
                                onReserve = { from, to ->
                                    start = from
                                    end = to
                                    screen = "confirm"
                                },
                            )
                            "confirm" -> ConfirmScreen(
                                equipmentId, start, end,
                                onBack = { screen = "equipment" },
                                onDone = { screen = "reservations" },
                            )
                            "reservations" -> MyReservationsScreen(
                                onOpen = { r ->
                                    reservationId = r.id
                                    screen = if (r.status == ReservationState.ACTIVE) "active" else "reservation"
                                },
                                onHistory = { screen = "history" },
                            )
                            "reservation" -> ReservationDetailsScreen(
                                reservationId,
                                onBack = { screen = "reservations" },
                                onPickedUp = { screen = "active" },
                            )
                            "active" -> ActiveRentalScreen(
                                reservationId,
                                onBack = { screen = "reservations" },
                                onReturn = { screen = "return" },
                                onIssue = { screen = "issue" },
                            )
                            "return" -> com.pki.mobile.ui.screens.ReturnScreen(
                                reservationId,
                                onBack = { screen = "active" },
                                onDone = { screen = "reservations" },
                            )
                            "issue" -> com.pki.mobile.ui.screens.IssueScreen(reservationId, onBack = { screen = "active" })
                            "history" -> com.pki.mobile.ui.screens.HistoryScreen(
                                onBack = { screen = "reservations" },
                                onExpired = { reservationId = it; screen = "reservation" },
                            )
                            "notifications" -> com.pki.mobile.ui.screens.NotificationsScreen()
                            "profile" -> com.pki.mobile.ui.screens.ProfileScreen(onSaved = { screen = "catalog" })
                        }

                        // donja traka se ne vidi na prijavi i registraciji
                        if (screen != "login" && screen != "register") {
                            val active = when (screen) {
                                "reservations", "reservation", "active", "history", "return", "issue" -> Tab.RESERVATIONS
                                "notifications" -> Tab.NOTIFICATIONS
                                "profile" -> Tab.PROFILE
                                else -> Tab.CATALOG
                            }
                            BottomBar(
                                active = active,
                                onTab = { screen = it.route },
                                onLogout = {
                                    Api.token = null
                                    screen = "login"
                                },
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                        }
                    }
                }
            }
        }
    }
}