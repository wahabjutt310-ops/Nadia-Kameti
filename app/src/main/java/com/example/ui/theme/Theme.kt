package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PurplePrimary,
    onPrimary = Color.White,
    primaryContainer = PurpleContainer,
    onPrimaryContainer = PurpleOnContainer,
    secondary = PurpleAccent,
    onSecondary = Color.White,
    secondaryContainer = PurpleLight,
    onSecondaryContainer = PurpleDark,
    background = SurfaceLight,
    onBackground = TextPrimary,
    surface = CardBackground,
    onSurface = TextPrimary,
    surfaceVariant = PurpleContainer,
    onSurfaceVariant = TextSecondary,
    error = UnpaidRed,
    errorContainer = UnpaidRedContainer,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = PurpleLight,
    onPrimary = PurpleDark,
    primaryContainer = PurpleVariant,
    onPrimaryContainer = Color.White,
    secondary = PurpleAccent,
    onSecondary = Color.Black,
    background = Color(0xFF120024),
    onBackground = Color.White,
    surface = Color(0xFF1D0C30),
    onSurface = Color.White
)

@Composable
fun NadiaKametiTheme(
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
