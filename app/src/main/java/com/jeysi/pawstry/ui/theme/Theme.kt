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
    val ParchmentBg = Color(0xFFF6EFE4)
    val CreamCard = Color(0xFFFFFCF7)
    val WarmSand = Color(0xFFEDE2D0)
    val CardBorder = Color(0xFFE0D1BC)
    val Hairline = Color(0xFFECE0CE)
    val EspressoInk = Color(0xFF2F1D13)
    val CocoaMuted = Color(0xFF785E4D)
    val Terracotta = Color(0xFFC85D37)
    val TerracottaSoft = Color(0xFFF8E4DA)
    val HoneyAmber = Color(0xFFDF9B2D)
    val HoneySoft = Color(0xFFFCF0D2)
    val SageGreen = Color(0xFF4F7E4D)
    val SageSoft = Color(0xFFE1EEE0)
    val BerryBlush = Color(0xFFC24D47)
    val BerrySoft = Color(0xFFF8E1DF)
    val StarPlum = Color(0xFF6B4C86)
    val StarSoft = Color(0xFFEDE4F4)
}

private val PawstryLightColorScheme = lightColorScheme(
    primary = CozyColors.Terracotta,
    onPrimary = Color.White,
    primaryContainer = CozyColors.TerracottaSoft,
    onPrimaryContainer = CozyColors.EspressoInk,
    secondary = CozyColors.SageGreen,
    onSecondary = Color.White,
    secondaryContainer = CozyColors.SageSoft,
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

private val PawstryTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.3).sp,
        color = CozyColors.EspressoInk
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.2).sp,
        color = CozyColors.EspressoInk
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.1).sp,
        color = CozyColors.EspressoInk
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 17.sp,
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
        fontSize = 10.5.sp,
        lineHeight = 13.sp
    )
)

@Composable
fun PawstryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PawstryLightColorScheme,
        typography = PawstryTypography,
        content = content
    )
}
