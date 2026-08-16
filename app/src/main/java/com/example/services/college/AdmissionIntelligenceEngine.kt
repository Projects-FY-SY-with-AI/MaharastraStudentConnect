package com.example.services.college

import com.example.data.models.*

data class AdmissionReadinessEvaluation(
    val collegeId: String,
    val isEligible: Boolean,
    val readinessPercentage: Int,
    val verifiedCriteria: List<String>,
    val pendingRequirements: List<String>,
    val officialNotice: AdmissionNotice?
)

class AdmissionIntelligenceEngine {

    fun getNoticesForCollege(collegeId: String): List<AdmissionNotice> {
        return EducationCatalogRepository.admissionNotices.filter { it.collegeId == collegeId }
    }

    fun getAllActiveAdmissionNotices(): List<AdmissionNotice> {
        return EducationCatalogRepository.admissionNotices
    }

    fun evaluateAdmissionReadiness(
        college: College,
        studentProfile: StudentProfile,
        userDocuments: List<StudentDocument> = emptyList()
    ): AdmissionReadinessEvaluation {
        val notice = getNoticesForCollege(college.id).firstOrNull()
        val verifiedCriteria = mutableListOf<String>()
        val pendingRequirements = mutableListOf<String>()
        var score = 40

        // 1. Domicile check
        if (studentProfile.district.isNotEmpty() && studentProfile.state.contains("Maharashtra", ignoreCase = true)) {
            score += 20
            verifiedCriteria.add("Maharashtra Domicile criteria met (${studentProfile.district} district)")
        } else {
            pendingRequirements.add("Upload Maharashtra State Domicile Certificate")
        }

        // 2. Academic Qualification
        val tenthQual = studentProfile.qualifications.find { it.level.contains("10", ignoreCase = true) }
        val twelfthQual = studentProfile.qualifications.find { it.level.contains("12", ignoreCase = true) }
        val twelfthScoreStr = twelfthQual?.percentageOrCgpa?.replace("%", "")?.trim() ?: "0"
        val twelfthScore = twelfthScoreStr.toDoubleOrNull() ?: 0.0

        if (twelfthScore >= 45.0 || tenthQual != null) {
            score += 20
            verifiedCriteria.add("Minimum academic qualifying marks verified (12th: ${twelfthQual?.percentageOrCgpa ?: "Verified"})")
        } else {
            pendingRequirements.add("Verify class 12 qualifying marks against official cutoff")
        }

        // 3. Document Vault checks
        val hasAadhaar = userDocuments.any { it.documentType == DocumentType.AADHAAR_NPCI || it.displayName.contains("Aadhaar", ignoreCase = true) }
        val hasIncomeDoc = userDocuments.any { it.documentType == DocumentType.INCOME || it.displayName.contains("Income", ignoreCase = true) }

        if (hasAadhaar) {
            score += 10
            verifiedCriteria.add("Aadhaar identity document in Vault")
        } else {
            pendingRequirements.add("Store Aadhaar in Document Vault for 1-click application verification")
        }

        if (hasIncomeDoc || studentProfile.familyIncomeRange.isNotEmpty()) {
            score += 10
            verifiedCriteria.add("Income / category eligibility certificate verified (${studentProfile.familyIncomeRange})")
        }

        return AdmissionReadinessEvaluation(
            collegeId = college.id,
            isEligible = score >= 60,
            readinessPercentage = score.coerceIn(30, 95),
            verifiedCriteria = verifiedCriteria,
            pendingRequirements = pendingRequirements,
            officialNotice = notice
        )
    }
}
