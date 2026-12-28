package com.machm.cctv

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ==== Calm Kit palette ====
val Sage = Color(0xFF6B7F6E)
val Moss = Color(0xFFA7B8A7)
val Mist = Color(0xFFD9E1D9)
val Ivory = Color(0xFFF4F2EE)
val Sand = Color(0xFFC9BDAF)
val CalmInk = Color(0xFF2F3330)

private val CalmLightColors = lightColorScheme(
    primary = Sage,
    onPrimary = Color.White,
    primaryContainer = Mist,
    onPrimaryContainer = CalmInk,
    secondary = Moss,
    onSecondary = Color.White,
    secondaryContainer = Mist,
    onSecondaryContainer = CalmInk,
    background = Ivory,
    onBackground = CalmInk,
    surface = Ivory,
    onSurface = CalmInk,
    surfaceVariant = Mist,
    onSurfaceVariant = Color(0xFF6E756F),
    outline = Sand,
    error = Color(0xFFB06A5A),
    onError = Color.White
)

private val CalmTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 34.sp,
        letterSpacing = 4.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 12.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 1.sp
    )
)

@Composable
fun CctvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CalmLightColors,
        typography = CalmTypography,
        content = content
    )
}