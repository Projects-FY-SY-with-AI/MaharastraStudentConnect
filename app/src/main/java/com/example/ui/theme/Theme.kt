package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = SophisticatedBlueAccent,
    onPrimary = TextPrimaryDark,
    primaryContainer = Color(0xFF1E293B),
    onPrimaryContainer = TextPrimaryDark,
    secondary = AccentSaffron,
    onSecondary = TextPrimaryDark,
    tertiary = AccentGreen,
    background = SophisticatedDarkBg,
    onBackground = TextPrimaryDark,
    surface = SophisticatedDarkCard,
    onSurface = TextPrimaryDark,
    surfaceVariant = SophisticatedDarkCardHeader,
    onSurfaceVariant = TextSecondaryDark,
    outline = BorderDark
)

private val LightColorScheme = DarkColorScheme // Enforce Sophisticated Dark theme globally as requested


@Composable
fun StudentConnectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
