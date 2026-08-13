package com.example.services.profile

import com.example.data.models.StudentProfile

data class ProfileImprovementRecommendation(
    val id: String = java.util.UUID.randomUUID().toString(),
    val missingField: String,
    val importance: String = "HIGH", // HIGH, MEDIUM, LOW
    val benefitDescription: String,
    val affectedFeatures: List<String>,
    val isOptional: Boolean = true
)

data class ProfileCompletenessReport(
    val percentage: Int,
    val completionTier: String, // "Exemplary", "Strong", "Basic", "Incomplete"
    val completedCount: Int,
    val totalCount: Int,
    val improvementRecommendations: List<ProfileImprovementRecommendation>
)

object ProfileCompletenessEngine {

    fun evaluateProfileCompleteness(profile: StudentProfile): ProfileCompletenessReport {
        var score = 0
        val recommendations = mutableListOf<ProfileImprovementRecommendation>()

        // 1. Basic Academic Identity (30 points)
        if (profile.currentCourse.isNotBlank() && profile.currentCollege.isNotBlank()) {
            score += 20
        } else {
            recommendations.add(
                ProfileImprovementRecommendation(
                    missingField = "Course & College Details",
                    importance = "HIGH",
                    benefitDescription = "Select your exact course & college to unlock campus exam notices and specific course syllabus grants.",
                    affectedFeatures = listOf("My Feed Notices", "Course-specific Scholarships")
                )
            )
        }

        if (profile.district.isNotBlank() && profile.taluka.isNotBlank()) {
            score += 10
        } else {
            recommendations.add(
                ProfileImprovementRecommendation(
                    missingField = "District & Taluka Location",
                    importance = "HIGH",
                    benefitDescription = "Setting your local district helps filter nearby internships, campus jobs, and hostel stipends.",
                    affectedFeatures = listOf("Nearby Jobs", "District Hostel Allowance")
                )
            )
        }

        // 2. Category & Income Intelligence (30 points)
        if (profile.category.isNotBlank()) {
            score += 15
        } else {
            recommendations.add(
                ProfileImprovementRecommendation(
                    missingField = "Caste Category",
                    importance = "HIGH",
                    benefitDescription = "Adding your category (OBC, SC, ST, EWS, SEBC, OPEN) enables MahaDBT 50% - 100% tuition waiver rules.",
                    affectedFeatures = listOf("MahaDBT Scholarship Eligibility Engine")
                )
            )
        }

        if (profile.familyIncomeRange.isNotBlank()) {
            score += 15
        } else {
            recommendations.add(
                ProfileImprovementRecommendation(
                    missingField = "Annual Family Income Bracket",
                    importance = "HIGH",
                    benefitDescription = "Providing income bracket verifies EBC fee waiver eligibility under the ₹8,000,000 ceiling.",
                    affectedFeatures = listOf("EBC Tuition Waiver", "Private Trust Grants")
                )
            )
        }

        // 3. Academic Qualifications (20 points)
        if (profile.qualifications.isNotEmpty()) {
            score += 20
        } else {
            recommendations.add(
                ProfileImprovementRecommendation(
                    missingField = "10th & 12th Board Percentages",
                    importance = "MEDIUM",
                    benefitDescription = "Academically merit-based trust grants require SSC/HSC scores.",
                    affectedFeatures = listOf("Merit Trust Grants", "Lila Poonawalla Foundation")
                )
            )
        }

        // 4. Skills & Interests (20 points)
        if (profile.skills.isNotEmpty()) {
            score += 20
        } else {
            recommendations.add(
                ProfileImprovementRecommendation(
                    missingField = "Skills & Technical Interests",
                    importance = "MEDIUM",
                    benefitDescription = "Add key skills (e.g. Kotlin, Python, Cybersecurity) to improve internship and job match accuracy.",
                    affectedFeatures = listOf("Opportunity Match Score", "Career Recommendations")
                )
            )
        }

        val tier = when {
            score >= 90 -> "Exemplary"
            score >= 70 -> "Strong"
            score >= 50 -> "Basic"
            else -> "Incomplete"
        }

        return ProfileCompletenessReport(
            percentage = score,
            completionTier = tier,
            completedCount = score / 10,
            totalCount = 10,
            improvementRecommendations = recommendations
        )
    }
}
