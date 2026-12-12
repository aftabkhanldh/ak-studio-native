package com.aftab.studio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object StudioColors {
    val CosmicObsidian = Color(0xFF0B0806)
    val DeepPanel = Color(0xFF16100C)
    val ElevatedPanel = Color(0xFF201711)
    val GlassSurface = Color(0xFF1A130E)
    val WarmInk = Color(0xFFF1E9DC)
    val MutedInk = Color(0xFFB5A38C)
    val SubtleInk = Color(0xFF7D6D5B)
    val BurnishedGold = Color(0xFFE3AC72)
    val Copper = Color(0xFFC8743A)
    val GoldHairline = Color(0x44E3AC72)
    val CardBorder = Color(0xFF332419)
    val UnreadAccent = Color(0xFFE06458)
    val SuccessEmerald = Color(0xFF4CAF81)

    // Ancient Parchment Book Preview palette
    val ParchmentBg = Color(0xFFF3E7CE)
    val ParchmentEdge = Color(0xFFE2CCA4)
    val ParchmentInk = Color(0xFF281B10)
    val ParchmentMuted = Color(0xFF6B4F35)
    val ParchmentGold = Color(0xFF9B6328)
}

private val StudioDarkColorScheme = darkColorScheme(
    primary = StudioColors.BurnishedGold,
    onPrimary = StudioColors.CosmicObsidian,
    primaryContainer = StudioColors.Copper,
    onPrimaryContainer = StudioColors.WarmInk,
    secondary = StudioColors.Copper,
    onSecondary = StudioColors.CosmicObsidian,
    secondaryContainer = StudioColors.ElevatedPanel,
    onSecondaryContainer = StudioColors.WarmInk,
    tertiary = StudioColors.SuccessEmerald,
    background = StudioColors.CosmicObsidian,
    onBackground = StudioColors.WarmInk,
    surface = StudioColors.DeepPanel,
    onSurface = StudioColors.WarmInk,
    surfaceVariant = StudioColors.ElevatedPanel,
    onSurfaceVariant = StudioColors.MutedInk,
    outline = StudioColors.CardBorder,
    outlineVariant = StudioColors.GoldHairline,
    error = StudioColors.UnreadAccent,
    onError = StudioColors.WarmInk
)

private val StudioTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = 1.5.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.5.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.5.sp,
        letterSpacing = 0.8.sp
    )
)

@Composable
fun AKStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudioDarkColorScheme,
        typography = StudioTypography,
        content = content
    )
}
