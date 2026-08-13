package com.example.data.models

import java.util.UUID

enum class WorkTypePreference(val label: String) {
    REMOTE("Remote"),
    HYBRID("Hybrid"),
    ONSITE("On-site"),
    FLEXIBLE("Flexible")
}

data class StudentCareerProfile(
    val studentId: String,
    val careerGoals: List<String> = emptyList(), // e.g., ["Software Engineer", "Cybersecurity Analyst"]
    val targetRoles: List<String> = emptyList(), // e.g., ["Junior Security Analyst", "Full Stack Developer"]
    val targetIndustries: List<String> = emptyList(), // e.g., ["IT Services", "Government", "Finance"]
    val preferredWorkTypes: List<WorkTypePreference> = listOf(WorkTypePreference.HYBRID, WorkTypePreference.REMOTE),
    val preferredLocations: List<String> = listOf("Pune", "Mumbai", "Nagpur", "Remote"),
    val salaryExpectation: String = "₹3.5 LPA - ₹6.0 LPA",
    val interestedInInternships: Boolean = true,
    val interestedInJobs: Boolean = true,
    val interestedInHigherEducation: Boolean = false,
    val interestedInGovtExams: Boolean = false
)

enum class SkillProficiencyLevel(val label: String, val levelNumber: Int) {
    BEGINNER("Beginner", 1),
    INTERMEDIATE("Intermediate", 2),
    ADVANCED("Advanced", 3),
    EXPERT("Expert", 4)
}

data class StudentSkillItem(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String,
    val skillName: String,
    val category: String, // Technology, Business, Creative, Academic
    val domain: String, // Cybersecurity, AI, Cloud, Marketing
    val proficiency: SkillProficiencyLevel = SkillProficiencyLevel.INTERMEDIATE,
    val isVerifiedByProjectOrCert: Boolean = false
)

data class ResumeProfile(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String,
    val title: String = "Default Targeted Resume",
    val fullName: String,
    val email: String,
    val phone: String,
    val location: String,
    val careerObjective: String,
    val educationSummary: String,
    val selectedSkills: List<String>,
    val projectsText: String,
    val certificationsText: String,
    val experienceText: String,
    val isPrimary: Boolean = true
)

enum class CalendarEventType(val label: String, val colorHex: String) {
    SCHOLARSHIP("Scholarship Deadline", "#D81B60"),
    APPLICATION_DEADLINE("Application Deadline", "#E65100"),
    INTERVIEW("Interview / Screening", "#1E88E5"),
    EXAM("Exam / Assessment", "#8E24AA"),
    GOVT_ANNOUNCEMENT("Govt Notice / Result", "#00897B"),
    PERSONAL_REMINDER("Personal Goal", "#3949AB")
}

data class StudentCalendarEvent(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String,
    val title: String,
    val category: CalendarEventType,
    val dateIso: String, // "YYYY-MM-DD"
    val timeText: String? = "11:59 PM",
    val relatedEntityId: String? = null,
    val relatedEntityType: String? = null,
    val description: String? = null,
    val isUrgent: Boolean = false,
    val isConflict: Boolean = false,
    val conflictNotes: String? = null
)

data class SkillGapResult(
    val targetRole: String,
    val studentStrengths: List<String>,
    val recommendedSkillGaps: List<String>,
    val rationaleMap: Map<String, String>
)

data class CareerRoadmapStep(
    val stepNumber: Int,
    val title: String,
    val subtitle: String,
    val skillsToBuild: List<String>,
    val recommendedActions: List<String>,
    val certificationsToConsider: List<String> = emptyList(),
    val isCompleted: Boolean = false
)

data class LearningRecommendation(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val provider: String,
    val category: String,
    val estimatedHours: String,
    val isFreeOrGovtSubsidized: Boolean = true,
    val recommendationRationale: String,
    val targetSkill: String,
    val url: String
)

data class ResumeMatchResult(
    val opportunityTitle: String,
    val matchPercentage: Int,
    val relevantStrengths: List<String>,
    val suggestedKeywordsToAdd: List<String>
)

class ResumeOpportunityMatcher {
    fun matchResumeToOpportunity(
        resume: ResumeProfile,
        opportunityTitle: String,
        requiredSkillsText: String
    ): ResumeMatchResult {
        val reqs = requiredSkillsText.lowercase().split(",").map { it.trim() }
        val resumeText = "${resume.selectedSkills.joinToString(" ")} ${resume.projectsText} ${resume.experienceText}".lowercase()
        val strengths = reqs.filter { resumeText.contains(it) }
        val gaps = reqs.filter { !resumeText.contains(it) }
        val pct = if (reqs.isNotEmpty()) ((strengths.size.toFloat() / reqs.size) * 100).toInt() else 80
        return ResumeMatchResult(
            opportunityTitle = opportunityTitle,
            matchPercentage = pct.coerceIn(50, 95),
            relevantStrengths = if (strengths.isEmpty()) listOf("Core Educational Background") else strengths,
            suggestedKeywordsToAdd = gaps
        )
    }
}
