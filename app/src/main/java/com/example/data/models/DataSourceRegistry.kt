package com.example.data.models

import java.util.UUID

enum class ConnectorType {
    API,
    RSS,
    HTML,
    PDF,
    MANUAL,
    DATABASE
}

enum class AuthorityLevel(val rank: Int) {
    HIGH(1),       // e.g. MahaDBT, SPPU Official Portal
    MEDIUM(2),     // e.g. Recognized NGO Foundation, Top University Dept
    LOW(3)         // e.g. Public Directory, External Aggregator
}

enum class SourceHealthState {
    HEALTHY,
    DEGRADED,
    STALE,
    FAILING,
    DISABLED
}

data class DataSourceRegistryEntry(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val organizationName: String,
    val sourceType: SourceType = SourceType.GOVERNMENT_PORTAL,
    val baseUrl: String,
    val connectorType: ConnectorType = ConnectorType.API,
    val authorityLevel: AuthorityLevel = AuthorityLevel.HIGH,
    val verificationStatus: SourceVerificationStatus = SourceVerificationStatus.VERIFIED,
    val isActive: Boolean = true,
    val lastSuccessfulSync: String? = "2026-08-13 08:00 AM",
    val lastFailedSync: String? = null,
    val lastError: String? = null,
    val syncFrequency: String = "HOURLY",
    val rateLimitRequestsPerMin: Int = 60,
    val healthState: SourceHealthState = SourceHealthState.HEALTHY
)

/**
 * Generic Legacy Data Connector contract.
 * Source connectors implement this interface.
 */
interface LegacyDataIngestionConnector {
    fun getSourceInformation(): DataSourceRegistryEntry
    suspend fun fetchRawData(query: String? = null): String
    suspend fun validate(rawData: String): Boolean
    suspend fun normalize(rawData: String): List<NormalizedIngestionPayload>
    fun getFreshness(): OpportunityFreshness
    fun handleFailure(error: Throwable): SourceHealthState
}

data class NormalizedIngestionPayload(
    val entityId: String,
    val entityType: String, // SCHOLARSHIP, NOTICE, JOB, PRIVATE_GRANT
    val title: String,
    val sourceName: String,
    val sourceUrl: String,
    val authorityLevel: AuthorityLevel,
    val verificationStatus: SourceVerificationStatus,
    val rawJson: String,
    val contentHash: String
)

/**
 * Default Sources Catalog pre-registered in central registry
 */
object DataSourceRegistryCatalog {
    val OFFICIAL_SOURCES = listOf(
        DataSourceRegistryEntry(
            id = "src_mahadbt_1",
            name = "MahaDBT Direct Benefit Transfer",
            organizationName = "Government of Maharashtra",
            sourceType = SourceType.GOVERNMENT_PORTAL,
            baseUrl = "https://mahadbt.maharashtra.gov.in",
            connectorType = ConnectorType.API,
            authorityLevel = AuthorityLevel.HIGH
        ),
        DataSourceRegistryEntry(
            id = "src_sppu_1",
            name = "SPPU Official Portal",
            organizationName = "Savitribai Phule Pune University",
            sourceType = SourceType.UNIVERSITY_PORTAL,
            baseUrl = "http://www.unipune.ac.in",
            connectorType = ConnectorType.RSS,
            authorityLevel = AuthorityLevel.HIGH
        ),
        DataSourceRegistryEntry(
            id = "src_dte_1",
            name = "DTE Maharashtra Admissions & Grants",
            organizationName = "Directorate of Technical Education",
            sourceType = SourceType.GOVERNMENT_PORTAL,
            baseUrl = "https://dtemaharashtra.gov.in",
            connectorType = ConnectorType.API,
            authorityLevel = AuthorityLevel.HIGH
        ),
        DataSourceRegistryEntry(
            id = "src_lila_1",
            name = "Lila Poonawalla Foundation Grants",
            organizationName = "Lila Poonawalla Foundation",
            sourceType = SourceType.SCHOLARSHIP_CELL,
            baseUrl = "https://www.lilapoonawallafoundation.com",
            connectorType = ConnectorType.HTML,
            authorityLevel = AuthorityLevel.MEDIUM
        ),
        DataSourceRegistryEntry(
            id = "src_persistent_1",
            name = "Persistent Foundation Tech Scholarships",
            organizationName = "Persistent Systems Ltd",
            sourceType = SourceType.SCHOLARSHIP_CELL,
            baseUrl = "https://www.persistentfoundation.org",
            connectorType = ConnectorType.API,
            authorityLevel = AuthorityLevel.MEDIUM
        )
    )
}
