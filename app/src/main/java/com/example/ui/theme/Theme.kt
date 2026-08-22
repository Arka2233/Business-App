package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val IndustrialDarkColorScheme = darkColorScheme(
    primary = FlameOrange,
    onPrimary = Color.White,
    primaryContainer = FlameOrangeDark,
    onPrimaryContainer = FlameOrangeLight,
    secondary = PrecisionCyan,
    onSecondary = Color.Black,
    secondaryContainer = PrecisionCyanDark,
    onSecondaryContainer = PrecisionCyanLight,
    tertiary = FactoryEmerald,
    onTertiary = Color.White,
    background = Slate950,
    onBackground = Slate50,
    surface = Slate900,
    onSurface = Slate50,
    surfaceVariant = Slate800,
    onSurfaceVariant = Slate200,
    outline = Slate700,
    outlineVariant = Slate800,
    error = DangerCrimson,
    onError = Color.White
)

private val IndustrialLightColorScheme = lightColorScheme(
    primary = FlameOrange,
    onPrimary = Color.White,
    primaryContainer = FlameOrangeLight,
    onPrimaryContainer = FlameOrangeDark,
    secondary = PrecisionCyanDark,
    onSecondary = Color.White,
    secondaryContainer = PrecisionCyanLight,
    onSecondaryContainer = PrecisionCyanDark,
    tertiary = FactoryEmerald,
    onTertiary = Color.White,
    background = Slate950, // User specifically asked for Dark Mode dashboard
    onBackground = Slate50,
    surface = Slate900,
    onSurface = Slate50,
    surfaceVariant = Slate800,
    onSurfaceVariant = Slate200,
    outline = Slate700,
    outlineVariant = Slate800,
    error = DangerCrimson,
    onError = Color.White
)

@Composable
fun KarmakarTheme(
    darkTheme: Boolean = true, // Dark mode default as requested
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) IndustrialDarkColorScheme else IndustrialLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    KarmakarTheme(darkTheme = true, content = content)
}

