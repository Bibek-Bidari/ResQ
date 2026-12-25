package com.example.resq.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = ResqNavyLight,
    onPrimary = Color.White,
    secondary = ResqRed,
    onSecondary = Color.White,
    background = Color(0xFF0B1528),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF13223D),
    onSurface = Color(0xFFF8FAFC)
)

private val LightColorScheme = lightColorScheme(
    primary = ResqNavy,
    onPrimary = Color.White,
    secondary = ResqRed,
    onSecondary = Color.White,
    tertiary = ResqNavyLight,
    background = ResqBackground,
    onBackground = ResqTextPrimary,
    surface = ResqSurface,
    onSurface = ResqTextPrimary,
    surfaceVariant = Color(0xFFEFF4FA),
    onSurfaceVariant = ResqTextMuted,
    outline = ResqBorder
)

@Composable
fun ResQTheme(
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
