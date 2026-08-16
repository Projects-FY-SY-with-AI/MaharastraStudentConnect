package com.example.services.organization

import com.example.data.models.*

class OpportunityRiskEngine {

    private val suspiciousFeeKeywords = listOf(
        "processing fee", "registration fee", "training fee", "security deposit",
        "laptop deposit", "pay to apply", "application charges", "refundable deposit",
        "pay upfront", "buy study material"
    )

    private val unrealisticSalaryKeywords = listOf(
        "1 lakh per day", "50000 per hour", "earn 10000 daily from home",
        "100% placement without interview", "guaranteed visa and job"
    )

    private val freeEmailDomains = listOf(
        "@gmail.com", "@yahoo.com", "@hotmail.com", "@rediffmail.com", "@outlook.com"
    )

    fun evaluateRisk(
        title: String,
        description: String,
        organizationName: String,
        contactEmail: String?,
        applicationUrl: String,
        isDirectVerified: Boolean,
        opportunityId: String = "opp_eval"
    ): OpportunityRiskAssessment {
        val signals = mutableListOf<RiskSignal>()
        var riskScore = 0

        val textToScan = (title + " " + description).lowercase()

        // 1. Fee Demand Signal
        for (keyword in suspiciousFeeKeywords) {
            if (textToScan.contains(keyword)) {
                signals.add(
                    RiskSignal(
                        type = RiskSignalType.PAYMENT_DEMAND,
                        description = "Mentions payment requirement: '$keyword'. Legitimate opportunities never charge applicants.",
                        severity = 9
                    )
                )
                riskScore += 45
                break
            }
        }

        // 2. Unrealistic Compensation
        for (keyword in unrealisticSalaryKeywords) {
            if (textToScan.contains(keyword)) {
                signals.add(
                    RiskSignal(
                        type = RiskSignalType.UNREALISTIC_SALARY,
                        description = "Contains unrealistic income claims: '$keyword'.",
                        severity = 7
                    )
                )
                riskScore += 30
                break
            }
        }

        // 3. Free email used for enterprise hiring without verification
        if (!isDirectVerified && contactEmail != null) {
            if (freeEmailDomains.any { contactEmail.lowercase().endsWith(it) } &&
                (organizationName.contains("TCS", ignoreCase = true) || organizationName.contains("Infosys", ignoreCase = true) || organizationName.contains("Persistent", ignoreCase = true))) {
                signals.add(
                    RiskSignal(
                        type = RiskSignalType.SUSPICIOUS_EMAIL,
                        description = "Enterprise name claims to hire from a public email address ($contactEmail).",
                        severity = 8
                    )
                )
                riskScore += 35
            }
        }

        // 4. Domain check
        if (applicationUrl.contains("bit.ly") || applicationUrl.contains("tinyurl.com") || applicationUrl.contains("t.me/")) {
            signals.add(
                RiskSignal(
                    type = RiskSignalType.DOMAIN_MISMATCH,
                    description = "Uses a shortener or chat invite link instead of an official institutional domain.",
                    severity = 6
                )
            )
            riskScore += 20
        }

        // Compute Risk Level
        val riskLevel = when {
            riskScore >= 60 -> OpportunityRiskLevel.RESTRICTED
            riskScore >= 40 -> OpportunityRiskLevel.HIGH_RISK
            riskScore >= 20 -> OpportunityRiskLevel.CAUTION
            riskScore > 0 -> OpportunityRiskLevel.LOW_RISK
            else -> OpportunityRiskLevel.SAFE
        }

        val explanation = when (riskLevel) {
            OpportunityRiskLevel.SAFE -> "Clean listing. No fees or suspicious domains detected."
            OpportunityRiskLevel.LOW_RISK -> "Minor remarks, verify details before submitting sensitive documents."
            OpportunityRiskLevel.CAUTION -> "Caution advised: contains unverified signals. Never pay any fee."
            OpportunityRiskLevel.HIGH_RISK -> "High risk of fraudulent terms. Under moderation review."
            OpportunityRiskLevel.RESTRICTED -> "Restricted listing: violations detected."
        }

        return OpportunityRiskAssessment(
            opportunityId = opportunityId,
            riskLevel = riskLevel,
            riskScore = riskScore.coerceIn(0, 100),
            signals = signals,
            scamConfidenceScore = (riskScore / 100.0).coerceIn(0.0, 1.0),
            requiresHumanReview = riskScore >= 25,
            explanation = explanation
        )
    }
}
