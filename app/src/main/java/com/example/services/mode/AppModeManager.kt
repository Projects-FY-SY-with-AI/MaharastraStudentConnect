package com.example.services.mode

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class AppMode(val displayTitle: String, val isDemo: Boolean) {
    DEMO_MODE("Demo Experience Mode", isDemo = true),
    REAL_USER_MODE("Real Student Platform", isDemo = false),
    DEVELOPMENT_MODE("Dev & Debug Mode", isDemo = true)
}

object AppModeManager {

    var currentMode by mutableStateOf(AppMode.DEMO_MODE)
        private set

    fun setMode(mode: AppMode) {
        currentMode = mode
    }

    fun isDemoActive(): Boolean = currentMode.isDemo

    fun toggleDemoRealMode(): AppMode {
        val newMode = if (currentMode == AppMode.DEMO_MODE) AppMode.REAL_USER_MODE else AppMode.DEMO_MODE
        currentMode = newMode
        return newMode
    }
}
