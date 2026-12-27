package com.pki.mobile.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import com.pki.mobile.R
import com.pki.mobile.data.*
import com.pki.mobile.ui.components.*
import com.pki.mobile.ui.theme.C
import com.pki.mobile.ui.theme.InstrumentSans
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(onSaved: () -> Unit) {
    var user by remember { mutableStateOf<User?>(null) }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var changingPassword by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    fun fill(u: User) {
        user = u
        firstName = u.firstName
        lastName = u.lastName
        phone = u.phone
        email = u.email
    }

    LaunchedEffect(Unit) {
        try {
            fill(Api.me())
        } catch (e: ApiException) {
            error = e.message
        }
    }

    if (changingPassword) {
        BackHandler { changingPassword = false }
        PasswordForm(onBack = { changingPassword = false })
        return
    }

    Block(26, 163, 356, 581, C.White, 25)
    CenterTxt("Moj profil", 189, 24, C.Brown, FontWeight.Bold, x = 26, width = 356)
    Icon(R.drawable.ic_avatar, 172, 239, 65, 66)
    user?.let { CenterTxt("${it.firstName} ${it.lastName}", 317, 16, C.Brown, FontWeight.Bold) }
    CenterTxt("Korisnik", 341)
    Txt("Lični podaci", 58, 371, 17, Color(0xFF785C45), FontWeight.Bold, family = InstrumentSans)

    Txt("Ime *", 62, 411, color = C.Brown, weight = FontWeight.SemiBold)
    InputField(firstName, { firstName = it; error = null }, "", 148, 413, 190, 25,
        textStart = 9, textSize = 12, background = C.White, borderColor = C.Button, radius = 5)
    Txt("Prezime *", 61, 444, color = C.Brown, weight = FontWeight.SemiBold)
    InputField(lastName, { lastName = it; error = null }, "", 148, 442, 190, 25,
        textStart = 9, textSize = 12, background = C.White, borderColor = C.Button, radius = 5)
    Txt("Telefon *", 61, 474, color = C.Brown, weight = FontWeight.SemiBold)
    InputField(phone, { phone = it; error = null }, "", 148, 473, 190, 25,
        textStart = 9, textSize = 12, background = C.White, borderColor = C.Button, radius = 5,
        keyboard = KeyboardType.Phone)
    Txt("Email *", 61, 507, color = C.Brown, weight = FontWeight.SemiBold)
    InputField(email, { email = it; error = null }, "", 148, 506, 190, 25,
        textStart = 9, textSize = 12, background = C.White, borderColor = C.Button, radius = 5,
        keyboard = KeyboardType.Email)

    error?.let { CenterTxt(it, 548, 14, C.Red) }

    PillButton("Promeni lozinku", 61, 584, 295, 45, textSize = 20, primary = false) {
        changingPassword = true
    }
    PillButton("Sačuvaj izmene", 61, 639, 295, 45, textSize = 20) {
        if (listOf(firstName, lastName, phone, email).any { it.isBlank() }) {
            error = "Morate uneti obavezna polja."
        } else {
            scope.launch {
                try {
                    fill(Api.updateProfile(firstName, lastName, phone, email))
                    error = null
                    Toast.makeText(context, "Izmene sačuvane", Toast.LENGTH_LONG).show()
                    onSaved()
                } catch (e: ApiException) {
                    error = e.message
                }
            }
        }
    }
}

@Composable
private fun PasswordForm(onBack: () -> Unit) {
    var current by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Block(27, 148, 356, if (error != null) 495 else 421, C.White, 25)
    Back(52, 185, onBack)
    Txt("Promena lozinke", 83, 181, 24, C.Brown, FontWeight.Bold)

    Txt("Trenutna lozinka*", 48, 288, color = C.Brown, weight = FontWeight.SemiBold)
    InputField(current, { current = it; error = null }, "", 185, 284, 180, 30, password = true,
        textStart = 14, textSize = 14, background = C.White, borderColor = C.Button, radius = 5)
    Txt("Nova lozinka *", 48, 334, color = C.Brown, weight = FontWeight.SemiBold)
    InputField(new, { new = it; error = null }, "", 185, 330, 180, 30, password = true,
        textStart = 14, textSize = 14, background = C.White, borderColor = C.Button, radius = 5)
    Txt("Potvrda lozinke *", 48, 379, color = C.Brown, weight = FontWeight.SemiBold)
    InputField(confirm, { confirm = it; error = null }, "", 185, 375, 180, 30, password = true,
        textStart = 14, textSize = 14, background = C.White, borderColor = C.Button, radius = 5)

    error?.let { CenterTxt(it, 428, 14, Color(0xFFF76161), FontWeight.Medium, x = 30, width = 350) }

    PillButton("Potvrdi izmene", 69, if (error != null) 514 else 474, 250, 40, textSize = 20) {
        if (current.isBlank() || new.isBlank() || confirm.isBlank()) {
            error = "Morate uneti obavezna polja."
        } else {
            scope.launch {
                try {
                    Api.changePassword(current, new, confirm)
                    Toast.makeText(context, "Lozinka promenjena", Toast.LENGTH_LONG).show()
                    onBack()
                } catch (e: ApiException) {
                    error = e.message
                }
            }
        }
    }
}