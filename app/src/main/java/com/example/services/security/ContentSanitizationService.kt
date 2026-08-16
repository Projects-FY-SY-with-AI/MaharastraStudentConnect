package com.example.services.security

/**
 * Phase 14 Content Sanitization Service
 * Sanitizes user-generated or externally scraped text to prevent HTML injection,
 * malicious deep link intents, and zero-width / unicode deception.
 */
object ContentSanitizationService {

    private val HTML_TAG_REGEX = Regex("<[^>]*>")
    private val SCRIPT_OR_EVENT_REGEX = Regex("(?i)(javascript:|vbscript:|data:text/html|onload=|onerror=|onclick=|<script|<iframe|<object|<embed)")
    private val UNICODE_BIDI_OVERRIDE_REGEX = Regex("[\u202A-\u202E\u2066-\u2069]")
    private val ZERO_WIDTH_REGEX = Regex("[\u200B\u200C\u200D\uFEFF]")

    data class SanitizedOutput(
        val cleanText: String,
        val wasModified: Boolean,
        val flags: List<String>
    )

    fun sanitizeText(rawInput: String?): SanitizedOutput {
        if (rawInput.isNullOrBlank()) {
            return SanitizedOutput("", false, emptyList())
        }

        val flags = mutableListOf<String>()
        var text = rawInput

        // 1. Remove dangerous script or event injections
        if (SCRIPT_OR_EVENT_REGEX.containsMatchIn(text)) {
            text = text.replace(SCRIPT_OR_EVENT_REGEX, "[blocked_script]")
            flags.add("Blocked potential script or unsafe protocol injection")
        }

        // 2. Strip HTML tags while preserving inner educational text
        if (HTML_TAG_REGEX.containsMatchIn(text)) {
            text = text.replace(HTML_TAG_REGEX, " ")
            flags.add("Sanitized HTML markup tags")
        }

        // 3. Remove BiDi override spoofing characters (protects against reverse URL spoofing)
        if (UNICODE_BIDI_OVERRIDE_REGEX.containsMatchIn(text)) {
            text = text.replace(UNICODE_BIDI_OVERRIDE_REGEX, "")
            flags.add("Removed Unicode BiDi control characters")
        }

        // 4. Remove invisible zero-width spam characters
        if (ZERO_WIDTH_REGEX.containsMatchIn(text)) {
            text = text.replace(ZERO_WIDTH_REGEX, "")
            flags.add("Removed zero-width deceptive spacing")
        }

        // 5. Normalize whitespace
        text = text.replace(Regex("[ \\t]+"), " ").trim()

        return SanitizedOutput(
            cleanText = text,
            wasModified = text != rawInput,
            flags = flags
        )
    }
}

/**
 * Phase 18 Opportunity Ingestion Security & Scam Protection Sanitizer
 */
object DataSecuritySanitizer {
    private val SCAM_PAYMENT_PATTERNS = listOf(
        "pay registration fee",
        "pay ₹",
        "pay rs",
        "registration charge",
        "security deposit",
        "starter kit fee",
        "processing fee to receive",
        "pay to apply"
    )

    fun sanitizeOpportunity(opportunity: com.example.data.models.UnifiedOpportunity): com.example.data.models.UnifiedOpportunity {
        val combinedText = "${opportunity.title} ${opportunity.description}".lowercase()
        val hasScamPattern = SCAM_PAYMENT_PATTERNS.any { combinedText.contains(it) }

        return if (hasScamPattern) {
            opportunity.copy(
                verificationStatus = com.example.data.models.SourceVerificationStatus.UNVERIFIED,
                confidenceLevel = com.example.data.models.DataConfidence.LOW,
                provenance = opportunity.provenance.copy(
                    trustLevel = com.example.data.models.OpportunityTrustLevel.RESTRICTED,
                    verificationExplanation = "⚠️ Payment Demand Blocked - Scam Risk Detected. Legitimate student opportunities never charge advance registration or application fees."
                )
            )
        } else {
            val sanitizedTitle = ContentSanitizationService.sanitizeText(opportunity.title).cleanText
            val sanitizedDesc = ContentSanitizationService.sanitizeText(opportunity.description).cleanText
            opportunity.copy(
                title = sanitizedTitle,
                description = sanitizedDesc
            )
        }
    }
}
