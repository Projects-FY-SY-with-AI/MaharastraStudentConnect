package com.example.services.ai.engines

import com.example.data.models.*

data class ScholarshipMatchAnalysis(
    val scholarship: ScholarshipItem,
    val isDirectEligible: Boolean,
    val missingDocuments: List<String>,
    val estimatedFinancialBenefit: String,
    val priorityRank: Int,
    val explanation: String
)

class AiScholarshipDiscoveryEngine {

    fun analyzeAndRankScholarships(
        scholarships: List<ScholarshipItem>,
        profile: StudentProfile
    ): List<ScholarshipMatchAnalysis> {
        return scholarships.mapIndexed { index, item ->
            val missingDocs = mutableListOf<String>()
            var isEligible = true

            if (item.provider.contains("MahaDBT", ignoreCase = true) || item.title.contains("Post-Matric", ignoreCase = true)) {
                if (profile.category.equals("OPEN", ignoreCase = true) && !item.title.contains("EBC", ignoreCase = true) && !item.title.contains("Merit", ignoreCase = true)) {
                    isEligible = false
                    missingDocs.add("Category requirement: SC/ST/OBC/VJNT/SBC or EBC registration")
                }
                missingDocs.add("Maharashtra Domicile Certificate")
                missingDocs.add("Income Certificate (Tehsildar signed)")
            } else if (item.provider.contains("Tata", ignoreCase = true) || item.provider.contains("Lila Poonawalla", ignoreCase = true)) {
                missingDocs.add("Previous Semester Marksheets (Min 65%)")
                missingDocs.add("College Bonafide Certificate")
            }

            ScholarshipMatchAnalysis(
                scholarship = item,
                isDirectEligible = isEligible,
                missingDocuments = missingDocs,
                estimatedFinancialBenefit = item.amount,
                priorityRank = if (isEligible) index + 1 else 99,
                explanation = if (isEligible) {
                    "Matched for ${profile.currentCourse} in ${profile.district}. Expected reimbursement: ${item.amount}."
                } else {
                    "Requires additional criteria verification before applying."
                }
            )
        }.sortedBy { it.priorityRank }
    }
}
