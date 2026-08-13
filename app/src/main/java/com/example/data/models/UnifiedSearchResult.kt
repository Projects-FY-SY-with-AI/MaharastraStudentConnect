package com.example.data.models

enum class SearchResultType {
    COLLEGE,
    COURSE,
    GOVERNMENT_SCHOLARSHIP,
    PRIVATE_SCHOLARSHIP,
    JOB,
    INTERNSHIP,
    SKILL,
    NOTICES
}

data class UnifiedSearchResult(
    val id: String,
    val resultType: SearchResultType,
    val title: String,
    val subtitle: String, // e.g. "Savitribai Phule Pune University • Pune"
    val description: String,
    val primaryAttribute: String, // e.g. "₹50% Fee Waiver", "₹15,000 / Mo Stipend", "3 Years"
    val location: String = "Pune, Maharashtra",
    val sourceName: String,
    val sourceUrl: String,
    val verificationStatus: SourceVerificationStatus = SourceVerificationStatus.VERIFIED,
    val freshness: OpportunityFreshness = OpportunityFreshness.RECENT,
    val matchPercentage: Int = 85,
    val matchReasons: List<String> = emptyList(),
    val rawPayloadId: String? = null
)

data class SearchQueryMetadata(
    val queryText: String,
    val timestamp: String = "13 Aug 2026, 03:30 PM",
    val resultCount: Int = 0
)
