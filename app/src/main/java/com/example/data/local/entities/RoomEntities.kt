package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_opportunities")
data class CachedOpportunityEntity(
    @PrimaryKey val id: String,
    val title: String,
    val type: String, // JOB, INTERNSHIP, FELLOWSHIP, COMPETITION
    val companyOrDepartment: String,
    val district: String,
    val location: String,
    val stipendOrSalary: String,
    val deadline: String,
    val description: String,
    val requirements: String, // JSON or CSV string
    val isVerified: Boolean = true,
    val matchScorePercent: Int = 85,
    val cachedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + (24 * 3600 * 1000L) // 24 hours
)

@Entity(tableName = "cached_scholarships")
data class CachedScholarshipEntity(
    @PrimaryKey val id: String,
    val title: String,
    val department: String,
    val schemeName: String,
    val categoryEligibility: String, // OBC, SC, ST, EWS, OPEN, ALL
    val incomeCap: Double,
    val benefitAmountText: String,
    val deadline: String,
    val applicationUrl: String,
    val description: String,
    val isMahaDbtOfficial: Boolean = true,
    val cachedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + (12 * 3600 * 1000L) // 12 hours
)

@Entity(tableName = "cached_college_notices")
data class CachedCollegeNoticeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val collegeOrUniversityName: String,
    val noticeCategory: String, // EXAM, ADMISSION, SCHOLARSHIP, HOSTEL, GENERAL
    val publishDate: String,
    val deadlineDate: String?,
    val attachmentUrl: String?,
    val bodyContent: String,
    val isUrgent: Boolean = false,
    val cachedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + (6 * 3600 * 1000L) // 6 hours
)

@Entity(tableName = "student_alerts")
data class StudentAlertEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val alertType: String,
    val priority: String, // HIGH, MEDIUM, LOW
    val title: String,
    val description: String,
    val relatedEntityType: String?,
    val relatedEntityId: String?,
    val source: String,
    val createdAt: String,
    val isRead: Boolean = false,
    val isDismissed: Boolean = false,
    val updatedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "source_freshness_metadata")
data class SourceFreshnessEntity(
    @PrimaryKey val sourceId: String,
    val sourceName: String,
    val sourceType: String,
    val cachedAt: Long = System.currentTimeMillis(),
    val lastVerifiedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + (4 * 3600 * 1000L),
    val sourceStatus: String = "HEALTHY", // HEALTHY, DEGRADED, STALE, FAILING
    val freshnessState: String = "FRESH" // FRESH, RECENT, AGING, STALE, EXPIRED
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val filterCategory: String = "ALL",
    val searchedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_opportunities")
data class SavedOpportunityEntity(
    @PrimaryKey val entityId: String,
    val studentId: String,
    val entityType: String, // SCHOLARSHIP, JOB, NOTICE
    val title: String,
    val categoryText: String,
    val deadlineText: String,
    val savedAt: Long = System.currentTimeMillis(),
    val isSyncedRemote: Boolean = true
)

@Entity(tableName = "student_opportunity_lifecycle")
data class StudentOpportunityLifecycleEntity(
    @PrimaryKey val id: String, // studentId_entityId
    val studentId: String,
    val entityId: String,
    val entityType: String,
    val lifecycleStatus: String, // SAVED, APPLIED, DISMISSED, UNDER_REVIEW
    val updatedAt: Long = System.currentTimeMillis(),
    val notes: String? = null
)

@Entity(tableName = "pending_sync_actions")
data class PendingSyncActionEntity(
    @PrimaryKey val actionId: String,
    val studentId: String,
    val actionType: String, // SAVE, APPLY, DISMISS, REPORT_ISSUE, FEEDBACK
    val targetEntityType: String,
    val targetEntityId: String,
    val payloadJson: String,
    val status: String = "PENDING", // PENDING, SYNCING, SUCCESS, FAILED
    val createdAt: Long = System.currentTimeMillis(),
    val retryCount: Int = 0,
    val lastErrorMessage: String? = null
)

@Entity(tableName = "sync_metadata")
data class SyncMetadataEntity(
    @PrimaryKey val syncKey: String, // e.g. "ALL_SYNC", "SCHOLARSHIP_SYNC"
    val lastSyncTime: Long = System.currentTimeMillis(),
    val lastSuccessfulSync: Long = System.currentTimeMillis(),
    val lastStatus: String = "SUCCESS", // IDLE, SYNCING, SUCCESS, FAILED, OFFLINE, PARTIAL_SUCCESS
    val lastError: String? = null,
    val recordsAdded: Int = 0,
    val recordsUpdated: Int = 0,
    val recordsUnchanged: Int = 0,
    val sourceFailures: Int = 0
)
