package com.floraflow.app.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val BotanicalColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = BackgroundDark,
    primaryContainer = ForestGreen,
    onPrimaryContainer = EmeraldLight,
    secondary = SageSecondary,
    onSecondary = BackgroundDark,
    tertiary = CyanAccent,
    background = BackgroundDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = CoralDanger,
    onError = TextPrimary
)

@Composable
fun FloraFlowTheme(
    darkTheme: Boolean = true, // Default to stunning Botanical Dark Mode
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BotanicalColorScheme,
        typography = Typography,
        content = content
    )
}
