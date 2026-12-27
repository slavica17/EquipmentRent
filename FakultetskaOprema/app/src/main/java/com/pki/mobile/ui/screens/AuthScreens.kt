package com.pki.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.pki.mobile.R
import com.pki.mobile.data.Api
import com.pki.mobile.data.ApiException
import com.pki.mobile.ui.components.*
import com.pki.mobile.ui.theme.C
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun LoginScreen(onLoggedIn: () -> Unit, onRegister: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize().background(C.Bg)) {
        Block(156, 144, 100, 100, C.Circle, 50)
        Icon(R.drawable.ic_logo, 182, 169, 48)
        CenterTxt("Fakultetska oprema", 258, 24, C.Brown, FontWeight.Bold)
        CenterTxt("Rezerviši ili iznajmi opremu", 297)

        Block(27, 380, 356, 351, C.White, 25)
        CenterTxt("Prijava", 398, 24, C.Dark, FontWeight.SemiBold)
        Txt("Korisničko ime", 56, 436, color = C.Brown, weight = FontWeight.SemiBold)
        InputField(username, { username = it; message = null }, "Unesite korisničko ime", 56, 464, 295,
            error = message != null, icon = R.drawable.ic_user, textStart = 44)
        Txt("Lozinka", 56, 519, color = C.Brown, weight = FontWeight.SemiBold)
        InputField(password, { password = it; message = null }, "Unesite lozinku", 61, 546, 295,
            error = message != null, password = true, icon = R.drawable.ic_lock, textStart = 44)

        PillButton("Prijavi se", 61, 607, 295, 45, textSize = 20) {
            scope.launch {
                try {
                    Api.login(username.trim(), password)
                    onLoggedIn()
                } catch (e: ApiException) {
                    message = e.message
                }
            }
        }
        message?.let { CenterTxt(it, 660, 14, C.Red) }

        BasicText(
            text = buildAnnotatedString {
                append("Nemaš nalog? ")
                withStyle(SpanStyle(color = C.Brown, fontWeight = FontWeight.Bold)) {
                    append("Registruj se")
                }
            },
            modifier = Modifier.at(40, if (message != null) 688 else 672).width(332.dp)
                .clickable(onClick = onRegister),
            style = textStyle(16, FontWeight.Normal, C.Muted).copy(textAlign = TextAlign.Center),
        )
    }
}

@Composable
fun RegisterScreen(onBack: () -> Unit) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var done by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val bad = error != null

    // skrol da tastatura ne sakrije donja polja
    Box(Modifier.fillMaxSize().background(C.Bg).imePadding().verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(835.dp)) {
            Block(27, 116, 356, 703, C.White, 25)
            Back(50, 154, onBack)
            Txt("Registracija", 79, 149, 24, C.Brown, FontWeight.Bold)

            Txt("Ime *", 56, 216, color = C.Brown, weight = FontWeight.SemiBold)
            InputField(firstName, { firstName = it; error = null }, "Unesite ime", 56, 244, 295, error = bad)
            Txt("Prezime *", 59, 292, color = C.Brown, weight = FontWeight.SemiBold)
            InputField(lastName, { lastName = it; error = null }, "Unesite prezime", 59, 318, 295, error = bad)
            Txt("Email *", 59, 363, color = C.Brown, weight = FontWeight.SemiBold)
            InputField(email, { email = it; error = null }, "Unesite email", 59, 391, 295,
                error = bad, keyboard = KeyboardType.Email)
            Txt("Telefon *", 59, 437, color = C.Brown, weight = FontWeight.SemiBold)
            InputField(phone, { phone = it; error = null }, "Unesite telefon", 56, 464, 295,
                error = bad, keyboard = KeyboardType.Phone)
            Txt("Korisničko ime *", 56, 513, color = C.Brown, weight = FontWeight.SemiBold)
            InputField(username, { username = it; error = null }, "Unesite korisničko ime", 56, 543, 295, error = bad)
            Txt("Lozinka *", 56, 592, color = C.Brown, weight = FontWeight.SemiBold)
            InputField(password, { password = it; error = null }, "Unesite lozinku", 56, 622, 295,
                error = bad, password = true)

            error?.let { CenterTxt(it, 669, 14, C.Red) }
            if (done) CenterTxt("Nalog je kreiran.", 669, 15, C.Green)

            PillButton(if (done) "Na prijavu" else "Registruj se", 61, 698, 295, 35, textSize = 20) {
                if (done) {
                    onBack()
                } else if (listOf(firstName, lastName, email, phone, username, password).any { it.isBlank() }) {
                    error = "Morate uneti obavezna polja."
                } else {
                    scope.launch {
                        try {
                            Api.register(firstName, lastName, email, phone, username, password)
                            done = true
                        } catch (e: ApiException) {
                            error = e.message
                        }
                    }
                }
            }
        }
    }
}