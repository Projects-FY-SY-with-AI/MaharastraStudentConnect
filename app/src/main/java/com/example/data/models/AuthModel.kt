package com.example.data.models

enum class UserRole {
    STUDENT,
    COLLEGE_REP,
    EMPLOYER,
    MODERATOR,
    ADMIN
}

data class AuthUser(
    val id: String,
    val email: String,
    val fullName: String,
    val role: UserRole = UserRole.STUDENT,
    val isGuest: Boolean = false,
    val photoUrl: String? = null
)

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Authenticated(val user: AuthUser) : AuthState()
    data class Error(val message: String) : AuthState()
}
