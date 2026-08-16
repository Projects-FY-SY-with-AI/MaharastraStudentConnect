package com.example.data.models

import java.util.UUID

/**
 * Phase 13 Ingestion Pipeline & Security Audit Models
 */
data class DataIngestionAuditRun(
    val id: String = UUID.randomUUID().toString(),
    val connectorId: String,
    val sourceName: String,
    val startedAt: String,
    val completedAt: String? = null,
    val status: String = "SUCCESS", // SUCCESS, FAILED, DEGRADED, RATE_LIMITED
    val recordsDiscovered: Int = 0,
    val recordsAccepted: Int = 0,
    val recordsRejected: Int = 0,
    val duplicatesDetected: Int = 0,
    val executionTimeMs: Long = 0,
    val dataQualityScore: Int = 95,
    val warnings: List<String> = emptyList(),
    val errorMessage: String? = null
)

data class DataChangeRecord(
    val id: String = UUID.randomUUID().toString(),
    val canonicalId: String,
    val entityTitle: String,
    val fieldName: String, // DEADLINE, STIPEND, ELIGIBILITY, STATUS, URL
    val oldValue: String?,
    val newValue: String?,
    val sourceName: String,
    val impactLevel: String = "MEDIUM", // LOW, MEDIUM, HIGH, CRITICAL
    val summaryText: String,
    val detectedAt: String
)

data class SanitizationSecurityReport(
    val isSafe: Boolean,
    val sanitizedText: String,
    val flagsRaised: List<String> = emptyList(),
    val riskScore: Int = 0, // 0 to 100
    val containsPayToApplyScamIndicator: Boolean = false,
    val containsMaliciousUrl: Boolean = false
)

enum class ReviewQueueStatus(val label: String) {
    CANDIDATE("New Candidate"),
    UNDER_REVIEW("Moderator Review"),
    VERIFIED("Verified & Published"),
    PARTNER_APPROVED("Partner Approved"),
    REJECTED("Rejected"),
    SUSPICIOUS("Flagged Suspicious")
}

data class ManualDataReviewItem(
    val id: String = UUID.randomUUID().toString(),
    val candidateSourceId: String,
    val candidateTitle: String,
    val candidateOrganization: String,
    val candidateUrl: String,
    val entityType: String,
    val status: ReviewQueueStatus = ReviewQueueStatus.UNDER_REVIEW,
    val flaggedReasons: List<String> = emptyList(),
    val scamRiskScore: Int = 0,
    val submittedAt: String,
    val reviewedAt: String? = null,
    val moderatorNotes: String? = null
)
