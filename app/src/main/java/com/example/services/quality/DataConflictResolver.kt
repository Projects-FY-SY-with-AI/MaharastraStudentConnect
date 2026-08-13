package com.example.services.quality

import com.example.data.models.AuthorityLevel
import com.example.data.models.DataSourceRegistryEntry
import java.util.UUID

data class DataConflictRecord(
    val id: String = UUID.randomUUID().toString(),
    val entityType: String,
    val entityId: String,
    val fieldName: String,
    val primarySource: DataSourceRegistryEntry,
    val primaryValue: String,
    val secondarySource: DataSourceRegistryEntry,
    val secondaryValue: String,
    val resolvedValue: String,
    val resolutionReason: String,
    val detectedAt: String = "2026-08-13 08:30 AM"
)

enum class IssueReportCategory {
    WRONG_DEADLINE,
    WRONG_ELIGIBILITY,
    OPPORTUNITY_CLOSED,
    DUPLICATE,
    SCAM,
    WRONG_LOCATION,
    OTHER
}

enum class IssueReportStatus {
    OPEN,
    UNDER_REVIEW,
    RESOLVED,
    DISMISSED
}

data class DataIssueReport(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String,
    val entityType: String, // SCHOLARSHIP, JOB, NOTICE, COLLEGE
    val entityId: String,
    val entityTitle: String,
    val reportCategory: IssueReportCategory,
    val detailsText: String,
    val status: IssueReportStatus = IssueReportStatus.OPEN,
    val createdAt: String = "2026-08-13 08:35 AM"
)

object DataConflictResolver {

    private val conflictLog = mutableListOf<DataConflictRecord>()

    /**
     * Resolves field conflicts based on Source Authority Hierarchy
     */
    fun resolveConflict(
        entityType: String,
        entityId: String,
        fieldName: String,
        sourceA: DataSourceRegistryEntry,
        valueA: String,
        sourceB: DataSourceRegistryEntry,
        valueB: String
    ): String {
        if (valueA == valueB) return valueA

        // Rank comparison (lower rank integer = higher authority)
        val rankA = sourceA.authorityLevel.rank
        val rankB = sourceB.authorityLevel.rank

        val (winnerSource, winnerValue, loserSource, loserValue) = if (rankA <= rankB) {
            Tuple4(sourceA, valueA, sourceB, valueB)
        } else {
            Tuple4(sourceB, valueB, sourceA, valueA)
        }

        val reason = "${winnerSource.name} has higher authority rank (${winnerSource.authorityLevel.name}) than ${loserSource.name} (${loserSource.authorityLevel.name})."

        conflictLog.add(
            DataConflictRecord(
                entityType = entityType,
                entityId = entityId,
                fieldName = fieldName,
                primarySource = winnerSource,
                primaryValue = winnerValue,
                secondarySource = loserSource,
                secondaryValue = loserValue,
                resolvedValue = winnerValue,
                resolutionReason = reason
            )
        )

        return winnerValue
    }

    fun getLoggedConflicts(): List<DataConflictRecord> = conflictLog
}

private data class Tuple4<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
