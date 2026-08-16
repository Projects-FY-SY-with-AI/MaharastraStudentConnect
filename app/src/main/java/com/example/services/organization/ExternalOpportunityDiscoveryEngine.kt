package com.example.services.organization

import com.example.data.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class ExternalOpportunityDiscoveryEngine(
    val connectors: List<ExternalOpportunityConnector> = listOf(
        OfficialCareerSiteConnector(),
        GovernmentEmploymentConnector(),
        UniversityCareerConnector(),
        ScholarshipFoundationConnector()
    ),
    private val normalizationEngine: OpportunityNormalizationEngine = OpportunityNormalizationEngine(),
    private val deduplicationEngine: OpportunityDeduplicationEngine = OpportunityDeduplicationEngine(),
    private val freshnessEngine: OpportunityFreshnessEngine = OpportunityFreshnessEngine(),
    private val riskEngine: OpportunityRiskEngine = OpportunityRiskEngine()
) {

    private val _discoveredOpportunities = MutableStateFlow<List<UnifiedOpportunity>>(emptyList())
    val discoveredOpportunities: StateFlow<List<UnifiedOpportunity>> = _discoveredOpportunities.asStateFlow()

    private val _syncReports = MutableStateFlow<List<ConnectorSyncReport>>(emptyList())
    val syncReports: StateFlow<List<ConnectorSyncReport>> = _syncReports.asStateFlow()

    suspend fun runDiscoveryPipeline(existingOpportunities: List<UnifiedOpportunity>): List<UnifiedOpportunity> = withContext(Dispatchers.Default) {
        val newDiscovered = mutableListOf<UnifiedOpportunity>()
        val reports = mutableListOf<ConnectorSyncReport>()

        for (connector in connectors) {
            val startTime = System.currentTimeMillis()
            try {
                val rawPayloads = connector.discoverRawOpportunities()
                var publishedCount = 0
                var deduplicatedCount = 0

                for (payload in rawPayloads) {
                    val normalized = normalizationEngine.normalize(payload, connector)

                    // Evaluate duplicate against accumulated and existing list
                    val dedupResult = deduplicationEngine.evaluateDuplicate(normalized, existingOpportunities + newDiscovered)
                    if (dedupResult.state == DeduplicationState.CONFIRMED_DUPLICATE) {
                        deduplicatedCount++
                        continue
                    }

                    // Evaluate Freshness
                    val (freshness, explanation) = freshnessEngine.evaluateFreshness(
                        lastVerifiedAt = normalized.provenance.lastVerifiedAt,
                        deadlineStr = normalized.deadline,
                        connectorHealthy = connector.healthStatus == ConnectorHealthStatus.HEALTHY
                    )

                    // Evaluate Risk
                    val risk = riskEngine.evaluateRisk(
                        title = normalized.title,
                        description = normalized.description,
                        organizationName = normalized.source,
                        contactEmail = normalized.contactEmail,
                        applicationUrl = normalized.applicationUrl,
                        isDirectVerified = connector.defaultTrustLevel == OpportunityTrustLevel.OFFICIAL_SOURCE,
                        opportunityId = normalized.id
                    )

                    val processedOpportunity = normalized.copy(
                        provenance = normalized.provenance.copy(
                            freshnessStatus = freshness,
                            freshnessExplanation = explanation
                        ),
                        riskAssessment = risk
                    )

                    if (risk.riskLevel.allowsPublishing && freshness != OpportunityFreshnessStatus.EXPIRED) {
                        newDiscovered.add(processedOpportunity)
                        publishedCount++
                    }
                }

                connector.healthStatus = ConnectorHealthStatus.HEALTHY
                connector.lastSuccessfulSync = System.currentTimeMillis()
                connector.consecutiveFailures = 0

                reports.add(
                    ConnectorSyncReport(
                        connectorId = connector.connectorId,
                        itemsDiscovered = rawPayloads.size,
                        itemsNormalized = rawPayloads.size,
                        itemsDeduplicated = deduplicatedCount,
                        itemsPublished = publishedCount,
                        durationMs = System.currentTimeMillis() - startTime,
                        success = true
                    )
                )
            } catch (e: Exception) {
                connector.consecutiveFailures++
                connector.lastFailure = System.currentTimeMillis()
                connector.healthStatus = if (connector.consecutiveFailures > 2) ConnectorHealthStatus.FAILING else ConnectorHealthStatus.DEGRADED

                reports.add(
                    ConnectorSyncReport(
                        connectorId = connector.connectorId,
                        itemsDiscovered = 0,
                        itemsNormalized = 0,
                        itemsDeduplicated = 0,
                        itemsPublished = 0,
                        durationMs = System.currentTimeMillis() - startTime,
                        success = false,
                        errorMessage = e.message ?: "Unknown connector error"
                    )
                )
            }
        }

        _syncReports.value = reports
        _discoveredOpportunities.value = newDiscovered
        newDiscovered
    }
}
