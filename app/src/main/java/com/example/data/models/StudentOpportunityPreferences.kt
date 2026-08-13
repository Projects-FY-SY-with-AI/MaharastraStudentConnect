package com.example.data.models

data class JobPreferences(
    val preferredJobTypes: List<String> = listOf("Internship", "Part-time", "Campus job"),
    val preferredWorkModes: List<String> = listOf("Hybrid", "On-site", "Remote"),
    val preferredLocationScope: String = "My current district", // "My current district", "Maharashtra", "India", "Remote only"
    val preferredDistrict: String = "Pune",
    val minimumStipendMonthly: Int = 5000,
    val availabilityStatus: String = "Available immediately" // "Available immediately", "Available after exams", "Available from date"
)

data class StudentOpportunityPreferences(
    val openToJobs: Boolean = true,
    val openToInternships: Boolean = true,
    val openToPartTimeWork: Boolean = true,
    val openToEarnAndLearn: Boolean = true,
    val openToRemoteOpportunities: Boolean = true,
    val openToLocalOpportunities: Boolean = true,
    val openToSkillPrograms: Boolean = true,
    val openToCompetitions: Boolean = true,
    val openToCareerRecommendations: Boolean = true,
    val jobPreferences: JobPreferences = JobPreferences(),
    val preferVerifiedSourcesOnly: Boolean = true,
    val includeLikelyVerifiedSources: Boolean = true,
    val showPrivateNgoScholarships: Boolean = true,
    val showOpportunitiesOutsideDistrict: Boolean = true
)
