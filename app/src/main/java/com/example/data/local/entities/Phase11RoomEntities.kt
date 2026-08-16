package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "opportunity_provenances")
data class OpportunityProvenanceEntity(
    @PrimaryKey val sourceId: String,
    val opportunityId: String,
    val sourceName: String,
    val sourceType: String,
    val sourceUrl: String,
    val originalUrl: String,
    val organizationId: String?,
    val organizationName: String,
    val discoveredAt: Long,
    val publishedAt: Long,
    val lastVerifiedAt: Long,
    val lastUpdatedAt: Long,
    val freshnessStatus: String,
    val freshnessExplanation: String,
    val trustLevel: String,
    val sourceConfidence: Int,
    val applicationDestination: String,
    val applicationDestinationType: String,
    val verificationExplanation: String
)

@Entity(tableName = "opportunity_versions")
data class OpportunityVersionEntity(
    @PrimaryKey val id: String,
    val opportunityId: String,
    val changedField: String,
    val oldValue: String,
    val newValue: String,
    val source: String,
    val timestamp: Long,
    val impactLevel: String,
    val impactSummary: String
)

@Entity(tableName = "opportunity_risk_assessments")
data class OpportunityRiskEntity(
    @PrimaryKey val opportunityId: String,
    val riskLevel: String,
    val riskScore: Int,
    val scamConfidenceScore: Double,
    val requiresHumanReview: Boolean,
    val explanation: String,
    val rawSignalsJson: String
)

@Entity(tableName = "application_conversations")
data class ApplicationConversationEntity(
    @PrimaryKey val id: String,
    val applicationId: String,
    val opportunityId: String,
    val opportunityTitle: String,
    val organizationId: String,
    val organizationName: String,
    val studentId: String,
    val studentName: String,
    val lastMessage: String,
    val lastMessageAt: Long,
    val unreadStudentCount: Int,
    val unreadOrgCount: Int,
    val isBlocked: Boolean,
    val blockedBy: String?
)

@Entity(tableName = "application_messages")
data class ApplicationMessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val senderId: String,
    val senderRole: String,
    val senderName: String,
    val category: String,
    val content: String,
    val timestamp: Long,
    val isRead: Boolean
)

@Entity(tableName = "interview_schedules")
data class InterviewScheduleEntity(
    @PrimaryKey val id: String,
    val applicationId: String,
    val studentId: String,
    val studentName: String,
    val organizationId: String,
    val organizationName: String,
    val opportunityTitle: String,
    val title: String,
    val description: String,
    val scheduledTime: Long,
    val durationMinutes: Int,
    val mode: String,
    val meetingLinkOrVenue: String,
    val instructions: String,
    val status: String
)

@Entity(tableName = "shared_application_documents")
data class SharedApplicationDocumentEntity(
    @PrimaryKey val id: String,
    val applicationId: String,
    val studentId: String,
    val organizationId: String,
    val organizationName: String,
    val opportunityTitle: String,
    val documentId: String,
    val documentName: String,
    val documentType: String,
    val purpose: String,
    val sharedAt: Long,
    val isConsentGranted: Boolean,
    val revokedAt: Long?
)

@Entity(tableName = "student_safety_reports")
data class StudentSafetyReportEntity(
    @PrimaryKey val id: String,
    val reporterStudentId: String,
    val targetType: String,
    val targetId: String,
    val targetName: String,
    val reason: String,
    val details: String,
    val status: String,
    val createdAt: Long
)

@Entity(tableName = "blocked_organizations")
data class BlockedOrganizationEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val blockedOrganizationId: String,
    val organizationName: String,
    val blockedAt: Long,
    val reason: String
)

@Entity(tableName = "connector_health_records")
data class ConnectorHealthEntity(
    @PrimaryKey val connectorId: String,
    val sourceName: String,
    val healthStatus: String,
    val lastSuccessfulSync: Long,
    val lastFailure: Long?,
    val consecutiveFailures: Int,
    val averageLatencyMs: Long
)

@Entity(tableName = "security_events")
data class SecurityEventEntity(
    @PrimaryKey val id: String,
    val eventType: String,
    val actorUserId: String,
    val actorRole: String,
    val targetResource: String,
    val severity: String,
    val details: String,
    val timestamp: Long
)

@Entity(tableName = "content_appeals")
data class ContentAppealEntity(
    @PrimaryKey val id: String,
    val organizationId: String,
    val organizationName: String,
    val targetId: String,
    val appealType: String,
    val reason: String,
    val supportingEvidence: String,
    val status: String,
    val createdAt: Long,
    val reviewNotes: String?
)
