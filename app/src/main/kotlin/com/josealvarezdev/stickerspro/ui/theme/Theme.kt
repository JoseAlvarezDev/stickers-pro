package com.josealvarezdev.stickerspro.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Premium Color Palette - Vibrant & Modern
val PurplePrimary = Color(0xFF7C3AED)      // Deep Purple
val CyanPrimary = Color(0xFF06B6D4)        // Cyan
val PinkAccent = Color(0xFFEC4899)         // Hot Pink
val OrangeAccent = Color(0xFFF59E0B)       // Amber Orange
val IndigoDark = Color(0xFF4F46E5)         // Indigo
val TealLight = Color(0xFF14B8A6)          // Teal

// Backgrounds
val BgLight = Color(0xFFFAFAFC)            // Ultra Light Gray
val BgDark = Color(0xFF0A0A0F)             // Deep Dark Blue-Black
val CardLight = Color(0xFFFFFFFF)          // Pure White
val CardDark = Color(0xFF1A1A24)           // Dark Blue-Gray

// Surface variations
val SurfaceLight = Color(0xFFF5F5F7)       // Light Gray
val SurfaceDark = Color(0xFF151520)        // Dark Surface

// Text colors
val TextPrimary = Color(0xFF1A1A1A)        // Almost Black
val TextSecondary = Color(0xFF6B7280)      // Medium Gray
val TextDark = Color(0xFFE5E7EB)           // Light Gray for dark mode

// Gradient Brushes
val PurpleCyanGradient = Brush.horizontalGradient(
    colors = listOf(PurplePrimary, CyanPrimary)
)

val PinkOrangeGradient = Brush.horizontalGradient(
    colors = listOf(PinkAccent, OrangeAccent)
)

val MultiColorGradient = Brush.linearGradient(
    colors = listOf(PurplePrimary, PinkAccent, OrangeAccent, CyanPrimary)
)

val DarkGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF1A1A2E), Color(0xFF0A0A0F))
)

private val DarkColorScheme = darkColorScheme(
    primary = PurplePrimary,
    secondary = CyanPrimary,
    tertiary = PinkAccent,
    background = BgDark,
    surface = CardDark,
    surfaceVariant = SurfaceDark,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextDark,
    onSurface = TextDark,
    onSurfaceVariant = Color(0xFFB0B0B8)
)

private val LightColorScheme = lightColorScheme(
    primary = PurplePrimary,
    secondary = CyanPrimary,
    tertiary = PinkAccent,
    background = BgLight,
    surface = CardLight,
    surfaceVariant = SurfaceLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

@Composable
fun StickersPROTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
