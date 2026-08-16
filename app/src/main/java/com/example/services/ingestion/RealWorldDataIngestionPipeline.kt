package com.example.services.ingestion

import com.example.data.models.*
import com.example.services.quality.DataSecuritySanitizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*

/**
 * Phase 13 Real-World Data Ingestion Pipeline
 * End-to-end data acquisition, security validation, normalization, deduplication, and indexing.
 */
class RealWorldDataIngestionPipeline {

    private val registeredConnectors = mutableMapOf<String, UnifiedDataConnector>()
    private val canonicalEntities = mutableMapOf<String, CanonicalOpportunityIdentity>()
    private val changeHistory = mutableListOf<DataChangeRecord>()

    private val _auditRuns = MutableStateFlow<List<DataIngestionAuditRun>>(emptyList())
    val auditRuns: StateFlow<List<DataIngestionAuditRun>> = _auditRuns.asStateFlow()

    init {
        registerConnectors()
    }

    private fun registerConnectors() {
        val connectors = listOf(
            MahaDbtGovernmentConnector(),
            SppuUniversityNoticeConnector(),
            PersistentCsrScholarshipConnector(),
            LilaPoonawallaTrustConnector(),
            CompanyCareerConnector(),
            EarnAndLearnDiscoveryService()
        )
        for (c in connectors) {
            registeredConnectors[c.connectorId] = c
        }
    }

    suspend fun runIngestionForConnector(connectorId: String): DataIngestionAuditRun {
        val startTime = System.currentTimeMillis()
        val connector = registeredConnectors[connectorId]
            ?: return DataIngestionAuditRun(
                connectorId = connectorId,
                sourceName = "Unknown Connector",
                startedAt = getCurrentIsoTimestamp(),
                completedAt = getCurrentIsoTimestamp(),
                status = "FAILED",
                errorMessage = "Connector not registered in registry"
            )

        val startedAt = getCurrentIsoTimestamp()
        val warnings = mutableListOf<String>()

        return try {
            // Stage 1: FETCH
            val rawResponse = connector.fetch()

            // Stage 2: VALIDATE & SECURITY CHECK
            val isValid = connector.validate(rawResponse)
            val securityReport = DataSecuritySanitizer.sanitizeText(rawResponse.rawPayload)

            if (!isValid || !securityReport.isSafe) {
                val run = DataIngestionAuditRun(
                    connectorId = connectorId,
                    sourceName = connector.sourceId,
                    startedAt = startedAt,
                    completedAt = getCurrentIsoTimestamp(),
                    status = "REJECTED_SECURITY",
                    recordsDiscovered = 1,
                    recordsAccepted = 0,
                    recordsRejected = 1,
                    dataQualityScore = 40,
                    warnings = securityReport.flagsRaised,
                    errorMessage = "Payload rejected by security sanitizer: ${securityReport.flagsRaised.joinToString("; ")}",
                    executionTimeMs = System.currentTimeMillis() - startTime
                )
                recordAuditRun(run)
                return run
            }

            // Stage 3: NORMALIZE
            val normalizedList = connector.normalize(rawResponse)
            var acceptedCount = 0
            var duplicateCount = 0

            // Stage 4: CANONICALIZE & DEDUPLICATE
            for (norm in normalizedList) {
                val normTitleResult = UnifiedDataNormalizer.normalizeTitle(norm.title)
                val normLocationResult = UnifiedDataNormalizer.normalizeLocation("Maharashtra")
                val fingerprint = CanonicalOpportunityIdentityService.generateFingerprint(
                    organization = norm.sourceName,
                    normalizedTitle = normTitleResult.normalizedValue,
                    location = normLocationResult.normalizedValue,
                    canonicalUrl = norm.sourceUrl
                )

                val dedupEval = CrossSourceDeduplicationEngine.evaluate(
                    incomingFingerprint = fingerprint,
                    incomingOrg = norm.sourceName,
                    incomingTitle = norm.title,
                    incomingUrl = norm.sourceUrl,
                    existingEntities = canonicalEntities.values.toList()
                )

                if (dedupEval.matchLevel == DuplicateMatchLevel.EXACT_DUPLICATE) {
                    duplicateCount++
                    warnings.add("Exact duplicate detected for '${norm.title}'; merged into canonical ID ${dedupEval.canonicalId}")
                } else {
                    acceptedCount++
                    val canonicalId = dedupEval.canonicalId
                    val newEntity = CanonicalOpportunityIdentity(
                        canonicalId = canonicalId,
                        entityType = norm.entityType,
                        normalizedTitle = normTitleResult.normalizedValue,
                        organizationName = norm.sourceName,
                        location = normLocationResult.normalizedValue,
                        canonicalApplicationUrl = norm.sourceUrl,
                        fingerprintSha256 = fingerprint,
                        primarySourceId = connector.sourceId,
                        primaryAuthority = norm.authorityLevel,
                        primaryVerification = norm.verificationStatus,
                        firstDiscoveredAt = startedAt,
                        lastVerifiedAt = startedAt,
                        freshness = DataFreshnessState.LIVE,
                        isActive = true
                    )
                    canonicalEntities[canonicalId] = newEntity
                }
            }

            val run = DataIngestionAuditRun(
                connectorId = connectorId,
                sourceName = connector.sourceId,
                startedAt = startedAt,
                completedAt = getCurrentIsoTimestamp(),
                status = "SUCCESS",
                recordsDiscovered = normalizedList.size,
                recordsAccepted = acceptedCount,
                recordsRejected = 0,
                duplicatesDetected = duplicateCount,
                executionTimeMs = System.currentTimeMillis() - startTime,
                dataQualityScore = if (duplicateCount > 0) 92 else 98,
                warnings = warnings
            )
            recordAuditRun(run)
            run

        } catch (e: Exception) {
            val run = DataIngestionAuditRun(
                connectorId = connectorId,
                sourceName = connector.sourceId,
                startedAt = startedAt,
                completedAt = getCurrentIsoTimestamp(),
                status = "FAILED",
                recordsDiscovered = 0,
                recordsAccepted = 0,
                recordsRejected = 0,
                errorMessage = e.message ?: "Ingestion runtime exception",
                executionTimeMs = System.currentTimeMillis() - startTime
            )
            recordAuditRun(run)
            run
        }
    }

    suspend fun runAllConnectors(): List<DataIngestionAuditRun> {
        val results = mutableListOf<DataIngestionAuditRun>()
        for (connectorId in registeredConnectors.keys) {
            results.add(runIngestionForConnector(connectorId))
        }
        return results
    }

    private fun recordAuditRun(run: DataIngestionAuditRun) {
        val current = _auditRuns.value.toMutableList()
        current.add(0, run)
        if (current.size > 50) current.removeAt(current.size - 1)
        _auditRuns.value = current
    }

    fun getRegisteredConnectors(): List<UnifiedDataConnector> = registeredConnectors.values.toList()

    private fun getCurrentIsoTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return sdf.format(Date())
    }
}
