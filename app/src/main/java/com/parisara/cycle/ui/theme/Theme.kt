package com.parisara.cycle.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = GreenOnPrimary,
    primaryContainer = GreenTertiary,
    onPrimaryContainer = TextPrimary,
    secondary = GreenSecondary,
    onSecondary = GreenOnPrimary,
    secondaryContainer = GreenTertiary,
    onSecondaryContainer = TextPrimary,
    tertiary = GreenTertiary,
    onTertiary = TextPrimary,
    background = GreenBackground,
    onBackground = TextPrimary,
    surface = GreenSurface,
    onSurface = TextPrimary,
    surfaceVariant = GreenBackground,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
    onError = GreenOnPrimary
)

@Composable
fun ParisaraCycleTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = GreenPrimary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}