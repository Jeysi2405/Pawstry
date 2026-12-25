package com.jeysi.pawstry.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object CozyColors {
    val ParchmentBg = Color(0xFFFAF2E3)
    val CreamCard = Color(0xFFFFF9EF)
    val WarmSand = Color(0xFFF1E2C9)
    val CardBorder = Color(0xFFDDC3A1)
    val EspressoInk = Color(0xFF3E2416)
    val CocoaMuted = Color(0xFF7B5B46)
    val Terracotta = Color(0xFFC96840)
    val HoneyAmber = Color(0xFFE5A235)
    val SageGreen = Color(0xFF5F8B58)
    val BerryBlush = Color(0xFFC85B52)
    val StarPlum = Color(0xFF75558C)
}

private val CozyLightColorScheme = lightColorScheme(
    primary = CozyColors.Terracotta,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF7DEC8),
    onPrimaryContainer = CozyColors.EspressoInk,
    secondary = CozyColors.SageGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDEBD8),
    onSecondaryContainer = CozyColors.EspressoInk,
    tertiary = CozyColors.HoneyAmber,
    onTertiary = CozyColors.EspressoInk,
    background = CozyColors.ParchmentBg,
    onBackground = CozyColors.EspressoInk,
    surface = CozyColors.CreamCard,
    onSurface = CozyColors.EspressoInk,
    surfaceVariant = CozyColors.WarmSand,
    onSurfaceVariant = CozyColors.CocoaMuted,
    outline = CozyColors.CardBorder
)

private val CozyTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 26.sp,
        color = CozyColors.EspressoInk
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 21.sp,
        color = CozyColors.EspressoInk
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        color = CozyColors.EspressoInk
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = CozyColors.CocoaMuted
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 15.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun PawstryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CozyLightColorScheme,
        typography = CozyTypography,
        content = content
    )
}
