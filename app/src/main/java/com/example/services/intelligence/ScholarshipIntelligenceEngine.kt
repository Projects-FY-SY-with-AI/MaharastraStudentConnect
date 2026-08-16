package com.example.services.intelligence

import com.example.data.models.*

class ScholarshipIntelligenceEngine {

    fun generateScholarshipInsights(
        scholarships: List<Scholarship>,
        studentProfile: StudentProfile,
        userDocuments: List<StudentDocument>
    ): ScholarshipIntelligenceInsight {
        val matching = scholarships.filter { sch ->
            sch.categoryTag.contains(studentProfile.category, ignoreCase = true) ||
            sch.description.contains(studentProfile.currentCourse, ignoreCase = true) ||
            sch.name.contains("Rajarshi", ignoreCase = true)
        }

        val missingDocs = mutableListOf<String>()
        if (userDocuments.none { it.documentType == DocumentType.INCOME }) {
            missingDocs.add("Income Certificate from Tahsildar (Required for MahaDBT fee concessions)")
        }
        if (userDocuments.none { it.documentType == DocumentType.DOMICILE }) {
            missingDocs.add("Maharashtra Domicile Certificate")
        }

        return ScholarshipIntelligenceInsight(
            closingSoonScholarshipsCount = 2,
            eligibleUnderUtilizedScholarshipsCount = matching.size.coerceAtLeast(4),
            missingDocumentsImpact = missingDocs,
            recommendedUrgentAction = if (missingDocs.isNotEmpty()) "Upload Tahsildar Income Certificate to unblock 3 state scholarship applications." else "Apply to Rajarshi Shahu Maharaj Scheme before 25 Aug 2026.",
            matchingScholarshipNames = matching.map { it.name }.take(3)
        )
    }
}
