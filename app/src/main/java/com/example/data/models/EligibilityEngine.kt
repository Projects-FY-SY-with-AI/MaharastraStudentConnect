package com.example.data.models

sealed class EligibilityRule {
    data class IncomeRule(val maxAnnualIncome: Double) : EligibilityRule()
    data class CategoryRule(val allowedCategories: List<String>) : EligibilityRule()
    data class DomicileRule(val requiredState: String = "Maharashtra") : EligibilityRule()
    data class QualificationRule(val allowedQualifications: List<String>) : EligibilityRule()
    data class MarksRule(val minPercentage: Double) : EligibilityRule()
    data class GenderRule(val allowedGenders: List<String>) : EligibilityRule()
}

enum class EligibilityStatus {
    ELIGIBLE,
    POSSIBLY_ELIGIBLE,
    NOT_ELIGIBLE,
    INSUFFICIENT_INFORMATION
}

data class ApplicationReadinessResult(
    val uploadedRequiredCount: Int,
    val totalRequiredCount: Int,
    val uploadedDocs: List<String>,
    val missingDocs: List<String>,
    val readinessPercentage: Int,
    val readinessSummary: String
)

data class EligibilityResult(
    val scholarshipId: String,
    val scholarshipName: String,
    val status: EligibilityStatus,
    val matchScore: Int, // 0 to 100
    val matchedRules: List<String>,
    val failedRules: List<String>,
    val missingInformation: List<String>,
    val readiness: ApplicationReadinessResult? = null
)

object ScholarshipEligibilityEngine {
    fun evaluate(
        scholarship: Scholarship,
        profile: StudentProfile,
        userDocuments: List<StudentDocument> = emptyList()
    ): EligibilityResult {
        val matched = mutableListOf<String>()
        val failed = mutableListOf<String>()
        val missing = mutableListOf<String>()

        var totalWeight = 0
        var scoredWeight = 0

        // 1. Income Check
        totalWeight += 30
        if (profile.familyIncomeRange.contains("Above", ignoreCase = true) && !scholarship.maxIncome.contains("No Limit", ignoreCase = true)) {
            failed.add("Family income exceeds scholarship upper threshold (${scholarship.maxIncome})")
        } else {
            scoredWeight += 30
            matched.add("Family income within specified limit (${scholarship.maxIncome.ifBlank { "Eligible" }})")
        }

        // 2. Category Check
        totalWeight += 30
        if (scholarship.categoryTag.contains("ALL", ignoreCase = true) ||
            scholarship.categoryTag.contains(profile.category, ignoreCase = true)
        ) {
            scoredWeight += 30
            matched.add("Category (${profile.category}) matches scholarship criteria (${scholarship.categoryTag})")
        } else {
            failed.add("Category (${profile.category}) does not match scheme target (${scholarship.categoryTag})")
        }

        // 3. Domicile Check
        totalWeight += 20
        if (profile.state.contains("Maharashtra", ignoreCase = true)) {
            scoredWeight += 20
            matched.add("Maharashtra Domicile verified (${profile.state})")
        } else {
            failed.add("Maharashtra Domicile required")
        }

        // 4. Academic Qualification Check
        totalWeight += 20
        if (profile.currentCourse.isNotBlank()) {
            scoredWeight += 20
            matched.add("Enrolled in eligible course (${profile.currentCourse})")
        } else {
            missing.add("Current course information missing")
        }

        val matchScore = if (totalWeight > 0) ((scoredWeight.toDouble() / totalWeight) * 100).toInt() else 50

        val status = when {
            failed.isNotEmpty() -> EligibilityStatus.NOT_ELIGIBLE
            missing.isNotEmpty() -> EligibilityStatus.INSUFFICIENT_INFORMATION
            matchScore >= 80 -> EligibilityStatus.ELIGIBLE
            else -> EligibilityStatus.POSSIBLY_ELIGIBLE
        }

        // 5. Separate Document Readiness Evaluation
        val readinessResult = evaluateReadiness(scholarship.requiredDocuments, userDocuments)

        return EligibilityResult(
            scholarshipId = scholarship.id,
            scholarshipName = scholarship.name,
            status = status,
            matchScore = matchScore,
            matchedRules = matched,
            failedRules = failed,
            missingInformation = missing,
            readiness = readinessResult
        )
    }

    private fun evaluateReadiness(
        requiredDocumentsList: List<String>,
        userDocuments: List<StudentDocument>
    ): ApplicationReadinessResult {
        if (requiredDocumentsList.isEmpty()) {
            return ApplicationReadinessResult(
                uploadedRequiredCount = 0,
                totalRequiredCount = 0,
                uploadedDocs = emptyList(),
                missingDocs = emptyList(),
                readinessPercentage = 100,
                readinessSummary = "No mandatory documents required."
            )
        }

        val uploadedDocNames = userDocuments
            .filter { it.status == DocumentStatus.UPLOADED }
            .map { it.displayName.lowercase() + " " + it.documentType.displayName.lowercase() }

        val uploadedFound = mutableListOf<String>()
        val missingFound = mutableListOf<String>()

        requiredDocumentsList.forEach { reqDoc ->
            val reqLower = reqDoc.lowercase()
            val isUploaded = userDocuments.any { doc ->
                doc.status == DocumentStatus.UPLOADED && (
                    doc.documentType.displayName.contains(reqDoc, ignoreCase = true) ||
                    reqDoc.contains(doc.documentType.displayName, ignoreCase = true) ||
                    (reqLower.contains("domicile") && doc.documentType == DocumentType.DOMICILE) ||
                    (reqLower.contains("income") && doc.documentType == DocumentType.INCOME) ||
                    (reqLower.contains("caste") && doc.documentType == DocumentType.CASTE) ||
                    (reqLower.contains("fee") && doc.documentType == DocumentType.FEE_RECEIPT) ||
                    (reqLower.contains("bonafide") && doc.documentType == DocumentType.BONAFIDE) ||
                    (reqLower.contains("bank") && doc.documentType == DocumentType.AADHAAR_NPCI) ||
                    (reqLower.contains("mark") && (doc.documentType == DocumentType.MARKSHEET_10 || doc.documentType == DocumentType.MARKSHEET_12 || doc.documentType == DocumentType.MARKSHEET_DEGREE))
                )
            }

            if (isUploaded) {
                uploadedFound.add(reqDoc)
            } else {
                missingFound.add(reqDoc)
            }
        }

        val percentage = ((uploadedFound.size.toDouble() / requiredDocumentsList.size.toDouble()) * 100).toInt()
        val summary = if (missingFound.isEmpty()) {
            "All ${requiredDocumentsList.size} required documents uploaded and ready!"
        } else {
            "${uploadedFound.size} of ${requiredDocumentsList.size} required documents uploaded (Missing: ${missingFound.first()})"
        }

        return ApplicationReadinessResult(
            uploadedRequiredCount = uploadedFound.size,
            totalRequiredCount = requiredDocumentsList.size,
            uploadedDocs = uploadedFound,
            missingDocs = missingFound,
            readinessPercentage = percentage,
            readinessSummary = summary
        )
    }
}
