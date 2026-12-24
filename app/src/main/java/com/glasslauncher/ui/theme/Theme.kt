package com.glasslauncher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object GlassPalette {
    val LightInk = Color(0xFFF6F8FC)
    val LightInkMuted = Color(0xCCDCE3EE)
    val DarkInk = Color(0xFF101620)
    val DarkInkMuted = Color(0xBB1E2A3A)
    val AccentDefault = Color(0xFF8EC5FF)
    val HighlightTop = Color(0x66FFFFFF)
    val HighlightBottom = Color(0x18FFFFFF)
}

private val LauncherColorScheme = darkColorScheme(
    primary = GlassPalette.AccentDefault,
    onPrimary = Color(0xFF0A1929),
    surface = Color(0x33141B26),
    onSurface = GlassPalette.LightInk,
    background = Color.Transparent,
    onBackground = GlassPalette.LightInk
)

private val LauncherTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 64.sp,
        lineHeight = 68.sp,
        letterSpacing = (-2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun GlassLauncherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LauncherColorScheme,
        typography = LauncherTypography,
        content = content
    )
}
