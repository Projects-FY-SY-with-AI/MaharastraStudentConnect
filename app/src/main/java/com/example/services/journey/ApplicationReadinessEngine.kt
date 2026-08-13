package com.example.services.journey

import com.example.data.models.*

data class ApplicationReadinessReport(
    val scorePercentage: Int,
    val readinessStatusLabel: String, // e.g., "READY TO APPLY", "ACTION REQUIRED"
    val completedRequirementsCount: Int,
    val totalRequirementsCount: Int,
    val checklistItems: List<ApplicationRequirement>,
    val unknownRequirementsWarning: String? = null
)

class ApplicationReadinessEngine {

    fun calculateReadiness(
        journey: StudentApplicationJourney,
        systemRequirements: List<ApplicationRequirement>,
        profile: StudentProfile,
        userDocuments: List<StudentDocument>
    ): ApplicationReadinessReport {
        val checklist = mutableListOf<ApplicationRequirement>()

        // Standard dynamic requirements based on opportunity type
        when (journey.opportunityType) {
            JourneyCategory.SCHOLARSHIP -> {
                checklist.add(
                    ApplicationRequirement(
                        applicationId = journey.id,
                        type = RequirementType.PROFILE_DATA,
                        title = "Family Income Verification",
                        description = "Required family income under ₹2.5 Lakhs (Current: ${profile.familyIncomeRange})",
                        status = if (profile.familyIncomeRange.isNotEmpty()) RequirementStatus.COMPLETED else RequirementStatus.NOT_STARTED
                    )
                )

                val domicileDoc = userDocuments.find { it.documentType == DocumentType.DOMICILE && it.verificationStatus == DocumentVerificationStatus.VERIFIED }
                checklist.add(
                    ApplicationRequirement(
                        applicationId = journey.id,
                        type = RequirementType.MAHADBT_DOCUMENT,
                        title = "Maharashtra Domicile Certificate",
                        description = "State residence proof verified via MahaDBT / Vault",
                        status = if (domicileDoc != null) RequirementStatus.COMPLETED else RequirementStatus.IN_PROGRESS,
                        matchingVaultDocumentId = domicileDoc?.id
                    )
                )

                val incomeDoc = userDocuments.find { it.documentType == DocumentType.INCOME && it.verificationStatus == DocumentVerificationStatus.VERIFIED }
                checklist.add(
                    ApplicationRequirement(
                        applicationId = journey.id,
                        type = RequirementType.MAHADBT_DOCUMENT,
                        title = "Authority Income Certificate",
                        description = "Tehsildar issued income proof for current fiscal year",
                        status = if (incomeDoc != null) RequirementStatus.COMPLETED else RequirementStatus.IN_PROGRESS,
                        matchingVaultDocumentId = incomeDoc?.id
                    )
                )
            }
            JourneyCategory.INTERNSHIP, JourneyCategory.JOB -> {
                checklist.add(
                    ApplicationRequirement(
                        applicationId = journey.id,
                        type = RequirementType.STATEMENT_OF_PURPOSE,
                        title = "Targeted Resume & Profile Summary",
                        description = "Tailored resume with relevant project highlights",
                        status = if (profile.profileStrengthScore > 70) RequirementStatus.COMPLETED else RequirementStatus.IN_PROGRESS
                    )
                )
                checklist.add(
                    ApplicationRequirement(
                        applicationId = journey.id,
                        type = RequirementType.ACADEMIC_MARKS,
                        title = "Semester Marksheet / CGPA Proof",
                        description = "Class 12 / Degree CGPA proof uploaded in Document Vault",
                        status = RequirementStatus.COMPLETED
                    )
                )
            }
            else -> {
                checklist.add(
                    ApplicationRequirement(
                        applicationId = journey.id,
                        type = RequirementType.PROFILE_DATA,
                        title = "Student Profile Verification",
                        description = "Core academic & contact details verified",
                        status = RequirementStatus.COMPLETED
                    )
                )
            }
        }

        // Add any additional custom system requirements
        checklist.addAll(systemRequirements)

        val completed = checklist.count { it.status == RequirementStatus.COMPLETED || it.status == RequirementStatus.VERIFIED_FROM_VAULT }
        val total = checklist.size
        val score = if (total > 0) ((completed.toFloat() / total) * 100).toInt() else 0

        val label = when {
            score >= 90 -> "READY TO APPLY"
            score >= 60 -> "MOSTLY READY"
            score >= 30 -> "ACTION REQUIRED"
            else -> "JUST STARTED"
        }

        var warning: String? = null
        val expiredDoc = userDocuments.find { it.status == DocumentStatus.EXPIRED }
        if (expiredDoc != null) {
            warning = "Document '${expiredDoc.displayName}' is expired. Please re-upload in Vault."
        }

        return ApplicationReadinessReport(
            scorePercentage = score,
            readinessStatusLabel = label,
            completedRequirementsCount = completed,
            totalRequirementsCount = total,
            checklistItems = checklist,
            unknownRequirementsWarning = warning
        )
    }
}
