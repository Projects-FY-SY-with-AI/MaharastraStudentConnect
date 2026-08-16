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
) {
    val title: String get() = name
    val amount: String get() = estimatedBenefit
    val isEligible: Boolean get() = matchPercentage >= 60
}

data class Opportunity(
    val id: String,
    val title: String,
    val organization: String = "Verified Organization",
    val district: String = "Pune",
    val taluka: String = "Haveli",
    val location: String = "Pune",
    val distanceKm: Double = 0.0,
    val category: String = "Internship", // Part-Time Job, Campus Work, Internship, Freelance, Teaching/Tutoring, Event Work, Research Assistant, NGO/Volunteer
    val workType: String = "Hybrid", // On-site, Hybrid, Remote
    val earnings: String = "₹12,000 / Month",
    val requiredSkills: List<String> = emptyList(),
    val duration: String = "3 Months",
    val matchPercentage: Int = 85,
    val postedTime: String = "Just now",
    val applicantCount: Int = 0,
    val description: String = "",
    val contactEmail: String = "apply@opportunity.org.in",
    val source: String = organization,
    val timeCommitment: String = "15-20 hrs/week",
    val isVerified: Boolean = true,
    val isOfficialGovt: Boolean = false,
    val isTrustGrant: Boolean = false,
    val tags: List<String> = emptyList(),
    val opportunityType: OpportunityType = OpportunityType.INTERNSHIP,
    val organizationId: String? = null,
    val provenance: OpportunityProvenance = OpportunityProvenance(
        organizationName = organization,
        organizationId = organizationId,
        sourceName = organization,
        trustLevel = if (isOfficialGovt) OpportunityTrustLevel.OFFICIAL_SOURCE else if (isVerified) OpportunityTrustLevel.DIRECT_VERIFIED else OpportunityTrustLevel.PLATFORM_CURATED
    ),
    val riskAssessment: OpportunityRiskAssessment = OpportunityRiskAssessment(opportunityId = id)
) {
    val organizationName: String get() = organization
    val company: String get() = organization
    val stipendOrSalary: String get() = earnings
    val type: String get() = category
    val matchScore: Int get() = matchPercentage
}
