package com.example.data.models

import java.util.UUID

enum class OpportunitySourceType(val displayName: String, val isDirect: Boolean) {
    DIRECT_PLATFORM_POST("Direct Platform Post", true),
    OFFICIAL_COMPANY_SOURCE("Official Company Careers", false),
    OFFICIAL_COLLEGE_SOURCE("Official College Placement", false),
    OFFICIAL_UNIVERSITY_SOURCE("State University Portal", false),
    OFFICIAL_GOVERNMENT_SOURCE("Official Government Portal", false),
    OFFICIAL_NGO_SOURCE("Registered NGO / Foundation", false),
    VERIFIED_PARTNER_API("Verified Partner Feed", false),
    AUTHORIZED_JOB_FEED("Authorized Opportunity Feed", false),
    RSS_OR_XML_FEED("Official RSS / XML Feed", false),
    EXTERNAL_PLATFORM_LINK("External Platform Reference", false),
    MANUAL_PLATFORM_CURATED("Maharashtra Student Connect Curated", false)
}

enum class ApplicationDestinationType(val label: String) {
    IN_APP_APPLICATION("In-App Direct Application"),
    OFFICIAL_EXTERNAL_APPLICATION("Official Organization Website"),
    PARTNER_PLATFORM("Authorized Partner Portal"),
    EXTERNAL_PLATFORM("External Career Portal"),
    EMAIL_APPLICATION("Official Email Application"),
    OTHER("Other Application Method")
}

enum class OpportunityTrustLevel(
    val title: String,
    val description: String,
    val badgeColorHex: String,
    val iconName: String
) {
    DIRECT_VERIFIED(
        "Direct Verified",
        "Posted directly by a verified organization administrator.",
        "#1B5E20",
        "verified_user"
    ),
    OFFICIAL_SOURCE(
        "Official Source",
        "Discovered directly from the organization's official careers or notice page.",
        "#2E7D32",
        "policy"
    ),
    VERIFIED_PARTNER(
        "Verified Partner",
        "Provided through an authorized educational partner or approved feed.",
        "#1976D2",
        "handshake"
    ),
    PLATFORM_CURATED(
        "Platform Curated",
        "Vetted and curated by Maharashtra Student Connect moderation team.",
        "#0288D1",
        "fact_check"
    ),
    EXTERNAL_REFERENCE(
        "External Reference",
        "Available through an external platform. Verify terms before applying.",
        "#6A1B9A",
        "open_in_new"
    ),
    COMMUNITY_REPORTED(
        "Community Sourced",
        "Shared by student community and currently under verification.",
        "#F57C00",
        "group"
    ),
    UNVERIFIED(
        "Unverified Source",
        "Source provenance has not been verified yet.",
        "#757575",
        "help_outline"
    ),
    RESTRICTED(
        "Restricted Listing",
        "This listing has been restricted due to compliance or terms review.",
        "#C62828",
        "block"
    ),
    SUSPICIOUS(
        "Caution / Under Review",
        "Flagged for suspicious terms, fee demands, or domain mismatches.",
        "#D32F2F",
        "warning"
    )
}

enum class OpportunityFreshnessStatus(val label: String, val badgeColorHex: String) {
    FRESH("Fresh & Active", "#2E7D32"),
    AGING("Verified 3+ Days Ago", "#F57C00"),
    STALE("Requires Revalidation", "#E65100"),
    EXPIRED("Deadline Expired", "#757575"),
    UNKNOWN("Verification Pending", "#9E9E9E")
}

data class OpportunityProvenance(
    val sourceId: String = UUID.randomUUID().toString(),
    val sourceName: String = "Maharashtra Student Connect Direct",
    val sourceType: OpportunitySourceType = OpportunitySourceType.DIRECT_PLATFORM_POST,
    val sourceUrl: String = "https://mahadbt.maharashtra.gov.in",
    val originalUrl: String = "https://mahadbt.maharashtra.gov.in",
    val organizationId: String? = null,
    val organizationName: String = "Verified Partner",
    val discoveredAt: Long = System.currentTimeMillis() - 86400000L,
    val publishedAt: Long = System.currentTimeMillis() - 86400000L,
    val lastVerifiedAt: Long = System.currentTimeMillis(),
    val lastUpdatedAt: Long = System.currentTimeMillis(),
    val freshnessStatus: OpportunityFreshnessStatus = OpportunityFreshnessStatus.FRESH,
    val freshnessExplanation: String = "Verified live within the last 24 hours.",
    val trustLevel: OpportunityTrustLevel = OpportunityTrustLevel.DIRECT_VERIFIED,
    val sourceConfidence: Int = 98,
    val applicationDestination: String = "Maharashtra Student Connect Portal",
    val applicationDestinationType: ApplicationDestinationType = ApplicationDestinationType.IN_APP_APPLICATION,
    val verificationExplanation: String = "Posted directly by an authenticated institution official."
)

enum class ChangeImpactLevel(val label: String, val badgeColorHex: String) {
    LOW("Minor Clarification", "#757575"),
    MEDIUM("Details Updated", "#0288D1"),
    HIGH("Important Requirement Update", "#F57C00"),
    CRITICAL("Deadline / Salary / Link Changed", "#D32F2F")
}

data class OpportunityVersion(
    val id: String = UUID.randomUUID().toString(),
    val opportunityId: String,
    val changedField: String,
    val oldValue: String,
    val newValue: String,
    val source: String = "Automatic Ingestion",
    val timestamp: Long = System.currentTimeMillis(),
    val impactLevel: ChangeImpactLevel = ChangeImpactLevel.MEDIUM,
    val impactSummary: String = "Requirements have been updated by the employer."
)

data class OpportunitySourceVariant(
    val id: String = UUID.randomUUID().toString(),
    val opportunityId: String,
    val sourceName: String,
    val sourceType: OpportunitySourceType,
    val sourceUrl: String,
    val trustLevel: OpportunityTrustLevel,
    val discoveredAt: Long = System.currentTimeMillis()
)

data class OpportunityDeduplicationResult(
    val state: DeduplicationState,
    val canonicalOpportunityId: String,
    val confidence: Double,
    val matchingSignals: List<String>,
    val alternativeSources: List<OpportunitySourceVariant> = emptyList()
)

enum class DeduplicationState {
    UNIQUE,
    LIKELY_DUPLICATE,
    CONFIRMED_DUPLICATE,
    MERGED,
    SOURCE_VARIANT
}
