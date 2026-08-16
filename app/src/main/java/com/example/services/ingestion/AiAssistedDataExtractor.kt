package com.example.services.ingestion

import com.example.data.models.SourceVerificationStatus

/**
 * Phase 13 AI-Assisted Data Extractor with Strict Human-Safe Boundaries
 * Extracts structured parameters (deadlines, stipends, eligibility) without inventing or hallucinating facts.
 */
data class ExtractedFieldStatus<T>(
    val value: T?,
    val confidence: Int, // 0 to 100
    val requiresHumanVerification: Boolean,
    val sourceContextSnippet: String
)

object AiAssistedDataExtractor {

    private val DEADLINE_REGEX = Regex("(?i)(?:deadline|last date|apply before|closing on)[:\\s]+([0-9]{1,2}[\\s\\-/.][A-Za-z0-9]{3,9}[\\s\\-/.][0-9]{2,4}|[0-9]{4}-[0-9]{2}-[0-9]{2})")
    private val STIPEND_REGEX = Regex("(?i)(?:stipend|salary|remuneration|grant)[:\\s]+(₹?[\\s]?[0-9,]+(?:[\\s]?/[\\s]?(?:mo|month|year|yr|pm))?)")
    private val INCOME_CAP_REGEX = Regex("(?i)(?:income limit|annual income less than|family income cap)[:\\s]+(₹?[\\s]?[0-9,]+(?:[\\s]?lakh)?)")

    fun extractDeadline(text: String): ExtractedFieldStatus<String> {
        val match = DEADLINE_REGEX.find(text)
        return if (match != null) {
            val rawDate = match.groupValues[1].trim()
            ExtractedFieldStatus(
                value = rawDate,
                confidence = 90,
                requiresHumanVerification = false,
                sourceContextSnippet = match.value
            )
        } else {
            ExtractedFieldStatus(
                value = null,
                confidence = 0,
                requiresHumanVerification = true,
                sourceContextSnippet = "No explicit deadline detected; verify on official source"
            )
        }
    }

    fun extractStipendOrBenefit(text: String): ExtractedFieldStatus<String> {
        val match = STIPEND_REGEX.find(text)
        return if (match != null) {
            ExtractedFieldStatus(
                value = match.groupValues[1].trim(),
                confidence = 88,
                requiresHumanVerification = false,
                sourceContextSnippet = match.value
            )
        } else {
            ExtractedFieldStatus(
                value = "Unspecified / Performance Based",
                confidence = 60,
                requiresHumanVerification = true,
                sourceContextSnippet = "Stipend amount not stated explicitly"
            )
        }
    }
}

/**
 * Phase 13 Multi-Factor Data Verification Pipeline
 */
object DataVerificationPipeline {

    fun determineVerificationStatus(
        isOfficialGovernmentDomain: Boolean,
        isVerifiedUniversity: Boolean,
        isVerifiedPartnerSigned: Boolean,
        isDirectPublisherPledgeSigned: Boolean,
        historicalAccuracyScore: Int,
        userReportCount: Int
    ): SourceVerificationStatus {
        if (userReportCount >= 5) {
            return SourceVerificationStatus.FLAGGED
        }

        return when {
            isOfficialGovernmentDomain || isVerifiedUniversity -> SourceVerificationStatus.VERIFIED
            isVerifiedPartnerSigned || isDirectPublisherPledgeSigned -> SourceVerificationStatus.VERIFIED
            historicalAccuracyScore >= 80 -> SourceVerificationStatus.VERIFIED
            historicalAccuracyScore >= 60 -> SourceVerificationStatus.PARTIALLY_VERIFIED
            else -> SourceVerificationStatus.UNVERIFIED
        }
    }
}
