package com.example.data.models

enum class ApplicationStatus {
    NOT_OPEN,
    OPEN,
    CLOSING_SOON,
    CLOSED,
    UNKNOWN
}

enum class SourceHealthStatus {
    ACTIVE,
    TEMPORARILY_UNAVAILABLE,
    FAILED,
    STALE,
    DISABLED
}

data class SourceHealth(
    val sourceName: String,
    val status: SourceHealthStatus,
    val lastSuccessfulFetch: String,
    val errorMessage: String? = null
)

data class ScholarshipDefinition(
    val id: String,
    val name: String,
    val provider: String,
    val category: String,
    val eligibleCourse: String,
    val minPercentage: Double,
    val maxIncome: Double,
    val requiredDocuments: List<String>,
    val officialPortalUrl: String,
    val description: String
)

data class ScholarshipLiveStatus(
    val scholarshipId: String,
    val academicYear: String = "2026-2027",
    val applicationStatus: ApplicationStatus,
    val applicationOpenDate: String? = null,
    val applicationDeadline: String? = null,
    val renewalDeadline: String? = null,
    val officialNoticeTitle: String? = null,
    val officialNoticeUrl: String? = null,
    val sourceInfo: DataSourceInfo,
    val lastCheckedAt: String,
    val isUpdated: Boolean = false,
    val previousDeadline: String? = null,
    val changeNotes: String? = null
) {
    fun getDeadlineStateText(): String {
        if (applicationDeadline == null) return "Deadline unavailable"
        if (applicationStatus == ApplicationStatus.CLOSED) return "CLOSED"
        
        // Simple deterministic day estimation logic based on standard format or mock relative days
        return when {
            applicationDeadline.contains("Today", ignoreCase = true) -> "CLOSING TODAY"
            applicationDeadline.contains("Tomorrow", ignoreCase = true) -> "1 DAY LEFT"
            applicationStatus == ApplicationStatus.CLOSING_SOON -> "CLOSING SOON (${applicationDeadline})"
            else -> "Closes $applicationDeadline"
        }
    }
}

interface ScholarshipSourceConnector {
    suspend fun fetchScholarshipUpdates(): Result<List<ScholarshipLiveStatus>>
    suspend fun getSourceHealth(): SourceHealth
}

class MahaDbtSourceConnector : ScholarshipSourceConnector {
    override suspend fun fetchScholarshipUpdates(): Result<List<ScholarshipLiveStatus>> {
        val nowStr = "13 Aug 2026, 03:30 PM"
        val mockUpdates = listOf(
            ScholarshipLiveStatus(
                scholarshipId = "sch_1",
                academicYear = "2026-2027",
                applicationStatus = ApplicationStatus.OPEN,
                applicationOpenDate = "01 Aug 2026",
                applicationDeadline = "15 Sep 2026",
                renewalDeadline = "30 Sep 2026",
                officialNoticeTitle = "MahaDBT 2026-27 Portal Open for Rajarshi Shahu Maharaj Scheme",
                officialNoticeUrl = "https://mahadbt.maharashtra.gov.in/Notices/2026_RSM_Open.pdf",
                sourceInfo = DataSourceInfo(
                    sourceName = "MahaDBT Official Portal",
                    sourceUrl = "https://mahadbt.maharashtra.gov.in",
                    sourceType = SourceType.GOVERNMENT_PORTAL,
                    fetchedAt = nowStr,
                    lastVerifiedAt = nowStr,
                    verificationStatus = SourceVerificationStatus.VERIFIED,
                    confidence = DataConfidence.HIGH
                ),
                lastCheckedAt = nowStr,
                isUpdated = true,
                previousDeadline = "31 Aug 2026",
                changeNotes = "Deadline extended by 15 days by Higher & Technical Education Dept."
            ),
            ScholarshipLiveStatus(
                scholarshipId = "sch_2",
                academicYear = "2026-2027",
                applicationStatus = ApplicationStatus.CLOSING_SOON,
                applicationOpenDate = "15 Jul 2026",
                applicationDeadline = "20 Aug 2026",
                renewalDeadline = "25 Aug 2026",
                officialNoticeTitle = "Post Matric Scholarship for OBC/SBC Students - Final Round",
                officialNoticeUrl = "https://mahadbt.maharashtra.gov.in/Notices/OBC_PostMatric.pdf",
                sourceInfo = DataSourceInfo(
                    sourceName = "MahaDBT Social Justice Dept",
                    sourceUrl = "https://mahadbt.maharashtra.gov.in",
                    sourceType = SourceType.GOVERNMENT_PORTAL,
                    fetchedAt = nowStr,
                    lastVerifiedAt = nowStr,
                    verificationStatus = SourceVerificationStatus.VERIFIED,
                    confidence = DataConfidence.HIGH
                ),
                lastCheckedAt = nowStr
            )
        )
        return Result.success(mockUpdates)
    }

    override suspend fun getSourceHealth(): SourceHealth {
        return SourceHealth(
            sourceName = "MahaDBT Direct Portal",
            status = SourceHealthStatus.ACTIVE,
            lastSuccessfulFetch = "13 Aug 2026, 03:30 PM"
        )
    }
}

class NspSourceConnector : ScholarshipSourceConnector {
    override suspend fun fetchScholarshipUpdates(): Result<List<ScholarshipLiveStatus>> {
        val nowStr = "13 Aug 2026, 03:30 PM"
        val mockUpdates = listOf(
            ScholarshipLiveStatus(
                scholarshipId = "sch_3",
                academicYear = "2026-2027",
                applicationStatus = ApplicationStatus.OPEN,
                applicationOpenDate = "01 Aug 2026",
                applicationDeadline = "31 Oct 2026",
                officialNoticeTitle = "Central Sector Scheme for University Students 2026",
                officialNoticeUrl = "https://scholarships.gov.in/public/CSSS_2026.pdf",
                sourceInfo = DataSourceInfo(
                    sourceName = "National Scholarship Portal (NSP)",
                    sourceUrl = "https://scholarships.gov.in",
                    sourceType = SourceType.GOVERNMENT_PORTAL,
                    fetchedAt = nowStr,
                    lastVerifiedAt = nowStr,
                    verificationStatus = SourceVerificationStatus.VERIFIED,
                    confidence = DataConfidence.HIGH
                ),
                lastCheckedAt = nowStr
            )
        )
        return Result.success(mockUpdates)
    }

    override suspend fun getSourceHealth(): SourceHealth {
        return SourceHealth(
            sourceName = "National Scholarship Portal",
            status = SourceHealthStatus.ACTIVE,
            lastSuccessfulFetch = "13 Aug 2026, 03:30 PM"
        )
    }
}
