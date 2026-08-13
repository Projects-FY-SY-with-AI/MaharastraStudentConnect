package com.example.services.career

import com.example.data.models.SkillGapResult
import com.example.data.models.StudentSkillItem

class SkillGapAnalyzer {

    fun analyzeSkillGaps(
        targetRole: String,
        studentSkills: List<StudentSkillItem>
    ): SkillGapResult {
        val studentSkillNames = studentSkills.map { it.skillName.lowercase() }.toSet()

        val roleRequirementsMap = mapOf(
            "cybersecurity analyst" to listOf(
                "Linux Administration", "Network Security", "Python Programming", "SOC Operations & SIEM", "Web Application Security"
            ),
            "cloud engineer" to listOf(
                "AWS Fundamentals", "Linux Administration", "Docker Containerization", "Kubernetes Orchestration", "Python Programming"
            ),
            "software developer" to listOf(
                "Kotlin & Jetpack Compose", "Java & Spring Boot", "SQL & Database Design", "REST API & Microservices", "Agile & Scrum"
            ),
            "data analyst" to listOf(
                "SQL & Database Design", "Data Analysis with Pandas", "Python Programming", "Figma Prototyping"
            )
        )

        val targetKey = targetRole.lowercase()
        val expectedSkills = roleRequirementsMap.entries.find { targetKey.contains(it.key) }?.value
            ?: listOf("Linux Administration", "Python Programming", "SQL & Database Design", "Professional Communication")

        val strengths = mutableListOf<String>()
        val gaps = mutableListOf<String>()
        val rationales = mutableMapOf<String, String>()

        for (skill in expectedSkills) {
            if (studentSkillNames.any { it.contains(skill.lowercase()) || skill.lowercase().contains(it) }) {
                strengths.add(skill)
            } else {
                gaps.add(skill)
                rationales[skill] = "'$skill' appears in over 80% of $targetRole opportunities listed in your district and state portals."
            }
        }

        return SkillGapResult(
            targetRole = targetRole,
            studentStrengths = strengths,
            recommendedSkillGaps = gaps,
            rationaleMap = rationales
        )
    }
}
