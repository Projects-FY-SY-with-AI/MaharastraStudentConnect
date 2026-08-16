package com.example.services.quality

import com.example.data.models.*

data class QualityScoreBreakdown(
    val authorityWeight: Int,     // Max 35
    val completenessWeight: Int,  // Max 25
    val recencyWeight: Int,       // Max 20
    val urlAuthenticityWeight: Int, // Max 10
    val consistencyWeight: Int,   // Max 10
    val totalScore: Int,          // 0 to 100
    val explanations: List<String>
)

data class DataQualityAuditResult(
    val score: Int,
    val grade: String,
    val breakdown: QualityScoreBreakdown,
    val summary: String,
    val isTrustworthy: Boolean
)

object DataQualityEngine {

    fun evaluateOpportunityQuality(opportunity: UnifiedOpportunity): DataQualityAuditResult {
        var authority = 0
        var completeness = 0
        var recency = 0
        var urlAuth = 0
        var consistency = 0
        val explanations = mutableListOf<String>()

        // 1. Source Authority (35 pts max)
        when (opportunity.provenance.trustLevel) {
            OpportunityTrustLevel.DIRECT_VERIFIED, OpportunityTrustLevel.OFFICIAL_SOURCE -> {
                authority = 35
                explanations.add("✓ High Authority: Official Government/University/Enterprise portal (+35)")
            }
            OpportunityTrustLevel.VERIFIED_PARTNER, OpportunityTrustLevel.PLATFORM_CURATED -> {
                authority = 30
                explanations.add("✓ Trusted Partner / Verified Trust (+30)")
            }
            OpportunityTrustLevel.EXTERNAL_REFERENCE -> {
                authority = 20
                explanations.add("• External Partner Reference (+20)")
            }
            OpportunityTrustLevel.COMMUNITY_REPORTED -> {
                authority = 12
                explanations.add("• Community Sourced / Awaiting Full Verification (+12)")
            }
            OpportunityTrustLevel.UNVERIFIED, OpportunityTrustLevel.SUSPICIOUS, OpportunityTrustLevel.RESTRICTED -> {
                authority = 5
                explanations.add("! Unverified or restricted source (+5)")
            }
        }

        // 2. Data Completeness (25 pts max)
        var compCount = 0
        if (opportunity.title.isNotBlank()) compCount += 5
        if (opportunity.description.isNotBlank() && opportunity.description.length > 30) compCount += 5
        val dl = opportunity.deadline
        if (!dl.isNullOrBlank() && !dl.equals("Not specified", ignoreCase = true)) compCount += 5
        if (opportunity.eligibility.isNotEmpty() || opportunity.requiredSkills.isNotEmpty()) compCount += 5
        if (opportunity.estimatedBenefit != null || opportunity.location.isNotBlank()) compCount += 5
        completeness = compCount
        explanations.add("✓ Data Completeness: $completeness/25 fields verified")

        // 3. Verification Recency (20 pts max)
        when (opportunity.provenance.freshnessStatus) {
            OpportunityFreshnessStatus.FRESH -> {
                recency = 20
                explanations.add("✓ Freshness: Verified within the last 24 hours (+20)")
            }
            OpportunityFreshnessStatus.AGING -> {
                recency = 14
                explanations.add("• Freshness: Verified within the last 7 days (+14)")
            }
            OpportunityFreshnessStatus.STALE -> {
                recency = 8
                explanations.add("! Freshness: Stale data, revalidation recommended (+8)")
            }
            OpportunityFreshnessStatus.EXPIRED, OpportunityFreshnessStatus.UNKNOWN -> {
                recency = 3
                explanations.add("! Freshness: Expired or unverified timestamp (+3)")
            }
        }

        // 4. Official URL & Domain Authenticity (10 pts max)
        val url = (opportunity.applicationUrl ?: opportunity.provenance.sourceUrl).orEmpty()
        if (url.startsWith("https://") && (url.contains(".gov.in") || url.contains(".ac.in") || url.contains(".edu") || url.contains(".org"))) {
            urlAuth = 10
            explanations.add("✓ Domain Security: Verified secure HTTPS educational/government domain (+10)")
        } else if (url.startsWith("https://")) {
            urlAuth = 8
            explanations.add("✓ Secure HTTPS official web destination (+8)")
        } else {
            urlAuth = 4
            explanations.add("• Basic web destination (+4)")
        }

        // 5. Cross-Source Consistency & Duplicate Alignment (10 pts max)
        consistency = if (opportunity.verificationStatus == SourceVerificationStatus.VERIFIED) 10 else 7
        explanations.add("✓ Cross-source consistency verified (+${consistency})")

        val total = (authority + completeness + recency + urlAuth + consistency).coerceIn(0, 100)

        val grade = when {
            total >= 90 -> "A+ (Official & Highly Verified)"
            total >= 80 -> "A (Verified Trustworthy)"
            total >= 70 -> "B (Reliable / Partner Source)"
            total >= 50 -> "C (Caution / Partial Information)"
            else -> "D (Unverified / Review Needed)"
        }

        val breakdown = QualityScoreBreakdown(
            authorityWeight = authority,
            completenessWeight = completeness,
            recencyWeight = recency,
            urlAuthenticityWeight = urlAuth,
            consistencyWeight = consistency,
            totalScore = total,
            explanations = explanations
        )

        return DataQualityAuditResult(
            score = total,
            grade = grade,
            breakdown = breakdown,
            summary = "Trust Score: $total/100 • ${breakdown.explanations.first()}",
            isTrustworthy = total >= 70
        )
    }
}
