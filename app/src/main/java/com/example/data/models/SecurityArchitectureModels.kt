package com.example.data.models

import java.util.UUID

/**
 * Phase 14: PRODUCTION SECURITY, IDENTITY, PRIVACY & PLATFORM HARDENING
 * Comprehensive Security & Privacy Architecture Models for Maharashtra Student Connect.
 */

// ==========================================
// 1. TRUST BOUNDARIES & THREAT MODEL
// ==========================================

enum class SecurityTrustBoundary(val title: String, val trustLevel: String, val description: String) {
    UNTRUSTED_ANDROID_CLIENT("Android Mobile Client", "UNTRUSTED", "Client OS, memory, and local code execution must be treated as untrusted. No critical business logic or authorization is solely delegated here."),
    AUTHENTICATION_BOUNDARY("Identity & Auth Gateway", "HIGH TRUST", "Supabase Auth / JWT verification layer enforcing session lifecycle and token validity."),
    API_EDGE_BOUNDARY("API & Edge Function Layer", "HIGH TRUST", "Encapsulates rate limiting, payload validation, and request authorization."),
    DATABASE_RLS_BOUNDARY("PostgreSQL Database (RLS)", "CRITICAL TRUST", "Row-Level Security policies strictly enforcing student and organization data isolation."),
    STORAGE_VAULT_BOUNDARY("Encrypted Document Vault", "CRITICAL TRUST", "Private Supabase Storage buckets with server-issued time-limited signed URLs."),
    AI_EXTERNAL_BOUNDARY("External AI Services Gateway", "RESTRICTED TRUST", "Gemini / Provider APIs receiving sanitized, PII-minimized context payloads only."),
    EXTERNAL_DATA_CONNECTOR("Real-World Ingestion Connectors", "ISOLATED TRUST", "Crawlers and API ingestors quarantined with strict schema parsing and spam filtering."),
    ADMIN_COMMAND_BOUNDARY("Platform Admin & SOC", "RESTRICTED HIGH TRUST", "Multi-factor authorized operations center for moderation and security incident response.")
}

data class ThreatModelEntry(
    val threatId: String,
    val threatCategory: String,
    val attackSurface: String,
    val impact: String,
    val existingMitigation: String,
    val phase14Mitigation: String,
    val residualRisk: String
)

// ==========================================
// 2. IDENTITY, AUTHENTICATION & SESSIONS
// ==========================================

enum class AuthSecurityState {
    AUTHENTICATED,
    UNAUTHENTICATED,
    SESSION_EXPIRED,
    ACCOUNT_DISABLED,
    UNDER_REVIEW,
    DELETION_PENDING,
    REAUTH_REQUIRED
}

enum class ReauthenticationRequirement(val reason: String) {
    NONE("No re-authentication required"),
    DELETE_ACCOUNT("Permanently deleting student account and records"),
    TRANSFER_ORG_OWNERSHIP("Transferring organization legal ownership"),
    EXPORT_SENSITIVE_DATA("Exporting student private identity and academic vault archive"),
    REVOKE_ALL_SESSIONS("Revoking all active device sessions across the network"),
    CHANGE_CRITICAL_IDENTITY("Modifying legal Aadhaar, Domicile, or Caste verification records")
}

data class UserSessionInfo(
    val sessionId: String = UUID.randomUUID().toString(),
    val userId: String,
    val deviceName: String,
    val deviceType: String, // "Android Phone", "Web Browser", "Tablet"
    val ipAddressMasked: String, // "103.21.***.*** (Mumbai, MH)"
    val createdAt: Long = System.currentTimeMillis(),
    val lastActiveAt: Long = System.currentTimeMillis(),
    val isCurrentSession: Boolean = false,
    val isRevoked: Boolean = false
)

// ==========================================
// 3. ROLE-BASED ACCESS CONTROL (RBAC)
// ==========================================

enum class PlatformRole(val displayName: String, val level: Int) {
    STUDENT("Verified Student", 1),
    VIEWER("Organization Viewer", 2),
    EDITOR("Organization Editor", 3),
    RECRUITER("Recruiter & Reviewer", 4),
    CAMPUS_ADMIN("College Campus Admin", 5),
    ORGANIZATION_ADMIN("Organization Administrator", 6),
    ORGANIZATION_OWNER("Organization Legal Owner", 7),
    PLATFORM_MODERATOR("State Platform Moderator", 8),
    PLATFORM_ADMIN("Platform Root Administrator", 9)
}

enum class ResourceAction {
    READ,
    CREATE,
    UPDATE,
    DELETE,
    PUBLISH,
    MODERATE,
    EXPORT,
    AUDIT,
    REVOKE_CONSENT,
    ASSIGN_ROLE
}

data class AuthorizationDecision(
    val isAllowed: Boolean,
    val reason: String,
    val requiredPermission: String? = null,
    val auditRequired: Boolean = true
)

// ==========================================
// 4. CONSENT & PRIVACY CONTROL
// ==========================================

enum class ConsentCategory(val displayName: String, val description: String) {
    PROFILE("Basic Identity Profile", "Name, District, College Name, Current Course"),
    ACADEMIC_INFORMATION("Academic Performance Records", "Marksheets, CGPA, 10th/12th/Degree percentages"),
    CONTACT_INFORMATION("Personal Contact Data", "Verified mobile number, direct email address"),
    RESUME("Generated Resume & Experience", "Projects, career summary, technical skills"),
    DOCUMENT("Official State Verification Documents", "Domicile, Income certificate, Caste certificate"),
    SKILL_PROFILE("Verified Skill Matrix", "Assessment badges, technical competencies"),
    PORTFOLIO("Project & Work Portfolio", "GitHub repositories, sample design files")
}

enum class ConsentState {
    ACTIVE,
    EXPIRED,
    REVOKED,
    REPLACED
}

data class UserConsentRecord(
    val consentId: String = UUID.randomUUID().toString(),
    val userId: String,
    val category: ConsentCategory,
    val recipientOrgId: String,
    val recipientOrgName: String,
    val purpose: String,
    val state: ConsentState = ConsentState.ACTIVE,
    val scopeDescription: String,
    val grantedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + (90L * 24 * 60 * 60 * 1000L), // 90 days
    val revokedAt: Long? = null,
    val associatedApplicationId: String? = null,
    val associatedOpportunityId: String? = null
)

// ==========================================
// 5. DOCUMENT VAULT ACCESS CONTROL
// ==========================================

enum class DocumentSecurityStatus {
    SECURE_ENCRYPTED,
    QUARANTINED,
    SCANNING,
    REJECTED_MALWARE,
    ACCESS_REVOKED,
    EXPIRED
}

data class DocumentAccessGrant(
    val grantId: String = UUID.randomUUID().toString(),
    val documentId: String,
    val documentName: String,
    val studentId: String,
    val recipientOrgId: String,
    val recipientOrgName: String,
    val purpose: String,
    val grantedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000L), // 30 days
    val isRevoked: Boolean = false,
    val signedUrlExpirySeconds: Int = 300 // 5-minute strict temporary signed URLs
)

// ==========================================
// 6. INPUT VALIDATION & SANITIZATION
// ==========================================

enum class InputValidationField {
    TEXT_GENERAL,
    URL_EXTERNAL,
    EMAIL,
    PHONE_MAHARASHTRA,
    ORGANIZATION_NAME,
    OPPORTUNITY_DESCRIPTION,
    SEARCH_QUERY,
    FILENAME,
    DOCUMENT_ID,
    NUMERIC_RANGE
}

data class InputValidationResult(
    val isValid: Boolean,
    val sanitizedValue: String,
    val validationErrors: List<String> = emptyList(),
    val securityWarning: String? = null
)

// ==========================================
// 7. RATE LIMITING & ABUSE DETECTION
// ==========================================

enum class RateLimitAction(val maxRequestsPerMinute: Int, val cooldownSeconds: Int) {
    AUTH_LOGIN(5, 300),
    AUTH_PASSWORD_RESET(3, 600),
    ORGANIZATION_REGISTER(3, 300),
    OPPORTUNITY_PUBLISH(10, 60),
    APPLICATION_SUBMIT(15, 60),
    MESSAGING_SEND(30, 60),
    REPORT_SUBMIT(5, 180),
    UNIFIED_SEARCH(60, 60),
    CONNECTOR_SYNC(10, 120),
    AI_GATEWAY_QUERY(20, 60)
}

enum class RateLimitStatus {
    ALLOWED,
    THROTTLED,
    TEMPORARILY_BLOCKED,
    REQUIRES_COOLDOWN
}

data class RateLimitState(
    val action: RateLimitAction,
    val status: RateLimitStatus = RateLimitStatus.ALLOWED,
    val remainingRequests: Int,
    val resetInSeconds: Long = 0L,
    val message: String = "Normal request traffic."
)

enum class AbuseSignalSeverity(val score: Int) {
    LOW(10),
    ELEVATED(25),
    HIGH(50),
    CRITICAL(80)
}

data class AbuseEvaluation(
    val targetId: String,
    val targetType: String, // "USER", "ORGANIZATION", "OPPORTUNITY"
    val riskScore: Int, // 0 to 100
    val riskLevel: OpportunityRiskLevel,
    val flaggedPatterns: List<String>,
    val requiresModeratorIntervention: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

// ==========================================
// 8. SECURITY AUDIT & INCIDENT RESPONSE
// ==========================================

enum class SecurityAuditCategory {
    AUTHENTICATION,
    AUTHORIZATION,
    DATA_ACCESS,
    DOCUMENT_SHARING,
    CONSENT_CHANGE,
    ROLE_ELEVATION,
    ORGANIZATION_VERIFICATION,
    DATA_DELETION,
    RATE_LIMIT_EXCEEDED,
    ABUSE_DETECTED,
    ADMIN_OVERRIDE,
    AI_SAFETY_BLOCK
}

enum class AuditSeverityLevel {
    INFO,
    NOTICE,
    WARNING,
    HIGH_ALERT,
    CRITICAL_SECURITY
}

data class PlatformSecurityAuditLog(
    val auditId: String = UUID.randomUUID().toString(),
    val category: SecurityAuditCategory,
    val severity: AuditSeverityLevel,
    val actorUserId: String,
    val actorRole: String,
    val targetResource: String,
    val action: String,
    val outcome: String, // "SUCCESS", "DENIED", "FLAGGED"
    val ipAddressMasked: String = "103.***.***.1",
    val contextMetadata: Map<String, String> = emptyMap(),
    val timestamp: Long = System.currentTimeMillis()
)

enum class IncidentSeverity {
    INFO,
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

enum class IncidentStatus {
    DETECTED,
    TRIAGED,
    CONTAINED,
    INVESTIGATING,
    RESOLVED,
    DISMISSED
}

data class SecurityIncidentRecord(
    val incidentId: String = UUID.randomUUID().toString(),
    val title: String,
    val severity: IncidentSeverity,
    val status: IncidentStatus = IncidentStatus.DETECTED,
    val affectedResourceType: String,
    val affectedResourceId: String,
    val summary: String,
    val detectedAt: Long = System.currentTimeMillis(),
    val resolvedAt: Long? = null,
    val assignedInvestigator: String = "SOC Security Bot",
    val mitigationNotes: String = ""
)

// ==========================================
// 9. DATA RETENTION, EXPORT & DELETION
// ==========================================

enum class DataRetentionClassification(val ttlDays: Int, val description: String) {
    TEMPORARY_CACHE(7, "Search tokens, cached previews, and temporary filters"),
    SESSION_METADATA(30, "Active and historical device session tokens"),
    USER_CONSENT_HISTORY(365 * 3, "Legally required records of student consent grants and revocations"),
    SECURITY_AUDIT_LOG(365 * 2, "Append-only security verification and moderation logs"),
    STUDENT_VAULT_DOCUMENTS(365 * 5, "Active student certificates until user-initiated deletion"),
    ORGANIZATION_PUBLISHING(365 * 3, "Historical opportunity verification and application trails")
}

data class AccountDeletionRequest(
    val requestId: String = UUID.randomUUID().toString(),
    val userId: String,
    val reason: String,
    val requestedAt: Long = System.currentTimeMillis(),
    val gracePeriodExpiryAt: Long = System.currentTimeMillis() + (7L * 24 * 60 * 60 * 1000L), // 7-day grace window
    val status: String = "PENDING_GRACE_PERIOD", // "PENDING_GRACE_PERIOD", "EXECUTED", "CANCELLED"
    val retentionSummary: String = "Profile, documents, and private data will be permanently purged. Anonymized application counters retained for state statutory audit."
)

data class UserDataExportRequest(
    val exportId: String = UUID.randomUUID().toString(),
    val userId: String,
    val requestedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val downloadUrl: String? = null,
    val expiryTime: Long = System.currentTimeMillis() + (24L * 60 * 60 * 1000L),
    val status: String = "READY", // "PROCESSING", "READY", "EXPIRED"
    val dataCategoriesIncluded: List<String> = listOf("Profile", "Academic History", "Skills", "Consents", "Saved Opportunities")
)
