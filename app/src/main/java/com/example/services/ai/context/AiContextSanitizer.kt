package com.example.services.ai.context

data class SanitizedResult(
    val sanitizedText: String,
    val redactedTypes: List<String> = emptyList()
)

class AiContextSanitizer {

    companion object {
        private val phoneRegex = Regex("(\\+91[\\-\\s]?)?[6-9]\\d{9}")
        private val emailRegex = Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}")
        private val aadhaarRegex = Regex("\\b\\d{4}[\\s\\-]\\d{4}[\\s\\-]\\d{4}\\b")

        fun sanitizeText(raw: String, allowSensitive: Boolean = false): String {
            var clean = raw
            if (!allowSensitive) {
                clean = phoneRegex.replace(clean, "[REDACTED_PHONE]")
                clean = emailRegex.replace(clean, "[REDACTED_EMAIL]")
                clean = aadhaarRegex.replace(clean, "[REDACTED_AADHAAR]")
            }
            return clean
        }
    }

    fun sanitize(raw: String, allowSensitive: Boolean = false): SanitizedResult {
        var clean = raw
        val redacted = mutableListOf<String>()
        if (!allowSensitive) {
            if (phoneRegex.containsMatchIn(clean)) {
                clean = phoneRegex.replace(clean, "[REDACTED_PHONE]")
                redacted.add("PHONE")
            }
            if (emailRegex.containsMatchIn(clean)) {
                clean = emailRegex.replace(clean, "[REDACTED_EMAIL]")
                redacted.add("EMAIL")
            }
            if (aadhaarRegex.containsMatchIn(clean)) {
                clean = aadhaarRegex.replace(clean, "[REDACTED_AADHAAR]")
                redacted.add("AADHAAR")
            }
        }
        return SanitizedResult(sanitizedText = clean, redactedTypes = redacted)
    }
}
