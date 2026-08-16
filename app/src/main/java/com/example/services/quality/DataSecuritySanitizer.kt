package com.example.services.quality

import com.example.data.models.SanitizationSecurityReport

/**
 * Phase 13 Data Security & Sanitization Engine
 * Validates external payloads against malformed URLs, script injection, scam indicators, and pay-to-apply fraud.
 */
object DataSecuritySanitizer {

    private val SUSPICIOUS_DOMAINS = listOf(
        "bit.ly", "tinyurl.com", "free-cash-instant.xyz", "pay-fee-job.online",
        "quick-placement-pay.top", "telegram.me/joinchat", "chat.whatsapp.com"
    )

    private val SCAM_KEYWORDS = listOf(
        "registration fee required", "pay application charge", "refundable deposit",
        "send money to hr", "kit charges", "training fees mandatory",
        "guaranteed placement after payment", "buy study material to apply"
    )

    private val SCRIPT_TAGS_REGEX = Regex("(?i)<script.*?>.*?</script>|<.*?javascript:.*?>|<.*?onload=.*?>|<iframe.*?>")

    fun sanitizeText(input: String?): SanitizationSecurityReport {
        if (input.isNullOrBlank()) {
            return SanitizationSecurityReport(isSafe = true, sanitizedText = "", flagsRaised = emptyList(), riskScore = 0)
        }

        val flags = mutableListOf<String>()
        var riskScore = 0
        var containsScam = false
        var containsBadUrl = false

        // 1. Script injection check
        var cleaned = input.replace(SCRIPT_TAGS_REGEX, "")
        if (cleaned.length != input.length) {
            flags.add("Blocked potential script or iframe injection")
            riskScore += 40
        }

        // 2. Pay-to-apply scam keywords
        val lower = input.lowercase()
        for (keyword in SCAM_KEYWORDS) {
            if (lower.contains(keyword)) {
                flags.add("Detected prohibited fee/payment solicitation: '$keyword'")
                riskScore += 50
                containsScam = true
            }
        }

        // 3. Suspicious shortener / messaging redirect links
        for (domain in SUSPICIOUS_DOMAINS) {
            if (lower.contains(domain)) {
                flags.add("Blocked unauthorized link shortener or unverified chat link: '$domain'")
                riskScore += 30
                containsBadUrl = true
            }
        }

        // 4. Clean basic HTML tags and excessive whitespace
        cleaned = cleaned.replace(Regex("<[^>]*>"), " ").replace(Regex("\\s+"), " ").trim()

        val isSafe = riskScore < 50 && !containsScam

        return SanitizationSecurityReport(
            isSafe = isSafe,
            sanitizedText = cleaned,
            flagsRaised = flags,
            riskScore = riskScore.coerceAtMost(100),
            containsPayToApplyScamIndicator = containsScam,
            containsMaliciousUrl = containsBadUrl
        )
    }

    fun isValidCanonicalUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val trimmed = url.trim().lowercase()
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) return false
        if (SUSPICIOUS_DOMAINS.any { trimmed.contains(it) }) return false
        return true
    }
}
