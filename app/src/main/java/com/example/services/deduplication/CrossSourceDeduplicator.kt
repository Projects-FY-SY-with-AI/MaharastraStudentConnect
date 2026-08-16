package com.example.services.deduplication

import com.example.data.models.*
import java.util.UUID

/**
 * Phase 18 Advanced Cross-Source Deduplication & Provenance Merger
 */
object CrossSourceDeduplicator {

    fun normalizeString(input: String): String {
        return input.trim()
            .lowercase()
            .replace(Regex("[^a-z0-9\\s]"), "")
            .replace(Regex("\\s+"), " ")
    }

    fun computeSimilarity(str1: String, str2: String): Double {
        val s1 = normalizeString(str1)
        val s2 = normalizeString(str2)
        if (s1 == s2) return 1.0
        if (s1.isEmpty() || s2.isEmpty()) return 0.0

        val words1 = s1.split(" ").toSet()
        val words2 = s2.split(" ").toSet()

        val intersection = words1.intersect(words2).size
        val union = words1.union(words2).size

        return if (union > 0) intersection.toDouble() / union.toDouble() else 0.0
    }

    fun deduplicateAndMerge(opportunities: List<UnifiedOpportunity>): List<UnifiedOpportunity> {
        val mergedList = mutableListOf<UnifiedOpportunity>()
        val processedIds = mutableSetOf<String>()

        for (i in opportunities.indices) {
            val primary = opportunities[i]
            if (processedIds.contains(primary.id)) continue

            val matchingDuplicates = mutableListOf<UnifiedOpportunity>()
            val altSources = mutableListOf<OpportunitySourceVariant>()

            for (j in i + 1 until opportunities.size) {
                val candidate = opportunities[j]
                if (processedIds.contains(candidate.id)) continue

                val titleSim = computeSimilarity(primary.title, candidate.title)
                val orgSim = computeSimilarity(primary.source, candidate.source)
                val isSameType = primary.type == candidate.type

                val isDuplicate = (titleSim >= 0.85 && orgSim >= 0.70 && isSameType) ||
                        (primary.applicationUrl != null && primary.applicationUrl == candidate.applicationUrl)

                if (isDuplicate) {
                    matchingDuplicates.add(candidate)
                    processedIds.add(candidate.id)
                    altSources.add(
                        OpportunitySourceVariant(
                            id = UUID.randomUUID().toString(),
                            opportunityId = primary.id,
                            sourceName = candidate.source,
                            sourceType = candidate.provenance.sourceType,
                            sourceUrl = candidate.provenance.sourceUrl,
                            trustLevel = candidate.provenance.trustLevel,
                            discoveredAt = candidate.provenance.discoveredAt
                        )
                    )
                }
            }

            processedIds.add(primary.id)

            if (altSources.isNotEmpty()) {
                val enhancedMatchReasons = primary.matchReasons.toMutableList()
                enhancedMatchReasons.add("✓ Also verified on ${altSources.size} additional partner source(s): ${altSources.joinToString(", ") { it.sourceName }}")

                mergedList.add(
                    primary.copy(
                        matchReasons = enhancedMatchReasons
                    )
                )
            } else {
                mergedList.add(primary)
            }
        }

        return mergedList
    }
}
