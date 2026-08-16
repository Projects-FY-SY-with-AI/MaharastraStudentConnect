package com.example.data.models

enum class SearchIntentType {
    GENERAL_DISCOVERY,
    SCHOLARSHIP_SEARCH,
    INTERNSHIP_SEARCH,
    JOB_SEARCH,
    COLLEGE_SEARCH,
    COURSE_SEARCH,
    EARN_AND_LEARN_SEARCH,
    NOTICES_AND_EXAMS_SEARCH,
    SKILL_SEARCH
}

data class ParsedSearchIntent(
    val rawQuery: String,
    val primaryIntent: SearchIntentType,
    val targetCategory: SearchResultType? = null,
    val extractedLocation: String? = null, // e.g. "Pune", "Mumbai", "Nagpur"
    val extractedCourse: String? = null,   // e.g. "B.Sc CS", "B.Tech"
    val extractedSkills: List<String> = emptyList(), // e.g. ["Python", "Linux", "Cybersecurity"]
    val isRemoteOnly: Boolean = false,
    val isGovernmentOnly: Boolean = false,
    val isZeroFeeOnly: Boolean = false
)

data class SearchResultProvenanceDetails(
    val canonicalId: String,
    val sourceName: String,
    val sourceUrl: String,
    val authorityLevel: AuthorityLevel,
    val verificationLevel: SourceVerificationStatus,
    val freshness: DataFreshnessState,
    val lastCheckedTimestamp: String,
    val dataQualityScore: Int,
    val sourceBadge: SearchSourceBadgeType,
    val matchBreakdown: List<String>,
    val multiSourceOrigins: List<String> = emptyList(),
    val directPublisherPledgeSigned: Boolean = false
)
