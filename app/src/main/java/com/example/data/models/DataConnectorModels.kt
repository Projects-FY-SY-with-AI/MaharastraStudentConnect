package com.example.data.models

import java.util.UUID

/**
 * Phase 13 Unified Data Connector Contract
 */
interface UnifiedDataConnector {
    val connectorId: String
    val sourceId: String
    val supportedCategories: List<String> // e.g. ["SCHOLARSHIP", "JOB", "INTERNSHIP", "EARN_AND_LEARN", "NOTICE"]

    suspend fun fetch(query: String? = null): RawIngestionResponse
    suspend fun validate(raw: RawIngestionResponse): Boolean
    suspend fun normalize(raw: RawIngestionResponse): List<NormalizedIngestionPayload>
    suspend fun healthCheck(): ConnectorHealthSnapshot
    fun getFreshness(): OpportunityFreshness
    fun getSourcePolicy(): SourceAccessPolicy
}

data class RawIngestionResponse(
    val sourceId: String,
    val rawPayload: String,
    val httpStatusCode: Int = 200,
    val fetchedAtIso: String,
    val responseTimeMs: Long,
    val contentType: String = "application/json"
)

data class SourceAccessPolicy(
    val allowedUsage: String = "PUBLIC_STUDENT_ACCESS",
    val rateLimitRequestsPerMin: Int = 60,
    val maxRetries: Int = 3,
    val exponentialBackoffBaseMs: Long = 1000L,
    val circuitBreakerThresholdFailures: Int = 5,
    val isHeadlessAllowed: Boolean = true,
    val attributionRequirement: String = "MANDATORY_SOURCE_LINK"
)

data class ConnectorHealthSnapshot(
    val connectorId: String,
    val sourceId: String,
    val sourceName: String,
    val healthState: SourceHealthState,
    val successRatePercentage: Int,
    val averageLatencyMs: Long,
    val lastSuccessfulSync: String,
    val lastFailure: String? = null,
    val consecutiveFailures: Int = 0,
    val recordYield: Int = 0,
    val duplicateRatePercentage: Int = 0,
    val dataQualityScore: Int = 95
)

enum class DataFreshnessState(val label: String, val badgeColorHex: String) {
    LIVE("Live Feed", "#2E7D32"),
    FRESH("Verified Today", "#388E3C"),
    RECENT("Verified This Week", "#1976D2"),
    AGING("Aging (>14 days)", "#F57C00"),
    STALE("Stale / Verify on Source", "#D32F2F"),
    EXPIRED("Expired", "#757575"),
    UNKNOWN("Verification Pending", "#616161")
}

enum class DuplicateMatchLevel {
    EXACT_DUPLICATE,    // 100% hash match or identical canonical URL + Org
    LIKELY_DUPLICATE,   // >90% semantic & metadata match
    POSSIBLE_DUPLICATE, // >70% match on org + title
    UNIQUE              // Distinct entity
}

enum class SearchSourceBadgeType(val displayName: String) {
    OFFICIAL("🏛️ Official Source"),
    DIRECT_PUBLISHER("🏢 Direct Publisher"),
    VERIFIED_PARTNER("🤝 Verified Partner"),
    VERIFIED_TRUST("🌸 Verified NGO / Trust"),
    AGGREGATED("🌐 Aggregated / Source Linked"),
    CACHED("⚡ Cached Snapshot")
}

data class CanonicalSourceLink(
    val sourceId: String,
    val sourceName: String,
    val sourceUrl: String,
    val authorityLevel: AuthorityLevel,
    val discoveredAt: String,
    val lastCheckedAt: String,
    val rawTitle: String
)

data class CanonicalOpportunityIdentity(
    val canonicalId: String,
    val entityType: String,
    val normalizedTitle: String,
    val organizationName: String,
    val location: String,
    val canonicalApplicationUrl: String,
    val fingerprintSha256: String,
    val primarySourceId: String,
    val primaryAuthority: AuthorityLevel = AuthorityLevel.HIGH,
    val primaryVerification: SourceVerificationStatus = SourceVerificationStatus.VERIFIED,
    val sources: List<CanonicalSourceLink> = emptyList(),
    val firstDiscoveredAt: String,
    val lastVerifiedAt: String,
    val freshness: DataFreshnessState = DataFreshnessState.FRESH,
    val isActive: Boolean = true
)

enum class ConnectorCategory(val displayName: String, val badgeColorHex: String) {
    GOVERNMENT("🏛️ Government Portal", "#2E7D32"),
    UNIVERSITY("🎓 University Portal", "#1565C0"),
    COLLEGE("🏫 College Directory", "#6A1B9A"),
    SCHOLARSHIP_FOUNDATION("🌸 Scholarship Foundation / NGO", "#C2185B"),
    COMPANY_CAREER("🏢 Enterprise Career Portal", "#00838F"),
    JOB_PLATFORM("💼 Authorized Job Feed", "#E65100"),
    CAMPUS_EARN_LEARN("🤝 Campus Earn & Learn", "#2E7D32"),
    ORGANIZATION_PUBLISHER("✨ Direct Publisher", "#0288D1")
}

data class ConnectorRequest(
    val query: String? = null,
    val category: String? = null,
    val district: String? = null,
    val taluka: String? = null,
    val page: Int = 1,
    val pageSize: Int = 20,
    val forceLiveFetch: Boolean = false
)

data class ConnectorResult(
    val connectorId: String,
    val sourceId: String,
    val sourceName: String,
    val isSuccess: Boolean,
    val items: List<UnifiedOpportunity> = emptyList(),
    val rawPayload: String? = null,
    val httpStatusCode: Int = 200,
    val executionTimeMs: Long = 0L,
    val errorMessage: String? = null,
    val freshness: OpportunityFreshness = OpportunityFreshness.LIVE,
    val qualityScore: Int = 95,
    val conflictNotice: String? = null
)

/**
 * Phase 18 Standardized External Data Connector Interface
 */
interface ExternalDataConnector {
    val sourceId: String
    val sourceName: String
    val authorityLevel: AuthorityLevel
    val supportedOpportunityTypes: List<OpportunityType>
    val connectorCategory: ConnectorCategory

    suspend fun fetchData(request: ConnectorRequest = ConnectorRequest()): ConnectorResult
    suspend fun healthCheck(): ConnectorHealthSnapshot
    fun getFreshness(): OpportunityFreshness
    fun getSourcePolicy(): SourceAccessPolicy
}
