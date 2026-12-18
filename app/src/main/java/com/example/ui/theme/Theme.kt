package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val GrandLineDarkColorScheme = darkColorScheme(
    primary = BrightGold,
    onPrimary = DeepNavy,
    primaryContainer = OceanBlue,
    onPrimaryContainer = ParchmentCream,
    secondary = SeafoamTeal,
    onSecondary = DeepNavy,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkOnSurface,
    tertiary = WarmAmber,
    onTertiary = DeepNavy,
    background = DeepNavy,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = SoftCrimson,
    onError = DeepNavy
)

private val GrandLineLightColorScheme = lightColorScheme(
    primary = OceanBlue,
    onPrimary = Color.White,
    primaryContainer = AgedParchment,
    onPrimaryContainer = DarkBrown,
    secondary = WarmAmber,
    onSecondary = DarkBrown,
    secondaryContainer = Color(0xFFF0DFBF),
    onSecondaryContainer = DarkBrown,
    tertiary = CrimsonPirate,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = CrimsonPirate,
    onError = Color.White
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun OnePieceJourneyTheme(
    darkModePreference: Int = 0, // 0 = system, 1 = dark navy, 2 = light parchment
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (darkModePreference) {
        1 -> true
        2 -> false
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDarkTheme) GrandLineDarkColorScheme else GrandLineLightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
