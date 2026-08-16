package com.example.services.mode

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class AppMode(val displayTitle: String, val badgeText: String, val isDemo: Boolean) {
    DEMO_MODE("Showcase Demo Mode", "DEMO PREVIEW", isDemo = true),
    REAL_USER_MODE("Real Student Platform", "VERIFIED LIVE", isDemo = false),
    DEVELOPMENT_MODE("Dev & Debug Mode", "DEV ACTIVE", isDemo = true)
}

enum class AccountRoleMode(val title: String, val subtitle: String) {
    STUDENT("Student Mode", "Access personalized feed, scholarships, jobs, colleges & application journey"),
    ORGANIZATION("Organization & Publisher Mode", "Manage verified institution profile, publish opportunities & review applications"),
    DEMO("Demo Simulation Mode", "Explore platform capabilities with simulated university & enterprise data")
}

object AppModeManager {

    var currentMode by mutableStateOf(AppMode.REAL_USER_MODE)
        private set

    var activeAccountMode by mutableStateOf(AccountRoleMode.STUDENT)
        private set

    var activeOrganizationId by mutableStateOf("org_fergusson")
        private set

    var isShowcaseBannerDismissed by mutableStateOf(false)

    fun setMode(mode: AppMode) {
        currentMode = mode
    }

    fun setAccountMode(mode: AccountRoleMode, orgId: String = "org_fergusson") {
        activeAccountMode = mode
        activeOrganizationId = orgId
    }

    fun switchAccountRole(mode: AccountRoleMode, orgId: String? = null) {
        activeAccountMode = mode
        if (orgId != null) {
            activeOrganizationId = orgId
        }
    }

    fun isDemoActive(): Boolean = currentMode.isDemo

    fun toggleDemoRealMode(): AppMode {
        val newMode = if (currentMode == AppMode.DEMO_MODE) AppMode.REAL_USER_MODE else AppMode.DEMO_MODE
        currentMode = newMode
        isShowcaseBannerDismissed = false
        return newMode
    }

    fun resetDemoEnvironment() {
        currentMode = AppMode.REAL_USER_MODE
        activeAccountMode = AccountRoleMode.STUDENT
        isShowcaseBannerDismissed = false
    }
}
