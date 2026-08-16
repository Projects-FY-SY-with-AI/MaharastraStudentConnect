package com.example.data.models

import java.util.UUID

enum class OpportunityRiskLevel(val label: String, val badgeColorHex: String, val allowsPublishing: Boolean) {
    SAFE("Verified Safe", "#2E7D32", true),
    LOW_RISK("Low Risk", "#0288D1", true),
    CAUTION("Caution / Unverified Signals", "#F57C00", true),
    HIGH_RISK("High Risk - Review Required", "#D32F2F", false),
    RESTRICTED("Restricted / Suspected Fraud", "#B71C1C", false)
}

enum class RiskSignalType(val displayName: String) {
    PAYMENT_DEMAND("Requests Application / Training Fee"),
    UNREALISTIC_SALARY("Unrealistic Compensation Claim"),
    DOMAIN_MISMATCH("Application Link Outside Official Domain"),
    SUSPICIOUS_EMAIL("Free Public Email Used for Enterprise Hiring"),
    MISLEADING_GUARANTEE("Unsubstantiated '100% Job Guarantee'"),
    DUPLICATE_SCAM_REPORT("Multiple Community Fraud Reports"),
    BROKEN_VERIFICATION("Unregistered Entity Identity"),
    RECENTLY_CHANGED_URL("Redirected Destination URL"),
    VAGUE_JOB_DESCRIPTION("Lacks Real Job Scope or Requirements")
}

data class RiskSignal(
    val id: String = UUID.randomUUID().toString(),
    val type: RiskSignalType,
    val description: String,
    val severity: Int, // 1 to 10
    val detectedAt: Long = System.currentTimeMillis()
)

data class OpportunityRiskAssessment(
    val opportunityId: String,
    val riskLevel: OpportunityRiskLevel = OpportunityRiskLevel.SAFE,
    val riskScore: Int = 5, // 0 (safest) to 100 (most risky)
    val signals: List<RiskSignal> = emptyList(),
    val scamConfidenceScore: Double = 0.05,
    val requiresHumanReview: Boolean = false,
    val explanation: String = "No known safety violations or payment demands detected."
)

enum class ContentModerationState(val label: String, val badgeColorHex: String) {
    DRAFT("Draft", "#757575"),
    PENDING_REVIEW("Pending Moderation", "#F57C00"),
    AUTO_APPROVED("Auto Approved (High Trust)", "#388E3C"),
    APPROVED("Approved by Moderator", "#2E7D32"),
    PUBLISHED("Live & Public", "#1B5E20"),
    FLAGGED("Flagged by Students", "#E65100"),
    RESTRICTED("Temporarily Restricted", "#D32F2F"),
    REMOVED("Removed for Violations", "#B71C1C"),
    REJECTED("Rejected", "#C62828"),
    APPEALED("Under Appeal", "#6A1B9A")
}

data class ContentModerationRecord(
    val id: String = UUID.randomUUID().toString(),
    val opportunityId: String,
    val state: ContentModerationState = ContentModerationState.PUBLISHED,
    val moderatorId: String = "system_guard",
    val reason: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

enum class VerificationEvidenceType(val label: String) {
    OFFICIAL_DOMAIN("Official Educational / Corporate Domain"),
    OFFICIAL_EMAIL("Verified Domain Email Address"),
    GOVERNMENT_REGISTRATION("State Govt / Central Govt Registration Certificate"),
    AISHE_CODE("All India Survey on Higher Education (AISHE) Code"),
    COLLEGE_AFFILIATION("Affiliation Letter from State Public University"),
    UNIVERSITY_RELATIONSHIP("Statutory University Faculty / Registrar Verification"),
    GST_REGISTRATION("GSTIN / Incorporation Certificate"),
    OFFICIAL_LETTERHEAD("Authorized Signatory Letterhead Declaration"),
    MANUAL_AUDIT("Physical or Video Verification by Platform Team")
}

data class OrganizationVerificationEvidence(
    val id: String = UUID.randomUUID().toString(),
    val type: VerificationEvidenceType,
    val referenceNumber: String,
    val documentUrl: String? = null,
    val verifiedAt: Long = System.currentTimeMillis(),
    val verifiedBy: String = "Maharashtra Education Directorate Integration",
    val isValid: Boolean = true
)

data class OrganizationVerificationRecord(
    val orgId: String,
    val verificationLevel: VerificationLevel = VerificationLevel.PLATFORM_VERIFIED,
    val evidences: List<OrganizationVerificationEvidence> = emptyList(),
    val verifiedAt: Long = System.currentTimeMillis() - 864000000L,
    val validUntil: Long = System.currentTimeMillis() + 31536000000L, // 1 year validity
    val requiresReverification: Boolean = false,
    val isExpired: Boolean = false
)

enum class MessageCategory(val label: String) {
    GENERAL("General Query"),
    INTERVIEW("Interview Information"),
    DOCUMENT_REQUEST("Document Request"),
    APPLICATION_UPDATE("Application Status Update"),
    SYSTEM("System Notification")
}

data class ApplicationConversation(
    val id: String = UUID.randomUUID().toString(),
    val applicationId: String,
    val opportunityId: String,
    val opportunityTitle: String,
    val organizationId: String,
    val organizationName: String,
    val studentId: String,
    val studentName: String,
    val lastMessage: String = "",
    val lastMessageAt: Long = System.currentTimeMillis(),
    val unreadStudentCount: Int = 0,
    val unreadOrgCount: Int = 0,
    val isBlocked: Boolean = false,
    val blockedBy: String? = null
)

data class ApplicationMessage(
    val id: String = UUID.randomUUID().toString(),
    val conversationId: String,
    val senderId: String,
    val senderRole: String, // "STUDENT", "ORGANIZATION", "SYSTEM"
    val senderName: String,
    val category: MessageCategory = MessageCategory.GENERAL,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = true
)

enum class InterviewMode(val label: String) {
    ONLINE("Video Call (Google Meet / Zoom)"),
    OFFLINE("In-Person Campus / Office Visit"),
    PHONE("Telephonic Discussion")
}

enum class InterviewStatus(val label: String, val badgeColorHex: String) {
    PROPOSED("Slot Proposed", "#0288D1"),
    ACCEPTED("Confirmed by Student", "#2E7D32"),
    DECLINED("Declined", "#D32F2F"),
    RESCHEDULE_REQUESTED("Reschedule Requested", "#F57C00"),
    COMPLETED("Interview Completed", "#388E3C"),
    CANCELLED("Cancelled", "#757575")
}

data class InterviewSchedule(
    val id: String = UUID.randomUUID().toString(),
    val applicationId: String,
    val studentId: String,
    val studentName: String,
    val organizationId: String,
    val organizationName: String,
    val opportunityTitle: String,
    val title: String = "Technical & Cultural Fit Discussion",
    val description: String = "Discussion regarding your application and relevant project experience.",
    val scheduledTime: Long = System.currentTimeMillis() + 172800000L, // +2 days
    val durationMinutes: Int = 30,
    val mode: InterviewMode = InterviewMode.ONLINE,
    val meetingLinkOrVenue: String = "https://meet.google.com/msc-interview-room",
    val instructions: String = "Please keep your resume and portfolio handy. Be ready 5 minutes before scheduled slot.",
    val status: InterviewStatus = InterviewStatus.PROPOSED
)

data class SharedApplicationDocument(
    val id: String = UUID.randomUUID().toString(),
    val applicationId: String,
    val studentId: String,
    val organizationId: String,
    val organizationName: String,
    val opportunityTitle: String,
    val documentId: String,
    val documentName: String,
    val documentType: String,
    val purpose: String,
    val sharedAt: Long = System.currentTimeMillis(),
    val isConsentGranted: Boolean = true,
    val revokedAt: Long? = null
)

data class BlockedEntity(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String,
    val blockedOrganizationId: String,
    val organizationName: String,
    val blockedAt: Long = System.currentTimeMillis(),
    val reason: String = "Unsolicited contact or misleading listing."
)

data class StudentSafetyReport(
    val id: String = UUID.randomUUID().toString(),
    val reporterStudentId: String,
    val targetType: String = "OPPORTUNITY",
    val targetId: String,
    val targetName: String,
    val reason: String,
    val details: String = "",
    val status: String = "PENDING_REVIEW",
    val createdAt: Long = System.currentTimeMillis()
)

enum class AppealType(val label: String) {
    CONTENT_REJECTION("Opportunity Rejection Appeal"),
    VERIFICATION_REJECTION("Verification Rejection Appeal"),
    ACCOUNT_RESTRICTION("Account Restriction Appeal"),
    OPPORTUNITY_RESTRICTION("Listing Restriction Appeal")
}

enum class AppealStatus(val label: String, val badgeColorHex: String) {
    SUBMITTED("Appeal Submitted", "#F57C00"),
    UNDER_REVIEW("Under Admin Review", "#0288D1"),
    MORE_INFORMATION_REQUIRED("More Info Requested", "#E65100"),
    APPROVED("Appeal Approved", "#2E7D32"),
    REJECTED("Appeal Rejected", "#C62828"),
    RESOLVED("Resolved", "#388E3C")
}

data class ContentAppeal(
    val id: String = UUID.randomUUID().toString(),
    val organizationId: String,
    val organizationName: String,
    val targetId: String,
    val appealType: AppealType = AppealType.CONTENT_REJECTION,
    val reason: String,
    val supportingEvidence: String,
    val status: AppealStatus = AppealStatus.SUBMITTED,
    val createdAt: Long = System.currentTimeMillis(),
    val reviewNotes: String? = null
)

enum class SecuritySeverity(val label: String, val colorHex: String) {
    INFO("Information", "#757575"),
    LOW("Low", "#0288D1"),
    MEDIUM("Medium", "#F57C00"),
    HIGH("High", "#D32F2F"),
    CRITICAL("Critical Security Alert", "#B71C1C")
}

data class SecurityEvent(
    val id: String = UUID.randomUUID().toString(),
    val eventType: String, // "LOGIN", "ROLE_SWITCH", "DOCUMENT_SHARE", "REVOCATION", "VERIFICATION_SUBMITTED", "RESTRICTION_ENFORCED"
    val actorUserId: String,
    val actorRole: String,
    val targetResource: String,
    val severity: SecuritySeverity = SecuritySeverity.INFO,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)
