package com.example.services.search

import com.example.data.models.*

/**
 * Phase 13 Search Ranking Engine
 * Ranks results based on text relevance, source authority, freshness, verification status, and student context.
 */
object SearchRankingEngine {

    fun rank(
        query: String,
        parsedIntent: ParsedSearchIntent,
        rawResults: List<UnifiedSearchResult>,
        studentProfile: StudentProfile
    ): List<UnifiedSearchResult> {
        val q = query.trim().lowercase()

        return rawResults.map { result ->
            var score = 50 // Base score

            // 1. Text Relevance (0 - 30 pts)
            val titleLower = result.title.lowercase()
            val descLower = result.description.lowercase()
            val subLower = result.subtitle.lowercase()

            if (titleLower.contains(q)) score += 30
            else if (descLower.contains(q) || subLower.contains(q)) score += 15

            // Exact keyword match on extracted skills
            for (sk in parsedIntent.extractedSkills) {
                if (titleLower.contains(sk.lowercase()) || descLower.contains(sk.lowercase())) {
                    score += 10
                }
            }

            // 2. Source Authority (0 - 20 pts)
            if (result.sourceName.contains("MahaDBT", ignoreCase = true) || result.sourceName.contains("SPPU", ignoreCase = true) || result.sourceName.contains("DTE", ignoreCase = true)) {
                score += 20
            } else if (result.verificationStatus == SourceVerificationStatus.VERIFIED) {
                score += 15
            }

            // 3. Freshness (0 - 10 pts)
            if (result.freshness == OpportunityFreshness.LIVE) score += 10
            else if (result.freshness == OpportunityFreshness.RECENT) score += 5

            // 4. Student Location & Course Fit (0 - 15 pts)
            if (result.location.contains(studentProfile.district, ignoreCase = true)) score += 15
            if (result.description.contains(studentProfile.currentCourse, ignoreCase = true)) score += 10

            val boundedMatchPercent = score.coerceIn(60, 99)
            result.copy(matchPercentage = boundedMatchPercent)
        }.sortedByDescending { it.matchPercentage }
    }
}
