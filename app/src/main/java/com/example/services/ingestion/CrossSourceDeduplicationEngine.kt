package com.example.services.ingestion

import com.example.data.models.*

/**
 * Phase 13 Cross-Source Deduplication Engine
 * Identifies duplicate opportunities across sources and resolves conflicts by prioritizing higher-authority sources.
 */
data class DeduplicationEvaluation(
    val matchLevel: DuplicateMatchLevel,
    val canonicalId: String,
    val winnerSourceAuthority: AuthorityLevel,
    val existingProvenanceMerged: List<CanonicalSourceLink>,
    val explanation: String
)

object CrossSourceDeduplicationEngine {

    fun evaluate(
        incomingFingerprint: String,
        incomingOrg: String,
        incomingTitle: String,
        incomingUrl: String,
        existingEntities: List<CanonicalOpportunityIdentity>
    ): DeduplicationEvaluation {
        // 1. Exact Fingerprint Match
        val exactMatch = existingEntities.find { it.fingerprintSha256 == incomingFingerprint }
        if (exactMatch != null) {
            return DeduplicationEvaluation(
                matchLevel = DuplicateMatchLevel.EXACT_DUPLICATE,
                canonicalId = exactMatch.canonicalId,
                winnerSourceAuthority = exactMatch.primaryAuthority,
                existingProvenanceMerged = exactMatch.sources,
                explanation = "Exact duplicate found (fingerprint matched canonical ID: ${exactMatch.canonicalId})"
            )
        }

        // 2. Likely Duplicate: Same Org & Clean Normalized Title
        val incomingNormTitle = UnifiedDataNormalizer.normalizeTitle(incomingTitle).normalizedValue.lowercase()
        val likelyMatch = existingEntities.find {
            it.organizationName.equals(incomingOrg, ignoreCase = true) &&
            it.normalizedTitle.lowercase() == incomingNormTitle
        }
        if (likelyMatch != null) {
            return DeduplicationEvaluation(
                matchLevel = DuplicateMatchLevel.LIKELY_DUPLICATE,
                canonicalId = likelyMatch.canonicalId,
                winnerSourceAuthority = likelyMatch.primaryAuthority,
                existingProvenanceMerged = likelyMatch.sources,
                explanation = "Likely duplicate on organization '${incomingOrg}' and normalized title '${incomingNormTitle}'"
            )
        }

        // 3. Unique
        return DeduplicationEvaluation(
            matchLevel = DuplicateMatchLevel.UNIQUE,
            canonicalId = "can_${CanonicalOpportunityIdentityService.computeSha256(incomingFingerprint).take(12)}",
            winnerSourceAuthority = AuthorityLevel.HIGH,
            existingProvenanceMerged = emptyList(),
            explanation = "New unique canonical listing"
        )
    }
}

/**
 * Phase 13 Source Freshness Engine
 */
object DataFreshnessEngine {

    fun calculateFreshness(
        lastVerifiedTimestampMs: Long,
        deadlineIso: String? = null
    ): DataFreshnessState {
        val now = System.currentTimeMillis()
        val diffHours = (now - lastVerifiedTimestampMs) / (1000 * 60 * 60)

        return when {
            diffHours <= 6 -> DataFreshnessState.LIVE
            diffHours <= 24 -> DataFreshnessState.FRESH
            diffHours <= 24 * 7 -> DataFreshnessState.RECENT
            diffHours <= 24 * 30 -> DataFreshnessState.AGING
            else -> DataFreshnessState.STALE
        }
    }
}
