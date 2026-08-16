package com.example.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.runtime.Immutable

@Immutable
data class AppMotion(
    val fastDuration: Int = 150,
    val defaultDuration: Int = 300,
    val emphasizedDuration: Int = 500,
    val fastAnimation: AnimationSpec<Float> = tween(durationMillis = 150, easing = FastOutSlowInEasing),
    val standardAnimation: AnimationSpec<Float> = tween(durationMillis = 300, easing = FastOutSlowInEasing),
    val emphasizedAnimation: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )
)

val LocalAppMotion = androidx.compose.runtime.staticCompositionLocalOf { AppMotion() }
