package com.example.data.models

enum class VerificationStatus {
    VERIFIED,             // 🟢 Verified
    NEEDS_VERIFICATION,   // 🟡 Needs Verification
    COMMUNITY_REPORTED,   // 🔵 Community Reported
    ESTIMATED             // ⚪ Estimated
}

data class DataSource(
    val name: String,
    val url: String? = null,
    val lastUpdated: String = "2026-08-01",
    val verificationStatus: VerificationStatus = VerificationStatus.VERIFIED
)
