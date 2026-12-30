package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PulseCyan,
    onPrimary = PulseNavyDeep,
    primaryContainer = PulseNavyCardElevated,
    onPrimaryContainer = PulseCyan,
    secondary = PulseTeal,
    onSecondary = PulseNavyDeep,
    secondaryContainer = PulseNavyCard,
    onSecondaryContainer = PulseTeal,
    tertiary = PulseElectricBlue,
    background = PulseNavyDeep,
    onBackground = TextPrimaryDark,
    surface = PulseNavyDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = PulseNavyCard,
    onSurfaceVariant = TextSecondaryDark,
    outline = PulseBorder
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0369A1),
    secondary = Color(0xFF059669),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF065F46),
    tertiary = Color(0xFF2563EB),
    background = PulseLightBg,
    onBackground = TextPrimaryLight,
    surface = PulseLightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = PulseLightCard,
    onSurfaceVariant = TextSecondaryLight,
    outline = PulseLightBorder
)

@Composable
fun PulseTickerTheme(
    darkTheme: Boolean = true, // Default to sleek financial dark mode
    dynamicColor: Boolean = false, // Keep branded financial styling consistent
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// Backward compatibility alias
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    PulseTickerTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}
