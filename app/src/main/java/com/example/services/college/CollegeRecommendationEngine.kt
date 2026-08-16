package com.example.services.college

import com.example.data.models.*

data class RecommendedCollegeItem(
    val college: College,
    val matchScore: Int,
    val recommendationReason: String,
    val highlights: List<String>
)

class CollegeRecommendationEngine {

    private val matchEngine = CollegeMatchEngine()

    fun getPersonalizedRecommendations(
        allColleges: List<College>,
        studentProfile: StudentProfile,
        careerProfile: StudentCareerProfile? = null
    ): List<RecommendedCollegeItem> {
        return allColleges.map { col ->
            val match = matchEngine.calculateMatch(col, studentProfile, careerProfile)
            val primaryReason = if (match.locationMatch && match.courseMatchFound) {
                "Top match in ${col.district} for ${studentProfile.currentCourse}"
            } else if (match.courseMatchFound) {
                "Premier center for ${studentProfile.currentCourse} with Grade ${col.naacGrade} NAAC"
            } else if (match.locationMatch) {
                "Renowned autonomous institution in your district (${col.district})"
            } else {
                "Recognized ${col.collegeType} institution affiliated with ${col.affiliation}"
            }

            RecommendedCollegeItem(
                college = col,
                matchScore = match.matchPercentage,
                recommendationReason = primaryReason,
                highlights = match.positiveFactors.take(3)
            )
        }.sortedByDescending { it.matchScore }
    }
}
