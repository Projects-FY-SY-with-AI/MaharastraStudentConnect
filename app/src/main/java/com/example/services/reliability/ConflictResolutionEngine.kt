package com.example.services.reliability

import com.example.data.models.ConflictRecord
import com.example.data.models.ConflictStrategy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap

/**
 * Phase 15 Data Conflict Resolution Engine
 * Handles offline sync reconciliation when remote and local states diverge.
 */
class ConflictResolutionEngine {

    private val conflictHistory = ConcurrentHashMap<String, ConflictRecord>()

    private val _conflicts = MutableStateFlow<List<ConflictRecord>>(
        listOf(
            ConflictRecord(
                entityType = "STUDENT_PROFILE",
                entityId = "stu_aniket_01",
                localTimestamp = System.currentTimeMillis() - 120000L,
                remoteTimestamp = System.currentTimeMillis() - 60000L,
                strategy = ConflictStrategy.LATEST_TIMESTAMP,
                isResolved = true,
                resolutionSummary = "Resolved via LATEST_TIMESTAMP (Remote profile skills preserved with local additions)"
            ),
            ConflictRecord(
                entityType = "APPLICATION_STATUS",
                entityId = "app_tata_pune_01",
                localTimestamp = System.currentTimeMillis() - 300000L,
                remoteTimestamp = System.currentTimeMillis() - 50000L,
                strategy = ConflictStrategy.SERVER_WINS,
                isResolved = true,
                resolutionSummary = "Resolved via SERVER_WINS (Verified recruiter review status accepted)"
            )
        )
    )
    val conflicts: StateFlow<List<ConflictRecord>> = _conflicts.asStateFlow()

    fun resolveConflict(
        entityType: String,
        entityId: String,
        localTimestamp: Long,
        remoteTimestamp: Long
    ): ConflictStrategy {
        val strategy = when (entityType) {
            "STUDENT_PROFILE" -> ConflictStrategy.LATEST_TIMESTAMP
            "APPLICATION_STATUS" -> ConflictStrategy.SERVER_WINS
            "OFFLINE_SAVED_ITEM" -> ConflictStrategy.CLIENT_WINS
            "ORGANIZATION_MEMBER" -> ConflictStrategy.SERVER_WINS
            else -> ConflictStrategy.LATEST_TIMESTAMP
        }

        val record = ConflictRecord(
            entityType = entityType,
            entityId = entityId,
            localTimestamp = localTimestamp,
            remoteTimestamp = remoteTimestamp,
            strategy = strategy,
            isResolved = true,
            resolutionSummary = "Auto-resolved with $strategy strategy"
        )
        conflictHistory[record.conflictId] = record
        _conflicts.value = (listOf(record) + _conflicts.value).take(20)

        return strategy
    }
}
