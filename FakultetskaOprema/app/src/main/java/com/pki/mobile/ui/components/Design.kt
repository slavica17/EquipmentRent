package com.pki.mobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pki.mobile.ui.theme.C
import com.pki.mobile.ui.theme.Inter
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.pki.mobile.R
import androidx.compose.ui.window.Dialog

const val DESIGN_WIDTH = 412f

// Ekran je uvek širok 412 "dp", kao u Figmi
@Composable
fun DesignScale(content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = constraints.maxWidth / DESIGN_WIDTH
        CompositionLocalProvider(LocalDensity provides Density(density, 1f), content = content)
    }
}

// Postavlja element na X i Y iz Figme
fun Modifier.at(x: Int, y: Int) = offset(x.dp, y.dp)

fun textStyle(size: Int, weight: FontWeight, color: Color, family: FontFamily = Inter) = TextStyle(
    fontFamily = family,
    fontSize = size.sp,
    fontWeight = weight,
    color = color,
    lineHeight = (size * 1.21f).sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
)

@Composable
fun Txt(
    text: String,
    x: Int,
    y: Int,
    size: Int = 15,
    color: Color = C.Muted,
    weight: FontWeight = FontWeight.Normal,
    width: Int? = null,
    align: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE,
    family: FontFamily = Inter,
    onClick: (() -> Unit)? = null,
) {
    var modifier = Modifier.at(x, y)
    if (width != null) modifier = modifier.width(width.dp)
    if (onClick != null) modifier = modifier.clickable(onClick = onClick)
    BasicText(
        text = text,
        modifier = modifier,
        style = textStyle(size, weight, color, family).copy(textAlign = align),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

// Centriran tekst
@Composable
fun CenterTxt(
    text: String,
    y: Int,
    size: Int = 15,
    color: Color = C.Muted,
    weight: FontWeight = FontWeight.Normal,
    x: Int = 40,
    width: Int = 332,
) = Txt(text, x, y, size, color, weight, width, TextAlign.Center)

// Pravougaonik: kartica, polje, krug...
@Composable
fun Block(
    x: Int, y: Int, w: Int, h: Int,
    color: Color = C.White,
    radius: Int = 10,
    border: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val shape = RoundedCornerShape(radius.dp)
    var modifier = Modifier.at(x, y).size(w.dp, h.dp).clip(shape).background(color)
    if (border != null) modifier = modifier.border(1.dp, border, shape)
    if (onClick != null) modifier = modifier.clickable(onClick = onClick)
    Box(modifier, content = content)
}

@Composable
fun PillButton(
    text: String,
    x: Int, y: Int, w: Int, h: Int,
    textSize: Int = 15,
    primary: Boolean = true,
    radius: Int = 15,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Block(
        x, y, w, h,
        color = if (primary) C.Button else C.Field,
        radius = radius,
        border = if (primary) null else C.Border,
        onClick = if (enabled) onClick else null,
    ) {
        BasicText(
            text,
            Modifier.align(Alignment.Center),
            style = textStyle(textSize, FontWeight.Bold, if (primary) C.White else C.Brown),
            maxLines = 1,
        )
    }
}

@Composable
fun Icon(
    @DrawableRes res: Int,
    x: Int, y: Int, w: Int, h: Int = w,
    tint: Color? = null,
    onClick: (() -> Unit)? = null,
) {
    var modifier = Modifier.at(x, y).size(w.dp, h.dp)
    if (onClick != null) modifier = modifier.clickable(onClick = onClick)
    Image(painterResource(res), null, modifier, colorFilter = tint?.let { ColorFilter.tint(it) })
}
@Composable
fun InputField(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    x: Int, y: Int, w: Int, h: Int = 39,
    error: Boolean = false,
    password: Boolean = false,
    @DrawableRes icon: Int? = null,
    textStart: Int = 20,
    textSize: Int = 15,
    keyboard: KeyboardType = KeyboardType.Text,
    background: Color = C.Field,
    borderColor: Color = C.Border,
    radius: Int = 10,
    singleLine: Boolean = true,
) {
    val visible = remember { mutableStateOf(false) }
    Block(x, y, w, h, background, radius, if (error) C.RedBorder else borderColor) {
        if (icon != null) Icon(icon, 5, (h - 24) / 2, 24)
        val top = if (singleLine) ((h - textSize * 1.21f) / 2).toInt() else 11
        val textWidth = w - textStart - if (password) 40 else 10
        BasicTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.at(textStart, top).width(textWidth.dp)
                .then(if (singleLine) Modifier else Modifier.height((h - 16).dp)),
            textStyle = textStyle(textSize, FontWeight.Normal, C.Dark),
            singleLine = singleLine,
            cursorBrush = SolidColor(C.Brown),
            visualTransformation = if (password && !visible.value) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else keyboard),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) BasicText(placeholder, style = textStyle(textSize, FontWeight.Normal, C.Muted))
                    inner()
                }
            },
        )
        if (password) {
            Icon(
                R.drawable.ic_eye_off, w - 40, (h - 24) / 2, 24,
                tint = if (visible.value) C.Brown else null,
                onClick = { visible.value = !visible.value },
            )
        }
    }
}

// Strelica "nazad" sa većom površinom za klik
@Composable
fun Back(x: Int, y: Int, onClick: () -> Unit) {
    Box(Modifier.at(x - 12, y - 12).size(42.dp).clickable(onClick = onClick), Alignment.Center) {
        Image(painterResource(R.drawable.ic_back), "Nazad", Modifier.size(18.dp))
    }
}

@Composable
fun DesignDialog(onDismiss: () -> Unit, width: Int, height: Int, content: @Composable BoxScope.() -> Unit) {
    val density = LocalDensity.current
    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalDensity provides density) {
            Box(Modifier.size(width.dp, height.dp).clip(RoundedCornerShape(16.dp)).background(C.White), content = content)
        }
    }
}