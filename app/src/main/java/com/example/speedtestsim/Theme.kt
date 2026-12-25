package com.example.speedtestsim

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val BgColor = Color(0xFF0E111D)
val CardColor = Color(0xFF1C1E33)
val CardDark = Color(0xFF151A2A)
val LineColor = Color(0xFF2B2E4A)
val GreenAccent = Color(0xFF00E5A0)
val TealAccent = Color(0xFF2EE6C8)
val CyanAccent = Color(0xFF00E5FF)
val AmberAccent = Color(0xFFFFB834)
val PurpleAccent = Color(0xFFA86BFF)
val BlueAccent = Color(0xFF00B4FF)
val TextPrimary = Color(0xFFFFFFFF)
val TextMuted = Color(0xFF8A92A6)
val TextDim = Color(0xFF5A6472)
val QoeColor = Color(0xFF7C859E)

val Montserrat = FontFamily(
    Font(R.font.montserrat_regular, FontWeight.Normal),
    Font(R.font.montserrat_medium, FontWeight.Medium),
    Font(R.font.montserrat_semibold, FontWeight.SemiBold),
    Font(R.font.montserrat_bold, FontWeight.Bold),
)
val GaugeMono = FontFamily(
    Font(R.font.gauge_mono, FontWeight.Normal),
    Font(R.font.gauge_mono_bold, FontWeight.Bold),
)

val ValueStyle = TextStyle(
    fontFamily = GaugeMono,
    fontWeight = FontWeight.Normal,
    fontFeatureSettings = "tnum",
)

@Composable
fun SpeedtestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = BgColor,
            surface = CardColor,
            onBackground = TextPrimary,
            onSurface = TextPrimary,
            primary = TealAccent
        ),
        content = content
    )
}
