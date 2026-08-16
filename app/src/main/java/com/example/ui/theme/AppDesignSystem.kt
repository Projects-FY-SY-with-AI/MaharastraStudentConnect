package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

object AppDesignSystem {
    val spacing: AppSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalAppSpacing.current

    val dimensions: AppDimensions
        @Composable
        @ReadOnlyComposable
        get() = LocalAppDimensions.current

    val shapes: AppShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalAppShapes.current

    val motion: AppMotion
        @Composable
        @ReadOnlyComposable
        get() = LocalAppMotion.current
}

@Composable
fun AppDesignSystemProvider(
    spacing: AppSpacing = AppSpacing(),
    dimensions: AppDimensions = AppDimensions(),
    shapes: AppShapes = AppShapes(),
    motion: AppMotion = AppMotion(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalAppSpacing provides spacing,
        LocalAppDimensions provides dimensions,
        LocalAppShapes provides shapes,
        LocalAppMotion provides motion,
        content = content
    )
}
