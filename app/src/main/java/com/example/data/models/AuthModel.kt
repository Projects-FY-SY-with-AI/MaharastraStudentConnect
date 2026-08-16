package com.example.data.models

enum class UserRole {
    STUDENT,
    COLLEGE_REP,
    EMPLOYER,
    MODERATOR,
    ADMIN
}

enum class UserAccountState {
    AUTHENTICATED_EXISTING_USER,
    AUTHENTICATED_NEW_USER,
    ONBOARDING_INCOMPLETE,
    ONBOARDING_COMPLETE,
    DEMO_PREVIEW_ONLY
}

data class AuthUser(
    val id: String,
    val email: String,
    val fullName: String,
    val role: UserRole = UserRole.STUDENT,
    val isGuest: Boolean = false,
    val photoUrl: String? = null,
    val accountState: UserAccountState = UserAccountState.ONBOARDING_COMPLETE
)

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Authenticated(
        val user: AuthUser,
        val accountState: UserAccountState = UserAccountState.ONBOARDING_COMPLETE
    ) : AuthState()
    data class Error(val message: String) : AuthState()
}
