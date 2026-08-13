package com.example.data.models

enum class SkillLevel {
    BEGINNER,
    BASIC,
    INTERMEDIATE,
    ADVANCED,
    EXPERT
}

data class SkillTaxonomyNode(
    val id: String,
    val name: String,
    val category: String, // "Technology", "Business", "Creative", "Academic", "Soft Skills", "Other"
    val subCategory: String, // e.g. "Cybersecurity", "Programming Languages", "Cloud Computing"
    val aliases: List<String> = emptyList(),
    val popularInCourses: List<String> = emptyList(), // e.g. ["B.Sc CS", "B.Tech IT"]
    val DemandLevel: String = "High Demand",
    val description: String
)

data class StudentSkillEntry(
    val node: SkillTaxonomyNode,
    val level: SkillLevel = SkillLevel.INTERMEDIATE,
    val monthsOfExperience: Int = 6,
    val verifiedByAssessment: Boolean = false
)
