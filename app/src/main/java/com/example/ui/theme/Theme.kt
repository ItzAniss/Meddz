package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldGreenPrimaryDark,
    onPrimary = EmeraldOnPrimaryDark,
    primaryContainer = Color(0xFF034A2F),
    onPrimaryContainer = Color(0xFFAEFCCD),
    secondary = EmeraldSecondaryDark,
    onSecondary = Color(0xFF042114),
    tertiary = EmeraldTertiaryDark,
    background = ClinicalDarkBg,
    onBackground = ClinicalDarkTextPrimary,
    surface = ClinicalDarkSurface,
    onSurface = ClinicalDarkTextPrimary,
    surfaceVariant = Color(0xFF1F2D26),
    onSurfaceVariant = ClinicalDarkTextSecondary,
    outline = Color(0xFF4B5E55)
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldGreenPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = Color(0xFFDCFFE9),
    onPrimaryContainer = Color(0xFF00371E),
    secondary = EmeraldSecondary,
    onSecondary = EmeraldOnPrimary,
    tertiary = EmeraldTertiary,
    background = ClinicalLightBg,
    onBackground = ClinicalLightTextPrimary,
    surface = ClinicalLightSurface,
    onSurface = ClinicalLightTextPrimary,
    surfaceVariant = Color(0xFFE2EDE7),
    onSurfaceVariant = ClinicalLightTextSecondary,
    outline = Color(0xFF7A8E84)
)

@Composable
fun MyApplicationTheme(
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
