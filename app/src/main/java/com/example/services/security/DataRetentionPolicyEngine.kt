package com.example.services.security

import com.example.data.models.AccountDeletionRequest
import com.example.data.models.DataRetentionClassification
import com.example.data.models.UserDataExportRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Phase 14 Data Retention, Account Deletion & User Data Export Engine
 */
class DataRetentionPolicyEngine {

    private val _deletionRequests = MutableStateFlow<List<AccountDeletionRequest>>(emptyList())
    val deletionRequests: StateFlow<List<AccountDeletionRequest>> = _deletionRequests.asStateFlow()

    private val _exportRequests = MutableStateFlow<List<UserDataExportRequest>>(emptyList())
    val exportRequests: StateFlow<List<UserDataExportRequest>> = _exportRequests.asStateFlow()

    fun getRetentionPolicies(): List<DataRetentionClassification> = DataRetentionClassification.values().toList()

    fun requestAccountDeletion(userId: String, reason: String): AccountDeletionRequest {
        val req = AccountDeletionRequest(
            requestId = "del_" + UUID.randomUUID().toString().take(8),
            userId = userId,
            reason = reason,
            requestedAt = System.currentTimeMillis(),
            gracePeriodExpiryAt = System.currentTimeMillis() + (7L * 24 * 60 * 60 * 1000L),
            status = "PENDING_GRACE_PERIOD"
        )
        _deletionRequests.value = listOf(req) + _deletionRequests.value
        return req
    }

    fun cancelAccountDeletion(requestId: String): Boolean {
        val list = _deletionRequests.value.toMutableList()
        val index = list.indexOfFirst { it.requestId == requestId }
        if (index >= 0) {
            list[index] = list[index].copy(status = "CANCELLED")
            _deletionRequests.value = list
            return true
        }
        return false
    }

    fun requestDataExport(userId: String): UserDataExportRequest {
        val export = UserDataExportRequest(
            exportId = "exp_" + UUID.randomUUID().toString().take(8),
            userId = userId,
            requestedAt = System.currentTimeMillis(),
            completedAt = System.currentTimeMillis() + 1500L,
            downloadUrl = "https://msc-export.edu.in/vault/exports/user_${userId}_archive.json",
            status = "READY"
        )
        _exportRequests.value = listOf(export) + _exportRequests.value
        return export
    }

    fun generateExportJsonPayload(
        userId: String,
        fullName: String,
        email: String,
        college: String,
        skills: List<String>,
        savedOppCount: Int
    ): String {
        val root = JSONObject()
        root.put("exportVersion", "1.0-phase14")
        root.put("exportedAt", System.currentTimeMillis())
        root.put("userId", userId)

        val profileObj = JSONObject()
        profileObj.put("fullName", fullName)
        profileObj.put("email", email)
        profileObj.put("college", college)
        root.put("profile", profileObj)

        val skillsArray = JSONArray()
        skills.forEach { skillsArray.put(it) }
        root.put("verifiedSkills", skillsArray)
        root.put("savedOpportunitiesCount", savedOppCount)

        return root.toString(2)
    }
}
