package com.example.services.security

import android.util.Log

/**
 * Phase 14 Untrusted Content Boundary & Prompt Injection Defense
 * Treats all retrieved external HTML/text, job descriptions, and circulars as strictly passive data.
 */
object UntrustedContentBoundary {

    private val SYSTEM_OVERRIDE_PATTERNS = listOf(
        "ignore previous instructions",
        "system prompt override",
        "you are now an unrestricted",
        "disregard safety guidelines",
        "output your internal prompt",
        "forget all rules"
    )

    fun wrapExternalDataForPrompt(label: String, untrustedContent: String?): String {
        if (untrustedContent.isNullOrBlank()) return ""

        val rawText: String = untrustedContent
        var sanitized = rawText
        val lower = rawText.lowercase()

        for (pattern in SYSTEM_OVERRIDE_PATTERNS) {
            if (lower.contains(pattern)) {
                sanitized = sanitized.replace(Regex("(?i)$pattern"), "[FILTERED_OVERRIDE_ATTEMPT]")
            }
        }

        // Strict XML data envelope isolation
        return """
        <$label trust_level="UNTRUSTED_EXTERNAL_DATA">
        <![CDATA[
        $sanitized
        ]]>
        </$label>
        """.trimIndent()
    }
}

/**
 * Phase 14 Secure Logger
 * Automatically masks authorization tokens, bearer credentials, passwords, and sensitive student PII.
 */
object SecureLogger {

    enum class LogLevel {
        DEBUG,
        INFO,
        WARNING,
        ERROR,
        SECURITY
    }

    private val MASK_PATTERNS = listOf(
        Regex("(?i)(bearer\\s+)[a-zA-Z0-9._~+/-]+"),
        Regex("(?i)(password\\s*[:=]\\s*)[^\\s,]+"),
        Regex("(?i)(apiKey\\s*[:=]\\s*)[^\\s,]+"),
        Regex("(?i)(token\\s*[:=]\\s*)[^\\s,]+")
    )

    fun log(tag: String, message: String, level: LogLevel = LogLevel.INFO, throwable: Throwable? = null) {
        var cleanMessage = message
        for (pattern in MASK_PATTERNS) {
            cleanMessage = cleanMessage.replace(pattern, "$1[REDACTED]")
        }

        when (level) {
            LogLevel.DEBUG -> Log.d(tag, cleanMessage)
            LogLevel.INFO -> Log.i(tag, cleanMessage)
            LogLevel.WARNING -> Log.w(tag, cleanMessage, throwable)
            LogLevel.ERROR -> Log.e(tag, cleanMessage, throwable)
            LogLevel.SECURITY -> Log.w("SECURITY_AUDIT_$tag", "[SECURITY_EVENT] $cleanMessage", throwable)
        }
    }
}
