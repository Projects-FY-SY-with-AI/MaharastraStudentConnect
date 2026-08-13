package com.example.services.career

import com.example.data.models.LearningRecommendation
import com.example.data.models.StudentCareerProfile
import com.example.data.models.StudentSkillItem

class LearningRecommendationEngine {

    fun generateRecommendations(
        profile: StudentCareerProfile,
        studentSkills: List<StudentSkillItem>,
        gaps: List<String>
    ): List<LearningRecommendation> {
        val recs = mutableListOf<LearningRecommendation>()

        gaps.forEach { gap ->
            when (gap.lowercase()) {
                "linux administration" -> recs.add(
                    LearningRecommendation(
                        title = "Linux Command Line & System Administration",
                        provider = "SWAYAM / NPTEL (Govt of India)",
                        category = "Technology",
                        estimatedHours = "12 Hours (4 Weeks)",
                        isFreeOrGovtSubsidized = true,
                        recommendationRationale = "Essential for Cybersecurity Analyst and Linux System Admin roles.",
                        targetSkill = gap,
                        url = "https://swayam.gov.in"
                    )
                )
                "network security", "network security & firewalls" -> recs.add(
                    LearningRecommendation(
                        title = "Computer Networks & Security Fundamentals",
                        provider = "IIT Kharagpur / NPTEL",
                        category = "Cybersecurity",
                        estimatedHours = "20 Hours (8 Weeks)",
                        isFreeOrGovtSubsidized = true,
                        recommendationRationale = "Builds foundational knowledge required for SOC Analyst interviews.",
                        targetSkill = gap,
                        url = "https://nptel.ac.in"
                    )
                )
                "soc operations & siem" -> recs.add(
                    LearningRecommendation(
                        title = "Hands-on SIEM & Incident Response Lab",
                        provider = "MahaSkill Digital Academy",
                        category = "Cybersecurity",
                        estimatedHours = "15 Hours",
                        isFreeOrGovtSubsidized = true,
                        recommendationRationale = "Practical SOC lab training subsidized under Maharashtra Skill Mission.",
                        targetSkill = gap,
                        url = "https://kaushalya.mahasarkar.co.in"
                    )
                )
                else -> recs.add(
                    LearningRecommendation(
                        title = "Foundational Course in $gap",
                        provider = "Infosys Springboard / Govt E-Learning",
                        category = "Skill Enhancement",
                        estimatedHours = "10 Hours",
                        isFreeOrGovtSubsidized = true,
                        recommendationRationale = "Recommended to close identified skill gap for target role ${profile.targetRoles.firstOrNull() ?: ""}.",
                        targetSkill = gap,
                        url = "https://springboard.infosys.com"
                    )
                )
            }
        }

        if (recs.isEmpty()) {
            recs.add(
                LearningRecommendation(
                    title = "Advanced Software Engineering & System Architecture",
                    provider = "IIT Bombay / NPTEL",
                    category = "Advanced Technology",
                    estimatedHours = "24 Hours",
                    isFreeOrGovtSubsidized = true,
                    recommendationRationale = "You have met primary role skill requirements! Build domain expertise.",
                    targetSkill = "System Design",
                    url = "https://nptel.ac.in"
                )
            )
        }

        return recs
    }
}
