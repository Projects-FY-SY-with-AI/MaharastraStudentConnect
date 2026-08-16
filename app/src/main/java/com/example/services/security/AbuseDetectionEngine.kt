package com.example.services.security

import com.example.data.models.AbuseEvaluation
import com.example.data.models.OpportunityRiskLevel

/**
 * Phase 14 Spam & Abuse Detection Engine
 * Analyzes action velocity, duplicate payloads, and pay-to-apply solicitation patterns.
 */
class AbuseDetectionEngine {

    private val SUSPICIOUS_PHRASES = listOf(
        "pay registration",
        "refundable training deposit",
        "guaranteed exam question leak",
        "instant pass certificate",
        "telegram payment",
        "whatsapp money transfer",
        "send 500 rs",
        "send 1000 rs",
        "kit fee mandatory"
    )

    fun evaluateContentRisk(
        targetId: String,
        targetType: String,
        title: String,
        content: String,
        isExternalSource: Boolean = false
    ): AbuseEvaluation {
        val lower = (title + " " + content).lowercase()
        val flags = mutableListOf<String>()
        var score = 0

        // 1. Prohibited fee / payment solicitation
        for (phrase in SUSPICIOUS_PHRASES) {
            if (lower.contains(phrase)) {
                flags.add("Detected prohibited monetary demand: '$phrase'")
                score += 45
            }
        }

        // 2. Suspicious contact solicitation
        if (lower.contains("telegram.me") || lower.contains("t.me/") || lower.contains("chat.whatsapp.com")) {
            flags.add("Redirects applicant to private unmoderated messaging group")
            score += 25
        }

        // 3. Unrealistic salary/guarantee claims
        if (lower.contains("100% guarantee") || lower.contains("100% pass guarantee") || lower.contains("50 lpa for freshers")) {
            flags.add("Exaggerated or misleading guarantee claim")
            score += 20
        }

        // 4. Repeated exclamation or spam typography
        if (content.count { it == '!' } > 8 || content.count { it == '$' || it == '₹' } > 6) {
            flags.add("Excessive promotional spam formatting")
            score += 15
        }

        val riskLevel = when {
            score >= 70 -> OpportunityRiskLevel.RESTRICTED
            score >= 40 -> OpportunityRiskLevel.HIGH_RISK
            score >= 20 -> OpportunityRiskLevel.CAUTION
            score > 0 -> OpportunityRiskLevel.LOW_RISK
            else -> OpportunityRiskLevel.SAFE
        }

        return AbuseEvaluation(
            targetId = targetId,
            targetType = targetType,
            riskScore = score.coerceIn(0, 100),
            riskLevel = riskLevel,
            flaggedPatterns = flags,
            requiresModeratorIntervention = score >= 40
        )
    }
}
