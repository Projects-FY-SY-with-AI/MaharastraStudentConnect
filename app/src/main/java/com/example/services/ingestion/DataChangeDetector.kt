package com.example.services.ingestion

import java.security.MessageDigest

enum class DataChangeType {
    CREATED,
    UPDATED,
    DEADLINE_CHANGED,
    ELIGIBILITY_CHANGED,
    STATUS_CHANGED,
    SOURCE_UNAVAILABLE,
    SOURCE_RECOVERED,
    REMOVED
}

data class DataVersion(
    val entityId: String,
    val entityType: String,
    val contentHash: String,
    val rawPayload: String,
    val versionNumber: Int = 1,
    val timestamp: String = "2026-08-13 08:30:00"
)

data class DataChangeEvent(
    val eventId: String = java.util.UUID.randomUUID().toString(),
    val sourceId: String,
    val entityType: String,
    val entityId: String,
    val entityTitle: String,
    val changeType: DataChangeType,
    val previousHash: String?,
    val newHash: String,
    val summaryDescription: String,
    val detectedAt: String = "2026-08-13 08:30:00"
)

object DataChangeDetector {

    /**
     * Computes SHA-256 hash of a normalized content string
     */
    fun computeSha256Hash(normalizedContent: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(normalizedContent.trim().lowercase().toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * Compares previous version hash with new ingestion hash
     */
    fun detectChanges(
        sourceId: String,
        entityType: String,
        entityId: String,
        entityTitle: String,
        previousVersion: DataVersion?,
        newRawPayload: String,
        newContentHash: String,
        isDeadlineChanged: Boolean = false,
        isEligibilityChanged: Boolean = false
    ): DataChangeEvent? {
        if (previousVersion == null) {
            return DataChangeEvent(
                sourceId = sourceId,
                entityType = entityType,
                entityId = entityId,
                entityTitle = entityTitle,
                changeType = DataChangeType.CREATED,
                previousHash = null,
                newHash = newContentHash,
                summaryDescription = "New $entityType published: $entityTitle"
            )
        }

        if (previousVersion.contentHash == newContentHash) {
            // No content change detected
            return null
        }

        val changeType = when {
            isDeadlineChanged -> DataChangeType.DEADLINE_CHANGED
            isEligibilityChanged -> DataChangeType.ELIGIBILITY_CHANGED
            else -> DataChangeType.UPDATED
        }

        val summary = when (changeType) {
            DataChangeType.DEADLINE_CHANGED -> "Application deadline updated for $entityTitle"
            DataChangeType.ELIGIBILITY_CHANGED -> "Eligibility criteria or income caps revised for $entityTitle"
            else -> "Updated details detected for $entityTitle"
        }

        return DataChangeEvent(
            sourceId = sourceId,
            entityType = entityType,
            entityId = entityId,
            entityTitle = entityTitle,
            changeType = changeType,
            previousHash = previousVersion.contentHash,
            newHash = newContentHash,
            summaryDescription = summary
        )
    }
}
