package com.example.data.models

data class Scholarship(
    val id: String,
    val name: String,
    val provider: String,
    val categoryTag: String, // Government, Category Based, Merit Based, Income Based, Women, Disability Support, Minority Programs
    val matchPercentage: Int,
    val estimatedBenefit: String,
    val deadline: String,
    val maxIncome: String = "",
    val minPercentage: Double = 0.0,
    val requiredDocuments: List<String>,
    val whyYouMatch: List<String>,
    val missingInfo: List<String> = emptyList(),
    val description: String,
    val applicationSteps: List<String> = listOf(
        "Register on MahaDBT / Portal with Aadhaar",
        "Upload required certificates (Income, Caste, Marksheets)",
        "Select your College and Course details",
        "Submit application to College Principal Verification Desk"
    )
)

data class Opportunity(
    val id: String,
    val title: String,
    val organization: String,
    val district: String,
    val taluka: String,
    val location: String,
    val distanceKm: Double,
    val category: String, // Part-Time Job, Campus Work, Internship, Freelance, Teaching/Tutoring, Event Work, Research Assistant, NGO/Volunteer
    val workType: String, // On-site, Hybrid, Remote
    val earnings: String,
    val requiredSkills: List<String>,
    val duration: String,
    val matchPercentage: Int,
    val postedTime: String,
    val applicantCount: Int,
    val description: String,
    val contactEmail: String = "apply@opportunity.org.in"
)
