package com.example.services.security

import android.net.Uri

/**
 * Phase 14 Safe URL & Deep Link Handler
 * Enforces HTTPS protocols, approved educational/governmental domain hierarchies, and validates internal deep links.
 */
object SafeUrlHandler {

    private val TRUSTED_DOMAIN_SUFFIXES = listOf(
        ".gov.in",
        ".nic.in",
        ".ac.in",
        ".edu.in",
        ".org.in",
        "unipune.ac.in",
        "mu.ac.in",
        "mahadbt.maharashtra.gov.in",
        "dtemaharashtra.gov.in",
        "cetcell.mahacet.org",
        "persistentfoundation.org",
        "lilapoonawallafoundation.com",
        "cybershield.in"
    )

    private val PROHIBITED_SCHEMES = setOf(
        "http", "javascript", "data", "file", "content", "intent", "vbscript", "about"
    )

    private val BLOCKED_OR_SUSPICIOUS_DOMAINS = setOf(
        "bit.ly", "tinyurl.com", "t.me", "chat.whatsapp.com", "free-cash.xyz", "pay-to-apply.top"
    )

    data class UrlSafetyCheck(
        val isSafeToOpen: Boolean,
        val isTrustedSource: Boolean,
        val normalizedUrl: String,
        val domain: String,
        val warningMessage: String?
    )

    fun evaluateExternalUrl(rawUrl: String?): UrlSafetyCheck {
        if (rawUrl.isNullOrBlank()) {
            return UrlSafetyCheck(false, false, "", "", "URL is empty.")
        }

        val trimmed = rawUrl.trim()
        val parsed = try {
            Uri.parse(trimmed)
        } catch (e: Exception) {
            return UrlSafetyCheck(false, false, trimmed, "", "Invalid URL format.")
        }

        val scheme = parsed.scheme?.lowercase() ?: ""
        if (scheme != "https") {
            return UrlSafetyCheck(
                isSafeToOpen = false,
                isTrustedSource = false,
                normalizedUrl = trimmed,
                domain = parsed.host ?: "",
                warningMessage = "Unencrypted or unsafe scheme ($scheme://). Only secure https:// URLs can be opened."
            )
        }

        val host = parsed.host?.lowercase() ?: ""
        if (host.isBlank()) {
            return UrlSafetyCheck(false, false, trimmed, "", "Missing host domain.")
        }

        // Check if domain is blocked/shortened
        for (blocked in BLOCKED_OR_SUSPICIOUS_DOMAINS) {
            if (host == blocked || host.endsWith(".$blocked")) {
                return UrlSafetyCheck(
                    isSafeToOpen = false,
                    isTrustedSource = false,
                    normalizedUrl = trimmed,
                    domain = host,
                    warningMessage = "Link points to an unverified link shortener or chat redirect ($host)."
                )
            }
        }

        // Check if verified domain
        val isTrusted = TRUSTED_DOMAIN_SUFFIXES.any { suffix ->
            host == suffix || host.endsWith(suffix)
        }

        return UrlSafetyCheck(
            isSafeToOpen = true,
            isTrustedSource = isTrusted,
            normalizedUrl = trimmed,
            domain = host,
            warningMessage = if (!isTrusted) "Note: External third-party website ($host). Ensure you do not disclose personal passwords." else null
        )
    }

    data class DeepLinkValidation(
        val isValid: Boolean,
        val resourceType: String?,
        val resourceId: String?,
        val error: String?
    )

    fun validateInternalDeepLink(deepLink: String?): DeepLinkValidation {
        if (deepLink.isNullOrBlank()) return DeepLinkValidation(false, null, null, "Empty deep link.")

        val uri = try { Uri.parse(deepLink) } catch (e: Exception) { return DeepLinkValidation(false, null, null, "Malformed URI.") }
        if (uri.scheme != "msc" && uri.scheme != "https") {
            return DeepLinkValidation(false, null, null, "Unsupported deep link scheme: ${uri.scheme}")
        }

        val pathSegments = uri.pathSegments
        if (pathSegments.isEmpty()) {
            return DeepLinkValidation(false, null, null, "No target resource specified.")
        }

        val resourceType = pathSegments[0].uppercase()
        val resourceId = if (pathSegments.size > 1) pathSegments[1] else null

        val allowedTypes = setOf("SCHOLARSHIP", "OPPORTUNITY", "COLLEGE", "JOURNEY", "PROFILE", "SAFETY", "MORE")
        if (!allowedTypes.contains(resourceType)) {
            return DeepLinkValidation(false, null, null, "Unknown resource type '$resourceType'")
        }

        return DeepLinkValidation(true, resourceType, resourceId, null)
    }
}
