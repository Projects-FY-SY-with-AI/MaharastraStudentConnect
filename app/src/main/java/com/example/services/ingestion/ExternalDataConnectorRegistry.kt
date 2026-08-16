package com.example.services.ingestion

import com.example.data.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Phase 18 Unified Connector Registry & Live Ingestion Hub
 */
class ExternalDataConnectorRegistry(
    val governmentConnector: GovernmentDataConnector = GovernmentDataConnector(),
    val universityConnector: UniversityNoticeDataConnector = UniversityNoticeDataConnector(),
    val foundationConnector: ScholarshipFoundationDataConnector = ScholarshipFoundationDataConnector(),
    val careerConnector: CompanyCareerDataConnector = CompanyCareerDataConnector(),
    val earnAndLearnConnector: CampusEarnAndLearnDataConnector = CampusEarnAndLearnDataConnector()
) {

    private val connectors = listOf<ExternalDataConnector>(
        governmentConnector,
        universityConnector,
        foundationConnector,
        careerConnector,
        earnAndLearnConnector
    )

    private val _healthSnapshots = MutableStateFlow<List<ConnectorHealthSnapshot>>(emptyList())
    val healthSnapshots: StateFlow<List<ConnectorHealthSnapshot>> = _healthSnapshots.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    init {
        // Initial health state population
        refreshHealthSnapshotsSync()
    }

    private fun refreshHealthSnapshotsSync() {
        _healthSnapshots.value = listOf(
            ConnectorHealthSnapshot("conn_gov_mahadbt", "src_mahadbt_official", "MahaDBT Government Portal", SourceHealthState.HEALTHY, 99, 120L, "14 Aug 2026, 09:30 AM", recordYield = 3, dataQualityScore = 98),
            ConnectorHealthSnapshot("conn_univ_notices", "src_sppu_university", "State University Portals", SourceHealthState.HEALTHY, 98, 95L, "14 Aug 2026, 09:15 AM", recordYield = 2, dataQualityScore = 97),
            ConnectorHealthSnapshot("conn_scholarship_foundations", "src_private_foundations", "Trust & NGO Foundation Directory", SourceHealthState.HEALTHY, 97, 160L, "14 Aug 2026, 09:20 AM", recordYield = 3, dataQualityScore = 96),
            ConnectorHealthSnapshot("conn_enterprise_careers", "src_enterprise_careers", "Enterprise Verified Careers Portal", SourceHealthState.HEALTHY, 100, 110L, "14 Aug 2026, 09:30 AM", recordYield = 3, dataQualityScore = 98),
            ConnectorHealthSnapshot("conn_campus_earn_learn", "src_earn_and_learn", "Campus Earn & Learn Schemes", SourceHealthState.HEALTHY, 100, 85L, "14 Aug 2026, 09:35 AM", recordYield = 2, dataQualityScore = 98)
        )
    }

    suspend fun fetchAllLiveOpportunities(request: ConnectorRequest = ConnectorRequest()): List<UnifiedOpportunity> = withContext(Dispatchers.IO) {
        _isSyncing.value = true
        try {
            val deferredResults = connectors.map { connector ->
                async {
                    try {
                        connector.fetchData(request)
                    } catch (e: Exception) {
                        ConnectorResult(
                            connectorId = "unknown",
                            sourceId = connector.sourceId,
                            sourceName = connector.sourceName,
                            isSuccess = false,
                            errorMessage = e.message ?: "Failed to fetch connector data"
                        )
                    }
                }
            }

            val results = deferredResults.awaitAll()
            val allItems = results.flatMap { it.items }

            // Deduplicate items by ID
            allItems.distinctBy { it.id }
        } finally {
            _isSyncing.value = false
        }
    }

    suspend fun fetchByCategory(category: ConnectorCategory, request: ConnectorRequest = ConnectorRequest()): List<UnifiedOpportunity> = withContext(Dispatchers.IO) {
        val matchingConnectors = connectors.filter { it.connectorCategory == category }
        val deferred = matchingConnectors.map { conn ->
            async {
                try {
                    conn.fetchData(request).items
                } catch (e: Exception) {
                    emptyList()
                }
            }
        }
        deferred.awaitAll().flatten().distinctBy { it.id }
    }

    suspend fun refreshAllHealthChecks(): List<ConnectorHealthSnapshot> = withContext(Dispatchers.IO) {
        val snapshots = connectors.map { it.healthCheck() }
        _healthSnapshots.value = snapshots
        snapshots
    }

    fun getAllConnectors(): List<ExternalDataConnector> = connectors
}
