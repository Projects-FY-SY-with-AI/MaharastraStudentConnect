package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_consent_records")
data class CachedConsentEntity(
    @PrimaryKey val consentId: String,
    val userId: String,
    val category: String,
    val recipientOrgId: String,
    val recipientOrgName: String,
    val purpose: String,
    val state: String,
    val scopeDescription: String,
    val grantedAt: Long,
    val expiresAt: Long,
    val revokedAt: Long?,
    val associatedOpportunityId: String?
)

@Entity(tableName = "user_device_sessions")
data class UserSessionEntity(
    @PrimaryKey val sessionId: String,
    val userId: String,
    val deviceName: String,
    val deviceType: String,
    val ipAddressMasked: String,
    val createdAt: Long,
    val lastActiveAt: Long,
    val isCurrentSession: Boolean,
    val isRevoked: Boolean
)

@Entity(tableName = "platform_security_audit_logs")
data class SecurityAuditLogEntity(
    @PrimaryKey val auditId: String,
    val category: String,
    val severity: String,
    val actorUserId: String,
    val actorRole: String,
    val targetResource: String,
    val action: String,
    val outcome: String,
    val ipAddressMasked: String,
    val timestamp: Long
)

@Entity(tableName = "security_incident_records")
data class SecurityIncidentEntity(
    @PrimaryKey val incidentId: String,
    val title: String,
    val severity: String,
    val status: String,
    val affectedResourceType: String,
    val affectedResourceId: String,
    val summary: String,
    val detectedAt: Long,
    val resolvedAt: Long?,
    val mitigationNotes: String
)

@Entity(tableName = "account_deletion_requests")
data class AccountDeletionRequestEntity(
    @PrimaryKey val requestId: String,
    val userId: String,
    val reason: String,
    val requestedAt: Long,
    val gracePeriodExpiryAt: Long,
    val status: String
)

@Entity(tableName = "user_data_export_requests")
data class DataExportRequestEntity(
    @PrimaryKey val exportId: String,
    val userId: String,
    val requestedAt: Long,
    val completedAt: Long?,
    val downloadUrl: String?,
    val status: String
)
