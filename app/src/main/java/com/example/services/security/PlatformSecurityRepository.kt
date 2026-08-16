package com.example.services.security

import com.example.data.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Phase 14 Platform Security Repository
 * Unified reactive facade orchestrating sessions, consents, RBAC authorization, security audits, and incidents.
 */
class PlatformSecurityRepository(
    val sessionManager: SecureSessionManager = SecureSessionManager(),
    val authPolicyEngine: AuthorizationPolicyEngine = AuthorizationPolicyEngine(),
    val consentEngine: ConsentManagementEngine = ConsentManagementEngine(),
    val documentSecurityEngine: DocumentSecurityEngine = DocumentSecurityEngine(),
    val rateLimiter: RateLimiterEngine = RateLimiterEngine(),
    val abuseDetector: AbuseDetectionEngine = AbuseDetectionEngine(),
    val dataRetentionEngine: DataRetentionPolicyEngine = DataRetentionPolicyEngine()
) {

    private val _securityAuditLogs = MutableStateFlow<List<PlatformSecurityAuditLog>>(
        listOf(
            PlatformSecurityAuditLog(
                auditId = "aud_sys_01",
                category = SecurityAuditCategory.AUTHENTICATION,
                severity = AuditSeverityLevel.INFO,
                actorUserId = "system_sec_gateway",
                actorRole = "SYSTEM",
                targetResource = "AUTH_GATEWAY",
                action = "SECURITY_SUBSYSTEM_INIT",
                outcome = "SUCCESS",
                ipAddressMasked = "127.0.0.1 (Localhost)",
                contextMetadata = mapOf("authEngine" to "OIDC_ACTIVE", "client" to "Android 14")
            ),
            PlatformSecurityAuditLog(
                auditId = "aud_sys_02",
                category = SecurityAuditCategory.DATA_ACCESS,
                severity = AuditSeverityLevel.INFO,
                actorUserId = "system_integrity",
                actorRole = "SYSTEM",
                targetResource = "ENCRYPTED_VAULT",
                action = "INTEGRITY_SCAN",
                outcome = "SUCCESS",
                ipAddressMasked = "127.0.0.1 (Localhost)",
                contextMetadata = mapOf("vaultState" to "SECURE", "activeCert" to "VERIFIED")
            )
        )
    )
    val securityAuditLogs: StateFlow<List<PlatformSecurityAuditLog>> = _securityAuditLogs.asStateFlow()

    private val _securityIncidents = MutableStateFlow<List<SecurityIncidentRecord>>(
        listOf(
            SecurityIncidentRecord(
                incidentId = "inc_01_phishing_flag",
                title = "Suspicious Fee Demand Flagged on Unverified Job Listing",
                severity = IncidentSeverity.HIGH,
                status = IncidentStatus.CONTAINED,
                affectedResourceType = "OPPORTUNITY",
                affectedResourceId = "opp_scam_test_01",
                summary = "Listing requested Rs. 500 registration deposit via private Telegram group. Listing quarantined and recruiter blocked.",
                detectedAt = System.currentTimeMillis() - 86400000L * 2,
                resolvedAt = System.currentTimeMillis() - 86400000L * 1,
                mitigationNotes = "Listing permanently purged from search index. Org domain added to blacklisted fraud monitor."
            ),
            SecurityIncidentRecord(
                incidentId = "inc_02_rate_burst",
                title = "Abnormal Connector Sync Latency on External Circulars",
                severity = IncidentSeverity.LOW,
                status = IncidentStatus.RESOLVED,
                affectedResourceType = "DATA_CONNECTOR",
                affectedResourceId = "conn_sppu_notices",
                summary = "Temporary timeout during scheduled examination notice scrape. Automated exponential backoff executed successfully.",
                detectedAt = System.currentTimeMillis() - 86400000L * 5,
                resolvedAt = System.currentTimeMillis() - 86400000L * 5 + 3600000L,
                mitigationNotes = "Ingestion pipeline returned to Healthy state with 98% yield."
            )
        )
    )
    val securityIncidents: StateFlow<List<SecurityIncidentRecord>> = _securityIncidents.asStateFlow()

    fun recordAuditLog(
        category: SecurityAuditCategory,
        severity: AuditSeverityLevel,
        actorUserId: String,
        actorRole: String,
        targetResource: String,
        action: String,
        outcome: String,
        metadata: Map<String, String> = emptyMap()
    ) {
        val newLog = PlatformSecurityAuditLog(
            category = category,
            severity = severity,
            actorUserId = actorUserId,
            actorRole = actorRole,
            targetResource = targetResource,
            action = action,
            outcome = outcome,
            contextMetadata = metadata
        )
        _securityAuditLogs.value = listOf(newLog) + _securityAuditLogs.value
    }

    fun recordSecurityIncident(
        title: String,
        severity: IncidentSeverity,
        resourceType: String,
        resourceId: String,
        summary: String
    ): SecurityIncidentRecord {
        val newIncident = SecurityIncidentRecord(
            title = title,
            severity = severity,
            status = IncidentStatus.DETECTED,
            affectedResourceType = resourceType,
            affectedResourceId = resourceId,
            summary = summary
        )
        _securityIncidents.value = listOf(newIncident) + _securityIncidents.value
        return newIncident
    }

    fun updateIncidentStatus(incidentId: String, newStatus: IncidentStatus, notes: String) {
        val list = _securityIncidents.value.toMutableList()
        val index = list.indexOfFirst { it.incidentId == incidentId }
        if (index >= 0) {
            val old = list[index]
            list[index] = old.copy(
                status = newStatus,
                mitigationNotes = if (notes.isNotBlank()) notes else old.mitigationNotes,
                resolvedAt = if (newStatus == IncidentStatus.RESOLVED) System.currentTimeMillis() else old.resolvedAt
            )
            _securityIncidents.value = list
        }
    }
}
