package com.example.lost_and_found_perpustakaan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF69DBA2),
    onPrimary = Color(0xFF003820),
    primaryContainer = Color(0xFF005231),
    onPrimaryContainer = Color(0xFF86F8BC),
    secondary = Color(0xFFB5CCBC),
    onSecondary = Color(0xFF21352A),
    secondaryContainer = Color(0xFF374B3F),
    onSecondaryContainer = Color(0xFFD1E8D8),
    tertiary = Color(0xFFF6BF66),
    onTertiary = Color(0xFF472A00),
    background = Color(0xFF111512),
    onBackground = Color(0xFFE2E5E2),
    surface = Color(0xFF181D1A),
    onSurface = Color(0xFFE2E5E2),
    surfaceVariant = Color(0xFF252D28),
    onSurfaceVariant = Color(0xFFBDC7C0),
    outline = Color(0xFF404A43)
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = EmeraldOnPrimaryContainer,
    secondary = SlateSecondary,
    onSecondary = SlateOnSecondary,
    secondaryContainer = SlateSecondaryContainer,
    onSecondaryContainer = SlateOnSecondaryContainer,
    tertiary = GoldTertiary,
    onTertiary = GoldOnTertiary,
    tertiaryContainer = GoldTertiaryContainer,
    onTertiaryContainer = GoldOnTertiaryContainer,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = AppSurface,
    onSurface = TextPrimary,
    surfaceVariant = AppSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = AppOutline
)

@Composable
fun Lost_and_found_perpustakaanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
