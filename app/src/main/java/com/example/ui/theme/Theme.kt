package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RiderDarkColorScheme = darkColorScheme(
    primary = RiderSkyBlue,
    onPrimary = Color.Black,
    primaryContainer = RiderSkyContainer,
    onPrimaryContainer = RiderTextPrimary,
    secondary = RiderSkyBlueDark,
    onSecondary = Color.White,
    background = RiderBlack,
    onBackground = RiderTextPrimary,
    surface = RiderCardBg,
    onSurface = RiderTextPrimary,
    surfaceVariant = RiderSurfaceVariant,
    onSurfaceVariant = RiderTextSecondary,
    error = RiderError,
    onError = Color.White,
    outline = RiderBorderColor
)

@Composable
fun RiderWebCraftTheme(
    darkTheme: Boolean = true, // RIDER WebCraft is primarily a dark-themed professional studio
    content: @Composable () -> Unit
) {
    updateRiderDarkPalette(darkTheme)
    val scheme = if (darkTheme) RiderDarkColorScheme else lightColorScheme(
        primary = RiderSkyBlueDark, onPrimary = Color.White,
        primaryContainer = RiderSkyContainer, onPrimaryContainer = RiderTextPrimary,
        secondary = RiderSkyBlueDark, onSecondary = Color.White,
        background = RiderBlack, onBackground = RiderTextPrimary,
        surface = RiderCardBg, onSurface = RiderTextPrimary,
        surfaceVariant = RiderSurfaceVariant, onSurfaceVariant = RiderTextSecondary,
        error = RiderError, onError = Color.White, outline = RiderBorderColor
    )
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography,
        content = content
    )
}

// Alias for compatibility with template MainActivity
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    RiderWebCraftTheme(darkTheme = darkTheme, content = content)
}
