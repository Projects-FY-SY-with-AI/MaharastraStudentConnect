package com.example.services.auth

import com.example.data.models.AuthState
import com.example.data.models.AuthUser
import com.example.data.models.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface AuthService {
    val authState: StateFlow<AuthState>
    suspend fun signInAsGuest(): AuthUser
    suspend fun signInWithEmail(email: String, pass: String): AuthUser
    suspend fun signInWithGoogle(idToken: String): AuthUser
    suspend fun signOut()
}

class DefaultAuthService : AuthService {
    private val _authState = MutableStateFlow<AuthState>(
        AuthState.Authenticated(
            AuthUser(
                id = "guest_rohan_001",
                email = "rohan.patil@msc.student.in",
                fullName = "Rohan Patil",
                role = UserRole.STUDENT,
                isGuest = true
            )
        )
    )
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    override suspend fun signInAsGuest(): AuthUser {
        val user = AuthUser(
            id = "guest_" + System.currentTimeMillis(),
            email = "demo.student@msc.student.in",
            fullName = "Rohan Patil (Demo Student)",
            role = UserRole.STUDENT,
            isGuest = true
        )
        _authState.value = AuthState.Authenticated(user)
        return user
    }

    override suspend fun signInWithEmail(email: String, pass: String): AuthUser {
        val user = AuthUser(
            id = "usr_" + email.hashCode(),
            email = email,
            fullName = email.substringBefore("@").replace(".", " ").capitalize(),
            role = UserRole.STUDENT,
            isGuest = false
        )
        _authState.value = AuthState.Authenticated(user)
        return user
    }

    override suspend fun signInWithGoogle(idToken: String): AuthUser {
        val user = AuthUser(
            id = "google_" + System.currentTimeMillis(),
            email = "student.google@gmail.com",
            fullName = "Verified Google Student",
            role = UserRole.STUDENT,
            isGuest = false
        )
        _authState.value = AuthState.Authenticated(user)
        return user
    }

    override suspend fun signOut() {
        _authState.value = AuthState.Idle
    }
}
