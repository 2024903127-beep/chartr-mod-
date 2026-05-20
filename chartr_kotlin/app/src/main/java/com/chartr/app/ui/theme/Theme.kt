package com.chartr.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Brand colors ─────────────────────────────────────────────────────────────
val Green       = Color(0xFF00C853)
val DarkGreen   = Color(0xFF009624)
val LightGreen  = Color(0xFFE8F5E9)

// ── Ticket backgrounds ────────────────────────────────────────────────────────
val OrangeNonAC = Color(0xFFFF6D00)
val BlueAC      = Color(0xFF1565C0)

// ── Pass backgrounds ──────────────────────────────────────────────────────────
val PassGreen   = Color(0xFF2E7D32)
val PassRed     = Color(0xFFC62828)

// ── Stamp ─────────────────────────────────────────────────────────────────────
val StampRed    = Color(0xFFB71C1C)

// ── UI ────────────────────────────────────────────────────────────────────────
val Background  = Color(0xFFF4F4F4)
val NavBg       = Color(0xFF1A1A2E)
val TextDark    = Color(0xFF1A1A1A)
val TextGrey    = Color(0xFF757575)
val Divider     = Color(0xFFE0E0E0)

val Orange40    = Color(0xFFE65100)
val Purple40    = Color(0xFF6A1B9A)
val Teal40      = Color(0xFF00796B)

private val ChartrColorScheme = lightColorScheme(
    primary         = Green,
    onPrimary       = Color.White,
    primaryContainer = LightGreen,
    background      = Background,
    surface         = Color.White,
    onBackground    = TextDark,
    onSurface       = TextDark
)

@Composable
fun ChartrTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ChartrColorScheme,
        typography  = Typography(),
        content     = content
    )
}
