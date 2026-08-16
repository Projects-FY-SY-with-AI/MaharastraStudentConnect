package com.example.services.organization

import com.example.data.models.*

class OpportunityDeduplicationEngine {

    fun evaluateDuplicate(
        candidate: UnifiedOpportunity,
        existingList: List<UnifiedOpportunity>
    ): OpportunityDeduplicationResult {
        // 1. Exact Canonical URL match
        val urlMatch = existingList.find {
            it.applicationUrl.trim().equals(candidate.applicationUrl.trim(), ignoreCase = true) ||
            it.provenance.sourceUrl.trim().equals(candidate.provenance.sourceUrl.trim(), ignoreCase = true)
        }
        if (urlMatch != null) {
            val preferredCanonical = selectPreferredCanonical(urlMatch, candidate)
            return OpportunityDeduplicationResult(
                state = DeduplicationState.CONFIRMED_DUPLICATE,
                canonicalOpportunityId = preferredCanonical.id,
                confidence = 1.0,
                matchingSignals = listOf("Exact Application URL Match", "Matching Domain"),
                alternativeSources = listOf(
                    OpportunitySourceVariant(
                        opportunityId = candidate.id,
                        sourceName = candidate.provenance.sourceName,
                        sourceType = candidate.provenance.sourceType,
                        sourceUrl = candidate.provenance.sourceUrl,
                        trustLevel = candidate.provenance.trustLevel
                    )
                )
            )
        }

        // 2. Organization + Title Similarity Match
        val fuzzyMatch = existingList.find { existing ->
            isOrganizationMatching(existing.source, candidate.source) &&
            calculateStringSimilarity(existing.title, candidate.title) > 0.78 &&
            (existing.location.equals(candidate.location, ignoreCase = true) || existing.district.equals(candidate.district, ignoreCase = true))
        }

        if (fuzzyMatch != null) {
            val preferredCanonical = selectPreferredCanonical(fuzzyMatch, candidate)
            return OpportunityDeduplicationResult(
                state = DeduplicationState.LIKELY_DUPLICATE,
                canonicalOpportunityId = preferredCanonical.id,
                confidence = 0.88,
                matchingSignals = listOf("Organization Match: ${fuzzyMatch.source}", "Title Similarity > 80%", "Location Match"),
                alternativeSources = listOf(
                    OpportunitySourceVariant(
                        opportunityId = candidate.id,
                        sourceName = candidate.provenance.sourceName,
                        sourceType = candidate.provenance.sourceType,
                        sourceUrl = candidate.provenance.sourceUrl,
                        trustLevel = candidate.provenance.trustLevel
                    )
                )
            )
        }

        return OpportunityDeduplicationResult(
            state = DeduplicationState.UNIQUE,
            canonicalOpportunityId = candidate.id,
            confidence = 0.0,
            matchingSignals = emptyList()
        )
    }

    /**
     * Prefer Direct Post > Official Source > Verified Partner > External Reference
     */
    private fun selectPreferredCanonical(a: UnifiedOpportunity, b: UnifiedOpportunity): UnifiedOpportunity {
        val priorityA = getTrustPriority(a.provenance.trustLevel)
        val priorityB = getTrustPriority(b.provenance.trustLevel)
        return if (priorityA >= priorityB) a else b
    }

    private fun getTrustPriority(level: OpportunityTrustLevel): Int {
        return when (level) {
            OpportunityTrustLevel.DIRECT_VERIFIED -> 100
            OpportunityTrustLevel.OFFICIAL_SOURCE -> 80
            OpportunityTrustLevel.VERIFIED_PARTNER -> 60
            OpportunityTrustLevel.PLATFORM_CURATED -> 50
            OpportunityTrustLevel.EXTERNAL_REFERENCE -> 30
            OpportunityTrustLevel.COMMUNITY_REPORTED -> 20
            OpportunityTrustLevel.UNVERIFIED -> 10
            OpportunityTrustLevel.RESTRICTED -> 0
            OpportunityTrustLevel.SUSPICIOUS -> -10
        }
    }

    private fun isOrganizationMatching(orgA: String, orgB: String): Boolean {
        val cleanA = orgA.lowercase().replace("ltd", "").replace("pvt", "").replace("inc", "").trim()
        val cleanB = orgB.lowercase().replace("ltd", "").replace("pvt", "").replace("inc", "").trim()
        return cleanA.contains(cleanB) || cleanB.contains(cleanA) || calculateStringSimilarity(cleanA, cleanB) > 0.8
    }

    private fun calculateStringSimilarity(s1: String, s2: String): Double {
        val str1 = s1.lowercase().trim()
        val str2 = s2.lowercase().trim()
        if (str1 == str2) return 1.0
        val words1 = str1.split("\\s+".toRegex()).toSet()
        val words2 = str2.split("\\s+".toRegex()).toSet()
        val intersection = words1.intersect(words2).size
        val union = words1.union(words2).size
        return if (union == 0) 0.0 else intersection.toDouble() / union.toDouble()
    }
}
