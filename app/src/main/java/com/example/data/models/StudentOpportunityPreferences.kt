package com.example.data.models

enum class OpenToWorkState(val displayName: String, val badgeColorHex: String) {
    ACTIVELY_LOOKING("🟢 Actively Looking for Opportunities", "#2E7D32"),
    OPEN_TO_OPPORTUNITIES("🟡 Open to Opportunities (Passive)", "#F57C00"),
    NOT_CURRENTLY_LOOKING("⚪ Not Currently Looking", "#757575")
}

data class JobPreferences(
    val preferredJobTypes: List<String> = listOf("Internship", "Part-time", "Campus job", "Full-time Graduate"),
    val preferredWorkModes: List<String> = listOf("Hybrid", "On-site", "Remote"),
    val preferredLocationScope: String = "Maharashtra", // "My current district", "Maharashtra", "India", "Remote only"
    val preferredDistrict: String = "Pune",
    val minimumStipendMonthly: Int = 5000,
    val availabilityStatus: String = "Available immediately", // "Available immediately", "Available after exams", "Available from date"
    val openToWorkState: OpenToWorkState = OpenToWorkState.ACTIVELY_LOOKING
)

data class StudentOpportunityPreferences(
    val openToJobs: Boolean = true,
    val openToInternships: Boolean = true,
    val openToPartTimeWork: Boolean = true,
    val openToGraduateRoles: Boolean = true,
    val openToEarnAndLearn: Boolean = true,
    val openToRemoteOpportunities: Boolean = true,
    val openToHybridOpportunities: Boolean = true,
    val openToLocalOpportunities: Boolean = true,
    val openToRelocation: Boolean = true,
    val openToSkillPrograms: Boolean = true,
    val openToCompetitions: Boolean = true,
    val openToCareerRecommendations: Boolean = true,
    val jobPreferences: JobPreferences = JobPreferences(),
    val preferVerifiedSourcesOnly: Boolean = true,
    val includeLikelyVerifiedSources: Boolean = true,
    val showPrivateNgoScholarships: Boolean = true,
    val showOpportunitiesOutsideDistrict: Boolean = true,
    val enableStrictFilter: Boolean = false // If false, preferences influence ranking rather than hard-blocking
)

