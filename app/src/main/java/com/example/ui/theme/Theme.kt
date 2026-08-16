package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.models.ColorThemePreset
import com.example.data.models.ThemeMode

@Composable
fun StudentConnectTheme(
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    ThemeManager.initialize(context)
    val preferences by ThemeManager.preferences.collectAsState()

    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (preferences.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.FOLLOW_SYSTEM -> isSystemDark
    }

    val colorScheme: ColorScheme = if (preferences.useDynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        ThemePresets.getColorScheme(preferences.selectedColorTheme, isDark)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
        }
    }

    val appSpacing = if (preferences.compactMode) {
        AppSpacing(
            none = 0.dp,
            xxs = 1.dp,
            xs = 2.dp,
            s = 6.dp,
            sm = 8.dp,
            m = 12.dp,
            l = 16.dp,
            xl = 20.dp,
            xxl = 24.dp,
            xxxl = 32.dp,
            section = 36.dp,
            screen = 48.dp
        )
    } else {
        AppSpacing()
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypographyTokens
    ) {
        AppDesignSystemProvider(
            spacing = appSpacing,
            content = content
        )
    }
}

