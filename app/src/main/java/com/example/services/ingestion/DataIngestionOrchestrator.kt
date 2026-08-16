package com.example.services.ingestion

import com.example.data.models.*
import java.util.UUID

data class IngestionResult(
    val sourceId: String,
    val sourceName: String,
    val status: String, // SUCCESS, FAILED, SKIPPED
    val recordsFetched: Int,
    val recordsUpdated: Int,
    val changeEventsGenerated: List<DataChangeEvent>,
    val errorMessage: String? = null,
    val executionTimeMs: Long
)

class DataIngestionOrchestrator {

    private val registeredConnectors = mutableMapOf<String, LegacyDataIngestionConnector>()
    private val versionStore = mutableMapOf<String, DataVersion>() // key: entityId

    init {
        // Register default connectors
        registerDefaultConnectors()
    }

    private fun registerDefaultConnectors() {
        // Default connectors pre-wired for ingestion
        val connectors = listOf(
            MahaDbtIngestionConnector(),
            UniversityNoticeIngestionConnector(),
            JobOpportunityIngestionConnector(),
            PrivateScholarshipIngestionConnector()
        )
        for (conn in connectors) {
            registeredConnectors[conn.getSourceInformation().id] = conn
        }
    }

    suspend fun runIngestionPipelineForSource(sourceId: String): IngestionResult {
        val startTime = System.currentTimeMillis()
        val connector = registeredConnectors[sourceId]
            ?: return IngestionResult(
                sourceId = sourceId,
                sourceName = "Unknown Source",
                status = "FAILED",
                recordsFetched = 0,
                recordsUpdated = 0,
                changeEventsGenerated = emptyList(),
                errorMessage = "No registered connector found for source $sourceId",
                executionTimeMs = System.currentTimeMillis() - startTime
            )

        val sourceInfo = connector.getSourceInformation()

        return try {
            // Step 1: FETCH
            val rawData = connector.fetchRawData()

            // Step 2: VALIDATE
            val isValid = connector.validate(rawData)
            if (!isValid) {
                return IngestionResult(
                    sourceId = sourceId,
                    sourceName = sourceInfo.name,
                    status = "FAILED",
                    recordsFetched = 0,
                    recordsUpdated = 0,
                    changeEventsGenerated = emptyList(),
                    errorMessage = "Payload validation failed for ${sourceInfo.name}",
                    executionTimeMs = System.currentTimeMillis() - startTime
                )
            }

            // Step 3: NORMALIZE & ATTACH PROVENANCE
            val normalizedItems = connector.normalize(rawData)

            var updatedCount = 0
            val changeEvents = mutableListOf<DataChangeEvent>()

            // Step 4: DUPLICATE & CHANGE DETECTION
            for (item in normalizedItems) {
                val existingVersion = versionStore[item.entityId]
                val changeEvent = DataChangeDetector.detectChanges(
                    sourceId = sourceId,
                    entityType = item.entityType,
                    entityId = item.entityId,
                    entityTitle = item.title,
                    previousVersion = existingVersion,
                    newRawPayload = item.rawJson,
                    newContentHash = item.contentHash,
                    isEligibilityChanged = item.rawJson.contains("income") || item.rawJson.contains("category"),
                    isDeadlineChanged = item.rawJson.contains("deadline") || item.rawJson.contains("extended")
                )

                if (changeEvent != null) {
                    changeEvents.add(changeEvent)
                    updatedCount++

                    // Step 5: DATABASE UPSERT (version store update)
                    val newVersionNum = (existingVersion?.versionNumber ?: 0) + 1
                    versionStore[item.entityId] = DataVersion(
                        entityId = item.entityId,
                        entityType = item.entityType,
                        contentHash = item.contentHash,
                        rawPayload = item.rawJson,
                        versionNumber = newVersionNum
                    )
                }
            }

            IngestionResult(
                sourceId = sourceId,
                sourceName = sourceInfo.name,
                status = "SUCCESS",
                recordsFetched = normalizedItems.size,
                recordsUpdated = updatedCount,
                changeEventsGenerated = changeEvents,
                executionTimeMs = System.currentTimeMillis() - startTime
            )

        } catch (e: Exception) {
            val failureState = connector.handleFailure(e)
            IngestionResult(
                sourceId = sourceId,
                sourceName = sourceInfo.name,
                status = "FAILED",
                recordsFetched = 0,
                recordsUpdated = 0,
                changeEventsGenerated = emptyList(),
                errorMessage = e.message ?: "Unknown ingestion exception",
                executionTimeMs = System.currentTimeMillis() - startTime
            )
        }
    }

    fun getAllRegisteredSources(): List<DataSourceRegistryEntry> {
        return registeredConnectors.values.map { it.getSourceInformation() }
    }
}

// Concrete Connector Implementations for Phase 7
class MahaDbtIngestionConnector : LegacyDataIngestionConnector {
    override fun getSourceInformation() = DataSourceRegistryCatalog.OFFICIAL_SOURCES[0]
    override suspend fun fetchRawData(query: String?) = """[{"id":"sch_1","title":"Rajarshi Chhatrapati Shahu Maharaj Tuition Fee Waiver","income_cap":800000,"category":"OBC/EWS","deadline":"2026-09-30"}]"""
    override suspend fun validate(rawData: String) = rawData.isNotBlank() && rawData.startsWith("[")
    override suspend fun normalize(rawData: String): List<NormalizedIngestionPayload> {
        val hash = DataChangeDetector.computeSha256Hash(rawData)
        return listOf(
            NormalizedIngestionPayload(
                entityId = "sch_1",
                entityType = "SCHOLARSHIP",
                title = "Rajarshi Chhatrapati Shahu Maharaj EBC Fee Waiver",
                sourceName = "MahaDBT Direct Benefit Transfer",
                sourceUrl = "https://mahadbt.maharashtra.gov.in",
                authorityLevel = AuthorityLevel.HIGH,
                verificationStatus = SourceVerificationStatus.VERIFIED,
                rawJson = rawData,
                contentHash = hash
            )
        )
    }
    override fun getFreshness() = OpportunityFreshness.RECENT
    override fun handleFailure(error: Throwable) = SourceHealthState.DEGRADED
}

class UniversityNoticeIngestionConnector : LegacyDataIngestionConnector {
    override fun getSourceInformation() = DataSourceRegistryCatalog.OFFICIAL_SOURCES[1]
    override suspend fun fetchRawData(query: String?) = """[{"id":"not_sppu_101","title":"SPPU Practical Exam Seat Allotment Schedule","deadline":"2026-08-25"}]"""
    override suspend fun validate(rawData: String) = rawData.isNotBlank()
    override suspend fun normalize(rawData: String): List<NormalizedIngestionPayload> {
        val hash = DataChangeDetector.computeSha256Hash(rawData)
        return listOf(
            NormalizedIngestionPayload(
                entityId = "not_sppu_101",
                entityType = "COLLEGE_NOTICE",
                title = "SPPU Practical Exam Seat Allotment Schedule",
                sourceName = "Savitribai Phule Pune University",
                sourceUrl = "http://www.unipune.ac.in",
                authorityLevel = AuthorityLevel.HIGH,
                verificationStatus = SourceVerificationStatus.VERIFIED,
                rawJson = rawData,
                contentHash = hash
            )
        )
    }
    override fun getFreshness() = OpportunityFreshness.LIVE
    override fun handleFailure(error: Throwable) = SourceHealthState.FAILING
}

class JobOpportunityIngestionConnector : LegacyDataIngestionConnector {
    override fun getSourceInformation() = DataSourceRegistryEntry(
        id = "src_job_pune_1",
        name = "Maharashtra Campus Tech Careers",
        organizationName = "MDC Pune",
        sourceType = SourceType.PLACEMENT_CELL,
        baseUrl = "https://jobs.maharashtra.gov.in",
        connectorType = ConnectorType.API,
        authorityLevel = AuthorityLevel.MEDIUM
    )
    override suspend fun fetchRawData(query: String?) = """[{"id":"job_101","title":"Junior Android Developer Intern","stipend":"₹15,000/mo","district":"Pune"}]"""
    override suspend fun validate(rawData: String) = rawData.contains("id")
    override suspend fun normalize(rawData: String): List<NormalizedIngestionPayload> {
        val hash = DataChangeDetector.computeSha256Hash(rawData)
        return listOf(
            NormalizedIngestionPayload(
                entityId = "job_101",
                entityType = "JOB",
                title = "Junior Android Developer Intern",
                sourceName = "Maharashtra Campus Tech Careers",
                sourceUrl = "https://jobs.maharashtra.gov.in",
                authorityLevel = AuthorityLevel.MEDIUM,
                verificationStatus = SourceVerificationStatus.VERIFIED,
                rawJson = rawData,
                contentHash = hash
            )
        )
    }
    override fun getFreshness() = OpportunityFreshness.RECENT
    override fun handleFailure(error: Throwable) = SourceHealthState.HEALTHY
}

class PrivateScholarshipIngestionConnector : LegacyDataIngestionConnector {
    override fun getSourceInformation() = DataSourceRegistryCatalog.OFFICIAL_SOURCES[3]
    override suspend fun fetchRawData(query: String?) = """[{"id":"pvt_sch_1","title":"Lila Poonawalla Foundation Girls Grant","benefit":"₹60,000/yr"}]"""
    override suspend fun validate(rawData: String) = rawData.isNotEmpty()
    override suspend fun normalize(rawData: String): List<NormalizedIngestionPayload> {
        val hash = DataChangeDetector.computeSha256Hash(rawData)
        return listOf(
            NormalizedIngestionPayload(
                entityId = "pvt_sch_1",
                entityType = "PRIVATE_GRANT",
                title = "Lila Poonawalla Foundation Girls Engineering Grant",
                sourceName = "Lila Poonawalla Foundation",
                sourceUrl = "https://www.lilapoonawallafoundation.com",
                authorityLevel = AuthorityLevel.MEDIUM,
                verificationStatus = SourceVerificationStatus.VERIFIED,
                rawJson = rawData,
                contentHash = hash
            )
        )
    }
    override fun getFreshness() = OpportunityFreshness.RECENT
    override fun handleFailure(error: Throwable) = SourceHealthState.STALE
}
