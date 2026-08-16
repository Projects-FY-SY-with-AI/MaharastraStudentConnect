package com.example.services.security

import com.example.data.models.ConsentCategory
import com.example.data.models.ConsentState
import com.example.data.models.UserConsentRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Phase 14 Consent Management Engine
 * Governs explicit, scoped, revocable student data consents.
 */
class ConsentManagementEngine {

    private val _userConsents = MutableStateFlow<List<UserConsentRecord>>(emptyList())
    val userConsents: StateFlow<List<UserConsentRecord>> = _userConsents.asStateFlow()

    fun clearUserData() {
        _userConsents.value = emptyList()
    }

    fun grantConsent(
        userId: String,
        category: ConsentCategory,
        recipientOrgId: String,
        recipientOrgName: String,
        purpose: String,
        scopeDescription: String,
        opportunityId: String? = null,
        durationDays: Int = 60
    ): UserConsentRecord {
        val newConsent = UserConsentRecord(
            consentId = "cst_" + UUID.randomUUID().toString().take(8),
            userId = userId,
            category = category,
            recipientOrgId = recipientOrgId,
            recipientOrgName = recipientOrgName,
            purpose = purpose,
            state = ConsentState.ACTIVE,
            scopeDescription = scopeDescription,
            grantedAt = System.currentTimeMillis(),
            expiresAt = System.currentTimeMillis() + (durationDays.toLong() * 24 * 60 * 60 * 1000L),
            associatedOpportunityId = opportunityId
        )

        _userConsents.value = listOf(newConsent) + _userConsents.value
        return newConsent
    }

    fun revokeConsent(consentId: String): Boolean {
        val list = _userConsents.value.toMutableList()
        val index = list.indexOfFirst { it.consentId == consentId }
        if (index >= 0) {
            val old = list[index]
            list[index] = old.copy(
                state = ConsentState.REVOKED,
                revokedAt = System.currentTimeMillis()
            )
            _userConsents.value = list
            return true
        }
        return false
    }

    fun isConsentActive(userId: String, recipientOrgId: String, category: ConsentCategory): Boolean {
        val now = System.currentTimeMillis()
        return _userConsents.value.any {
            it.userId == userId &&
            it.recipientOrgId == recipientOrgId &&
            it.category == category &&
            it.state == ConsentState.ACTIVE &&
            it.expiresAt > now
        }
    }

    fun getActiveConsentsForUser(userId: String): List<UserConsentRecord> {
        val now = System.currentTimeMillis()
        return _userConsents.value.filter { it.userId == userId && it.state == ConsentState.ACTIVE && it.expiresAt > now }
    }
}
