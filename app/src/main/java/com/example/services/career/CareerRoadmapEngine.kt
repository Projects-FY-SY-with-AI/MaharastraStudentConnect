package com.example.services.career

import com.example.data.models.CareerRoadmapStep
import com.example.data.models.LearningRecommendation
import com.example.data.models.StudentCareerProfile
import com.example.data.models.StudentSkillItem

class CareerRoadmapEngine {

    fun generateRoadmap(
        profile: StudentCareerProfile,
        studentSkills: List<StudentSkillItem>
    ): List<CareerRoadmapStep> {
        val primaryGoal = profile.careerGoals.firstOrNull() ?: "Software & IT Development"

        return listOf(
            CareerRoadmapStep(
                stepNumber = 1,
                title = "Strengthen Core Fundamentals",
                subtitle = "Build foundational knowledge in $primaryGoal",
                skillsToBuild = listOf("Linux Administration", "Python Programming", "SQL & Database Design"),
                recommendedActions = listOf(
                    "Complete basic hands-on lab exercises",
                    "Add core skills to your profile taxonomy"
                ),
                isCompleted = studentSkills.isNotEmpty()
            ),
            CareerRoadmapStep(
                stepNumber = 2,
                title = "Develop Specialized Skills & Projects",
                subtitle = "Apply tools to real-world practical scenarios",
                skillsToBuild = listOf("Network Security", "Web Application Security", "Docker Containerization"),
                recommendedActions = listOf(
                    "Build 2 practical portfolio projects",
                    "Publish project code on GitHub or college portfolio"
                ),
                certificationsToConsider = listOf("NPTEL Certificate in Computer Networks", "Google Cybersecurity Certificate")
            ),
            CareerRoadmapStep(
                stepNumber = 3,
                title = "Prepare Professional Resume & Profiles",
                subtitle = "Align resume with district & campus opportunities",
                skillsToBuild = listOf("Business English Communication", "Interview Preparation"),
                recommendedActions = listOf(
                    "Build targeted resume version in Resume Builder",
                    "Verify Document Vault files (Marksheets, Caste/Income certificates)"
                )
            ),
            CareerRoadmapStep(
                stepNumber = 4,
                title = "Apply & Track Internship Opportunities",
                subtitle = "Move from discovery to application tracking",
                skillsToBuild = listOf("Professional Problem Solving"),
                recommendedActions = listOf(
                    "Save and apply to verified Maharashtra district internships",
                    "Track application status in My Journey center"
                )
            )
        )
    }
}
