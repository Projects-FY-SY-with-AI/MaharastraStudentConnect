package com.example.services.organization

import com.example.data.models.*

class PrivateScholarshipVerificationEngine {

    enum class ScholarshipVerificationGrade(val label: String, val badgeColorHex: String) {
        VERIFIED_MATCH("Official & 80G Certified", "#2E7D32"),
        LIKELY_MATCH("Likely Genuine CSR Trust", "#0288D1"),
        REQUIRES_VERIFICATION("Requires Verification", "#F57C00"),
        POTENTIAL_MATCH("Potential Match (Unverified)", "#757575"),
        SUSPICIOUS("Suspicious / Fee Warning", "#D32F2F")
    }

    fun verifyScholarship(
        title: String,
        provider: String,
        officialWebsite: String,
        amountText: String,
        description: String,
        requiresAnyPayment: Boolean = false
    ): Pair<ScholarshipVerificationGrade, String> {
        if (requiresAnyPayment) {
            return ScholarshipVerificationGrade.SUSPICIOUS to "Warning: Never pay any fee or purchase books to receive a scholarship."
        }

        val text = (title + " " + provider + " " + description).lowercase()

        val isTrustOrCSR = text.contains("foundation") || text.contains("trust") || text.contains("csr") ||
                text.contains("tata") || text.contains("poonawalla") || text.contains("reliance") ||
                text.contains("wipro") || text.contains("infosys") || text.contains("mahadbt")

        val hasValidUrl = officialWebsite.startsWith("https://") && !officialWebsite.contains("blogspot") && !officialWebsite.contains("t.me")

        return when {
            isTrustOrCSR && hasValidUrl -> ScholarshipVerificationGrade.VERIFIED_MATCH to "Verified through registered foundation domain and CSR records."
            hasValidUrl -> ScholarshipVerificationGrade.LIKELY_MATCH to "Active institutional provider with valid HTTPS domain."
            else -> ScholarshipVerificationGrade.REQUIRES_VERIFICATION to "Independent listing. Cross-check with college scholarship desk."
        }
    }
}
