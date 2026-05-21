package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PubGlowAmber,
    secondary = PubSoftBronze,
    tertiary = PubSageTeal,
    background = PubCharcoal,
    surface = PubDarkWood,
    surfaceVariant = PubCardBackground,
    onPrimary = PubCharcoal,
    onSecondary = PubCharcoal,
    onTertiary = PubCharcoal,
    onBackground = PubTextLight,
    onSurface = PubTextLight,
    onSurfaceVariant = PubTextLight
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    // Beautiful warm light theme for a comforting virtual pub environment
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
