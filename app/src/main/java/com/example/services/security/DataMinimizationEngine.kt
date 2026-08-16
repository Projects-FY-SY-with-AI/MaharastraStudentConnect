package com.example.services.security

import com.example.data.models.StudentProfile

/**
 * Phase 14 Data Minimization Engine & AI Context Privacy Filter
 * Enforces privacy-by-design by pruning sensitive PII, caste, income, and credentials
 * before sending queries to search providers, external connectors, or AI assistants.
 */
object DataMinimizationEngine {

    data class MinimizedSearchContext(
        val query: String,
        val districtFilter: String?,
        val broadBranchFilter: String?,
        val isPrivacyPreserved: Boolean = true
    )

    fun createPrivacyPreservedSearchContext(rawQuery: String, profile: StudentProfile?): MinimizedSearchContext {
        // Never send student PRN, full name, income, caste or college roll to external search
        return MinimizedSearchContext(
            query = rawQuery.trim(),
            districtFilter = profile?.district,
            broadBranchFilter = profile?.currentCourse,
            isPrivacyPreserved = true
        )
    }
}

object AiContextPrivacyFilter {

    private val SENSITIVE_KEYWORD_PATTERNS = listOf(
        Regex("(?i)\\b(income|salary|caste|category|aadhaar|bank|ifsc|account|npci|pin|password|token|bearer|secret|key)\\b\\s*[:=]?\\s*([^\n,]+)")
    )

    fun sanitizeContextForAi(rawContext: String?): String {
        if (rawContext.isNullOrBlank()) return ""

        var cleaned: String = rawContext

        // 1. Redact direct sensitive identifiers
        for (regex in SENSITIVE_KEYWORD_PATTERNS) {
            cleaned = cleaned.replace(regex) { matchResult ->
                val key = matchResult.groupValues[1]
                "$key: [REDACTED_PRIVACY_PROTECTED]"
            }
        }

        // 2. Redact 12-digit numbers (like Aadhaar) and 10-digit phone numbers
        cleaned = cleaned.replace(Regex("\\b\\d{4}\\s?\\d{4}\\s?\\d{4}\\b"), "[REDACTED_12_DIGIT_ID]")
        cleaned = cleaned.replace(Regex("\\b[6-9]\\d{9}\\b"), "[REDACTED_PHONE]")

        // 3. Redact email addresses from prompt context
        cleaned = cleaned.replace(Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}"), "[REDACTED_EMAIL]")

        return cleaned
    }
}
