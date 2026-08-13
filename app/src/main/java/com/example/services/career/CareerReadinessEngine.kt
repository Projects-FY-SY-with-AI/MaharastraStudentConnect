package com.example.services.career

import com.example.data.models.*

data class CareerReadinessScoreResult(
    val scorePercentage: Int, // 0 - 100
    val ratingLabel: String, // e.g., "JOB READY", "PROGRESSING", "EARLY STAGE"
    val profileCompletenessScore: Int, // max 25
    val skillsScore: Int, // max 25
    val experienceAndProjectScore: Int, // max 25
    val applicationActivityScore: Int, // max 25
    val actionableImprovementTips: List<String>
)

class CareerReadinessEngine {

    fun calculateCareerReadiness(
        profile: StudentProfile,
        careerProfile: StudentCareerProfile,
        studentSkills: List<StudentSkillItem>,
        journeys: List<StudentApplicationJourney>,
        resumes: List<ResumeProfile>
    ): CareerReadinessScoreResult {
        // 1. Profile Completeness (max 25)
        val profileScore = (profile.profileStrengthScore * 0.25f).toInt().coerceIn(0, 25)

        // 2. Skills Taxonomy Score (max 25)
        val verifiedSkillCount = studentSkills.size
        val skillsScore = (verifiedSkillCount * 7).coerceAtMost(25)

        // 3. Experience & Resume Score (max 25)
        val resumeScore = if (resumes.isNotEmpty()) {
            val res = resumes.first()
            var s = 10
            if (res.projectsText.length > 20) s += 8
            if (res.certificationsText.length > 10) s += 7
            s
        } else 5

        // 4. Application Activity Score (max 25)
        val activeApplications = journeys.count { it.status != ApplicationJourneyStatus.DISCOVERED && it.status != ApplicationJourneyStatus.EXPIRED }
        val applicationScore = (activeApplications * 8).coerceAtMost(25)

        val totalScore = (profileScore + skillsScore + resumeScore + applicationScore).coerceIn(0, 100)

        val label = when {
            totalScore >= 80 -> "HIGH CAREER READINESS (JOB READY)"
            totalScore >= 60 -> "SOLID PROGRESS"
            totalScore >= 40 -> "BUILDING FOUNDATION"
            else -> "EARLY EXPLORATION STAGE"
        }

        val tips = mutableListOf<String>()
        if (studentSkills.size < 4) {
            tips.add("Add at least ${4 - studentSkills.size} more verified skills to your Career Profile.")
        }
        if (resumes.isEmpty() || resumes.first().projectsText.length < 20) {
            tips.add("Add detailed academic or technical projects in the Resume Builder.")
        }
        if (journeys.none { it.status == ApplicationJourneyStatus.SUBMITTED || it.status == ApplicationJourneyStatus.PREPARING }) {
            tips.add("Track and start preparing at least 1 scholarship or job application.")
        }
        if (profile.profileStrengthScore < 85) {
            tips.add("Complete remaining documents in Document Vault to boost profile readiness.")
        }

        return CareerReadinessScoreResult(
            scorePercentage = totalScore,
            ratingLabel = label,
            profileCompletenessScore = profileScore,
            skillsScore = skillsScore,
            experienceAndProjectScore = resumeScore,
            applicationActivityScore = applicationScore,
            actionableImprovementTips = if (tips.isEmpty()) listOf("Great job! Your profile and readiness indicators are excellent.") else tips
        )
    }
}
