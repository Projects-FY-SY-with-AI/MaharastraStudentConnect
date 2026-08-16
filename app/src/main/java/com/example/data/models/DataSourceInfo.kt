package com.example.data.models

enum class SourceType {
    GOVERNMENT_PORTAL,
    UNIVERSITY_PORTAL,
    COLLEGE_WEBSITE,
    DEPARTMENT_PAGE,
    EXAMINATION_CELL,
    SCHOLARSHIP_CELL,
    PLACEMENT_CELL,
    NOTICE_BOARD
}

enum class SourceVerificationStatus {
    VERIFIED,
    LIKELY_VERIFIED,
    PARTIALLY_VERIFIED,
    PENDING,
    STALE,
    UNVERIFIED,
    FLAGGED,
    FAILED
}

enum class DataConfidence {
    HIGH,
    MEDIUM,
    LOW
}

data class DataSourceInfo(
    val sourceName: String,
    val sourceUrl: String,
    val sourceType: SourceType = SourceType.GOVERNMENT_PORTAL,
    val fetchedAt: String? = null,
    val publishedAt: String? = null,
    val lastVerifiedAt: String? = null,
    val verificationStatus: SourceVerificationStatus = SourceVerificationStatus.VERIFIED,
    val confidence: DataConfidence = DataConfidence.HIGH
)
