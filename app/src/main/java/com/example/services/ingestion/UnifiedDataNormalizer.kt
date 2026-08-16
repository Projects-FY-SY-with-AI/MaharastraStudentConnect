package com.example.services.ingestion

import java.security.MessageDigest

/**
 * Phase 13 Universal Data Normalization Engine
 * Normalizes varied text expressions into standardized taxonomy while strictly preserving original values.
 */
data class NormalizedFieldResult<T>(
    val originalValue: String,
    val normalizedValue: T,
    val normalizationConfidence: Int // 0 to 100
)

object UnifiedDataNormalizer {

    private val TITLE_NORMALIZATION_MAP = mapOf(
        "python developer" to "Python Software Engineer",
        "junior python developer" to "Junior Python Engineer",
        "backend developer - python" to "Python Backend Engineer",
        "intern - software engineering" to "Software Engineering Intern",
        "android developer intern" to "Android Development Intern",
        "cyber security analyst" to "Cybersecurity Analyst",
        "soc analyst l1" to "SOC Security Analyst L1",
        "react js developer" to "Frontend React Engineer",
        "tally accountant" to "Junior Accountant (Tally / GST)"
    )

    private val LOCATION_NORMALIZATION_MAP = mapOf(
        "pune city" to "Pune, Maharashtra",
        "pune, mh" to "Pune, Maharashtra",
        "hinjawadi pune" to "Hinjawadi, Pune, Maharashtra",
        "mumbai city" to "Mumbai, Maharashtra",
        "navi mumbai" to "Navi Mumbai, Maharashtra",
        "nagpur, mh" to "Nagpur, Maharashtra",
        "aurangabad" to "Chhatrapati Sambhajinagar, Maharashtra",
        "sambhajinagar" to "Chhatrapati Sambhajinagar, Maharashtra",
        "kolhapur" to "Kolhapur, Maharashtra",
        "nashik" to "Nashik, Maharashtra"
    )

    fun normalizeTitle(rawTitle: String): NormalizedFieldResult<String> {
        val cleaned = rawTitle.trim()
        val lower = cleaned.lowercase()
        val mapped = TITLE_NORMALIZATION_MAP[lower]
        return if (mapped != null) {
            NormalizedFieldResult(originalValue = cleaned, normalizedValue = mapped, normalizationConfidence = 95)
        } else {
            NormalizedFieldResult(originalValue = cleaned, normalizedValue = cleaned, normalizationConfidence = 80)
        }
    }

    fun normalizeLocation(rawLocation: String): NormalizedFieldResult<String> {
        val cleaned = rawLocation.trim()
        val lower = cleaned.lowercase()
        val mapped = LOCATION_NORMALIZATION_MAP[lower]
        return if (mapped != null) {
            NormalizedFieldResult(originalValue = cleaned, normalizedValue = mapped, normalizationConfidence = 95)
        } else {
            val withState = if (!cleaned.contains("Maharashtra", ignoreCase = true) && !cleaned.contains("Remote", ignoreCase = true)) {
                "$cleaned, Maharashtra"
            } else {
                cleaned
            }
            NormalizedFieldResult(originalValue = cleaned, normalizedValue = withState, normalizationConfidence = 85)
        }
    }

    fun normalizeStipendOrFee(raw: String): NormalizedFieldResult<String> {
        val cleaned = raw.trim()
        val digits = cleaned.filter { it.isDigit() }
        val amount = digits.toLongOrNull() ?: 0L
        val formatted = if (amount > 0) {
            if (cleaned.contains("month", ignoreCase = true) || cleaned.contains("/mo", ignoreCase = true)) {
                "₹%,d / Month".format(amount)
            } else if (cleaned.contains("year", ignoreCase = true) || cleaned.contains("/yr", ignoreCase = true)) {
                "₹%,d / Year".format(amount)
            } else {
                "₹%,d".format(amount)
            }
        } else {
            cleaned
        }
        return NormalizedFieldResult(originalValue = cleaned, normalizedValue = formatted, normalizationConfidence = 90)
    }
}

/**
 * Phase 13 Canonical Opportunity Identity Service
 * Generates unique fingerprint based on organization, normalized title, location, and canonical URL.
 */
object CanonicalOpportunityIdentityService {

    fun generateFingerprint(
        organization: String,
        normalizedTitle: String,
        location: String,
        canonicalUrl: String
    ): String {
        val rawIdentityString = listOf(
            organization.trim().lowercase(),
            normalizedTitle.trim().lowercase(),
            location.trim().lowercase(),
            canonicalUrl.trim().lowercase().removeSuffix("/")
        ).joinToString("|")

        return computeSha256(rawIdentityString)
    }

    fun computeSha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
