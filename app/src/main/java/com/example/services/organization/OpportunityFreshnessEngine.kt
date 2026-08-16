package com.example.services.organization

import com.example.data.models.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OpportunityFreshnessEngine {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)

    fun evaluateFreshness(
        lastVerifiedAt: Long,
        deadlineStr: String?,
        connectorHealthy: Boolean
    ): Pair<OpportunityFreshnessStatus, String> {
        val now = System.currentTimeMillis()

        // 1. Check deadline if present
        if (!deadlineStr.isNullOrBlank()) {
            try {
                val deadlineDate = dateFormat.parse(deadlineStr.trim())
                if (deadlineDate != null && deadlineDate.before(Date(now))) {
                    return OpportunityFreshnessStatus.EXPIRED to "Application deadline ($deadlineStr) has passed."
                }
            } catch (e: Exception) {
                // Ignore parse failure, proceed to time difference check
            }
        }

        val hoursElapsed = (now - lastVerifiedAt) / (1000 * 60 * 60)

        return when {
            !connectorHealthy -> OpportunityFreshnessStatus.STALE to "Connector is degraded. Requires manual sync."
            hoursElapsed <= 24 -> OpportunityFreshnessStatus.FRESH to "Verified live ${hoursElapsed.coerceAtLeast(1)}h ago."
            hoursElapsed <= 72 -> OpportunityFreshnessStatus.AGING to "Last verified ${hoursElapsed / 24} days ago."
            hoursElapsed <= 168 -> OpportunityFreshnessStatus.STALE to "Verified over a week ago. Revalidation queued."
            else -> OpportunityFreshnessStatus.EXPIRED to "Listing expired or source feed removed."
        }
    }
}
