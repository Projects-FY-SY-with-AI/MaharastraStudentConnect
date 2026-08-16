package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class AppDimensions(
    val minTouchTarget: Dp = 48.dp,
    val iconXs: Dp = 14.dp,
    val iconSmall: Dp = 18.dp,
    val iconMedium: Dp = 24.dp,
    val iconLarge: Dp = 32.dp,
    val iconXl: Dp = 40.dp,
    val avatarSmall: Dp = 36.dp,
    val avatarMedium: Dp = 48.dp,
    val avatarLarge: Dp = 64.dp,
    val avatarXl: Dp = 80.dp,
    val buttonHeightSmall: Dp = 36.dp,
    val buttonHeightMedium: Dp = 48.dp,
    val buttonHeightLarge: Dp = 56.dp,
    val cardElevationLow: Dp = 2.dp,
    val cardElevationMedium: Dp = 4.dp,
    val cardElevationHigh: Dp = 8.dp,
    val bottomNavHeight: Dp = 80.dp,
    val topBarHeight: Dp = 64.dp,
    val drawerWidth: Dp = 320.dp,
    val maxContentWidth: Dp = 600.dp,
    val strokeThin: Dp = 1.dp,
    val strokeMedium: Dp = 1.5.dp,
    val strokeThick: Dp = 2.dp
)

val LocalAppDimensions = androidx.compose.runtime.staticCompositionLocalOf { AppDimensions() }
