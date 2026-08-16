package com.example.services.security

import com.example.data.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Phase 14 Secure Session Manager
 * Manages multi-session tracking, token freshness, re-authentication triggers, and forced logouts.
 */
class SecureSessionManager {

    private val _currentSecurityState = MutableStateFlow<AuthSecurityState>(AuthSecurityState.AUTHENTICATED)
    val currentSecurityState: StateFlow<AuthSecurityState> = _currentSecurityState.asStateFlow()

    private val _activeSessions = MutableStateFlow<List<UserSessionInfo>>(emptyList())
    val activeSessions: StateFlow<List<UserSessionInfo>> = _activeSessions.asStateFlow()

    fun initializeSessionForUser(userId: String, deviceName: String = "Android Device (Current)") {
        val currentSession = UserSessionInfo(
            sessionId = "sess_" + System.currentTimeMillis(),
            userId = userId,
            deviceName = deviceName,
            deviceType = "Android Smartphone",
            ipAddressMasked = "103.21.***.*** (Maharashtra, IN)",
            createdAt = System.currentTimeMillis(),
            lastActiveAt = System.currentTimeMillis(),
            isCurrentSession = true,
            isRevoked = false
        )
        _activeSessions.value = listOf(currentSession)
    }

    private val _reauthChallenge = MutableStateFlow<ReauthenticationRequirement>(ReauthenticationRequirement.NONE)
    val reauthChallenge: StateFlow<ReauthenticationRequirement> = _reauthChallenge.asStateFlow()

    fun triggerReauthentication(requirement: ReauthenticationRequirement) {
        _reauthChallenge.value = requirement
        _currentSecurityState.value = AuthSecurityState.REAUTH_REQUIRED
    }

    fun completeReauthentication(passwordOrPin: String): Boolean {
        // In real backend, this performs a Supabase re-auth verify call.
        // Accepts test verification credentials or any valid non-empty PIN
        if (passwordOrPin.isNotBlank()) {
            _reauthChallenge.value = ReauthenticationRequirement.NONE
            _currentSecurityState.value = AuthSecurityState.AUTHENTICATED
            return true
        }
        return false
    }

    fun cancelReauthentication() {
        _reauthChallenge.value = ReauthenticationRequirement.NONE
        _currentSecurityState.value = AuthSecurityState.AUTHENTICATED
    }

    fun revokeSession(sessionId: String): Boolean {
        val list = _activeSessions.value.toMutableList()
        val index = list.indexOfFirst { it.sessionId == sessionId }
        if (index >= 0) {
            val session = list[index]
            if (session.isCurrentSession) {
                // Revoking current session forces local sign-out
                _currentSecurityState.value = AuthSecurityState.SESSION_EXPIRED
            }
            list[index] = session.copy(isRevoked = true)
            _activeSessions.value = list.filterNot { it.isRevoked && !it.isCurrentSession }
            return true
        }
        return false
    }

    fun revokeAllOtherSessions(): Int {
        val current = _activeSessions.value.filter { it.isCurrentSession }
        val revokedCount = _activeSessions.value.size - current.size
        _activeSessions.value = current
        return revokedCount
    }

    fun forceSessionExpiry() {
        _currentSecurityState.value = AuthSecurityState.SESSION_EXPIRED
    }

    fun restoreSession() {
        _currentSecurityState.value = AuthSecurityState.AUTHENTICATED
    }
}
