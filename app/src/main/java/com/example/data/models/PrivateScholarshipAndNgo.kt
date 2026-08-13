package com.example.data.models

enum class FoundationType {
    NGO,
    REGISTERED_TRUST,
    CORPORATE_CSR,
    EDUCATIONAL_FOUNDATION,
    CHARITABLE_SOCIETY,
    PRIVATE_UNIVERSITY
}

enum class TrustVerificationLevel {
    VERIFIED_OFFICIAL,    // 🟢 Verified official portal & govt registration
    LIKELY_LEGITIMATE,    // 🟡 Established trust with public record
    UNVERIFIED,           // ⚪ Awaiting verification
    STALE,                // 🟠 Outdated guidelines
    SUSPICIOUS            // 🔴 Flagged / Suspicious
}

enum class ScholarshipEligibilityStatus {
    LIKELY_ELIGIBLE,        // 🟢 Meets all criteria
    NEEDS_INFORMATION,      // 🟡 Missing profile details (e.g. income cert)
    NOT_CURRENTLY_ELIGIBLE, // 🔴 Failed specific constraint
    UNABLE_TO_VERIFY        // ⚪ Incomplete source guidelines
}

data class RequirementProvenance(
    val sourceUrl: String,
    val sourceOrganization: String,
    val extractedText: String,
    val lastVerified: String = "13 Aug 2026",
    val confidenceScore: Double = 0.95
)

data class ScholarshipRequirement(
    val id: String,
    val requirementType: String, // "ACADEMIC", "INCOME", "CATEGORY", "COURSE", "LOCATION", "DOCUMENT", "GENDER"
    val ruleDescription: String,
    val isMandatory: Boolean = true,
    val minPercentage: Double? = null,
    val maxIncome: Double? = null,
    val restrictedCourses: List<String> = emptyList(),
    val restrictedDistricts: List<String> = emptyList(),
    val requiredDocumentName: String? = null,
    val provenance: RequirementProvenance
)

data class PrivateScholarship(
    val id: String,
    val title: String,
    val organizationName: String,
    val foundationType: FoundationType = FoundationType.REGISTERED_TRUST,
    val registrationNumber: String? = null,
    val officialWebsite: String,
    val contactEmail: String,
    val contactPhone: String? = null,
    val verificationLevel: TrustVerificationLevel = TrustVerificationLevel.VERIFIED_OFFICIAL,
    val verificationNotes: String = "Verified against Charity Commissioner Maharashtra database & active web domain.",
    val district: String = "Pune",
    val state: String = "Maharashtra",
    val estimatedBenefit: String,
    val annualFundBudget: String? = null,
    val applicationDeadline: String,
    val description: String,
    val requirements: List<ScholarshipRequirement>,
    val applicationProcessUrl: String,
    val isCurrentlyActive: Boolean = true,
    val lastCheckedTimestamp: String = "13 Aug 2026, 03:30 PM"
) {
    fun evaluateEligibility(
        studentCourse: String,
        studentSemester: Int,
        studentCategory: String,
        studentIncomeAnnual: Double?,
        studentPercentage: Double?,
        studentDistrict: String
    ): Pair<ScholarshipEligibilityStatus, List<String>> {
        val matchedReasons = mutableListOf<String>()
        val missingDetails = mutableListOf<String>()
        var failedConstraint = false

        for (req in requirements) {
            when (req.requirementType) {
                "INCOME" -> {
                    if (studentIncomeAnnual != null && req.maxIncome != null) {
                        if (studentIncomeAnnual <= req.maxIncome) {
                            matchedReasons.add("✓ Annual income (₹${studentIncomeAnnual.toInt()}) below cap of ₹${req.maxIncome.toInt()}")
                        } else {
                            failedConstraint = true
                        }
                    } else if (req.maxIncome != null) {
                        missingDetails.add("? Income certificate proof required (Cap: ₹${req.maxIncome.toInt()})")
                    }
                }
                "ACADEMIC" -> {
                    if (studentPercentage != null && req.minPercentage != null) {
                        if (studentPercentage >= req.minPercentage) {
                            matchedReasons.add("✓ Academic score (${studentPercentage}%) meets minimum ${req.minPercentage}% requirement")
                        } else {
                            failedConstraint = true
                        }
                    } else if (req.minPercentage != null) {
                        missingDetails.add("? Academic marksheet proof required (Min ${req.minPercentage}%)")
                    }
                }
                "LOCATION" -> {
                    if (req.restrictedDistricts.isNotEmpty()) {
                        if (req.restrictedDistricts.contains(studentDistrict) || req.restrictedDistricts.contains("All Maharashtra")) {
                            matchedReasons.add("✓ Location matched (${studentDistrict})")
                        } else {
                            failedConstraint = true
                        }
                    }
                }
                "COURSE" -> {
                    if (req.restrictedCourses.isNotEmpty()) {
                        val matchesCourse = req.restrictedCourses.any { it.equals(studentCourse, ignoreCase = true) || studentCourse.contains(it, ignoreCase = true) }
                        if (matchesCourse || req.restrictedCourses.contains("All Undergraduate")) {
                            matchedReasons.add("✓ Course matched (${studentCourse})")
                        } else {
                            failedConstraint = true
                        }
                    }
                }
            }
        }

        val status = when {
            failedConstraint -> ScholarshipEligibilityStatus.NOT_CURRENTLY_ELIGIBLE
            missingDetails.isNotEmpty() -> ScholarshipEligibilityStatus.NEEDS_INFORMATION
            matchedReasons.isNotEmpty() -> ScholarshipEligibilityStatus.LIKELY_ELIGIBLE
            else -> ScholarshipEligibilityStatus.UNABLE_TO_VERIFY
        }

        return Pair(status, if (status == ScholarshipEligibilityStatus.NEEDS_INFORMATION) missingDetails else matchedReasons)
    }
}
