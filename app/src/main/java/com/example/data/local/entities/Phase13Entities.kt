package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "cached_unified_search_results")
data class CachedUnifiedSearchResultEntity(
    @PrimaryKey
    val id: String,
    val queryKey: String,
    val resultType: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val primaryAttribute: String,
    val location: String,
    val sourceName: String,
    val sourceUrl: String,
    val verificationStatus: String,
    val freshness: String,
    val matchPercentage: Int,
    val matchReasonsJson: String, // comma or json formatted
    val cachedAtTimestamp: Long = System.currentTimeMillis(),
    val ttlSeconds: Long = 3600L // 1 hour TTL
)

@Entity(tableName = "cached_canonical_entities")
data class CachedCanonicalEntityRecord(
    @PrimaryKey
    val canonicalId: String,
    val entityType: String,
    val normalizedTitle: String,
    val organizationName: String,
    val location: String,
    val canonicalUrl: String,
    val fingerprintSha256: String,
    val primarySourceId: String,
    val authorityLevel: String,
    val verificationLevel: String,
    val freshness: String,
    val lastVerifiedTimestamp: String,
    val rawJson: String
)

@Entity(tableName = "data_ingestion_audit_entries")
data class DataIngestionAuditEntity(
    @PrimaryKey
    val runId: String = UUID.randomUUID().toString(),
    val connectorId: String,
    val sourceName: String,
    val startedAt: String,
    val completedAt: String,
    val status: String,
    val recordsDiscovered: Int,
    val recordsAccepted: Int,
    val recordsRejected: Int,
    val duplicatesDetected: Int,
    val executionTimeMs: Long,
    val dataQualityScore: Int,
    val warningsJson: String,
    val errorMessage: String?
)

@Entity(tableName = "manual_data_review_records")
data class ManualDataReviewEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val candidateSourceId: String,
    val candidateTitle: String,
    val candidateOrganization: String,
    val candidateUrl: String,
    val entityType: String,
    val reviewStatus: String,
    val flaggedReasonsJson: String,
    val scamRiskScore: Int,
    val submittedAt: String,
    val reviewedAt: String?,
    val moderatorNotes: String?
)

@Entity(tableName = "data_change_history_records")
data class DataChangeHistoryEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val canonicalId: String,
    val entityTitle: String,
    val fieldName: String,
    val oldValue: String?,
    val newValue: String?,
    val sourceName: String,
    val impactLevel: String,
    val summaryText: String,
    val detectedAt: String
)
