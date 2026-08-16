package com.example.data.models

enum class OpportunityType(val displayName: String) {
    SCHOLARSHIP("Scholarship & Financial Aid"),
    COLLEGE_NOTICE("College Notice & Circular"),
    EXAM_NOTICE("Exam & Hall Ticket Notice"),
    PLACEMENT("Campus Placement"),
    JOB("Full-Time Job"),
    INTERNSHIP("Internship & Traineeship"),
    EARN_AND_LEARN("Earn & Learn Scheme"),
    PART_TIME_JOB("Part-Time Job"),
    COURSE_ADMISSION("Course Admission"),
    SKILL_PROGRAM("Skill Development Track"),
    CERTIFICATION("Technical Certification"),
    COMPETITION("Hackathon & Competition"),
    GOVERNMENT_SCHEME("Government Student Scheme"),
    EVENT("Workshop & Conference"),
    CAREER_RECOMMENDATION("Career Recommendation")
}

enum class UnifiedPriorityLevel {
    CRITICAL,
    URGENT,
    HIGH,
    MEDIUM,
    LOW
}

enum class OpportunityLifecycleState {
    DISCOVERED,
    VIEWED,
    SAVED,
    PLANNING_TO_APPLY,
    APPLIED,
    COMPLETED,
    DISMISSED,
    EXPIRED
}

data class UnifiedOpportunity(
    val id: String,
    val type: OpportunityType,
    val title: String,
    val description: String,
    val source: String,
    val sourceAuthority: String = "Official State Authority",
    val verificationStatus: SourceVerificationStatus = SourceVerificationStatus.VERIFIED,
    val confidenceLevel: DataConfidence = DataConfidence.HIGH,
    val publishedAt: String? = null,
    val updatedAt: String? = null,
    val deadline: String? = null,
    val location: String = "Maharashtra",
    val district: String? = "Pune",
    val taluka: String? = "Haveli",
    val college: String? = null,
    val university: String? = null,
    val department: String? = null,
    val course: String? = null,
    val semester: Int? = null,
    val academicYear: String? = "2026-2027",
    val requiredSkills: List<String> = emptyList(),
    val eligibility: List<String> = emptyList(),
    val actionRequired: String? = null,
    val applicationUrl: String = "https://mahadbt.maharashtra.gov.in",
    val image: String? = null,
    val relevanceScore: Int = 85,
    val priorityScore: Int = 75,
    val urgencyScore: Int = 50,
    val priorityLevel: UnifiedPriorityLevel = UnifiedPriorityLevel.HIGH,
    val matchReasons: List<String> = emptyList(),
    val missingRequirements: List<String> = emptyList(),
    val lifecycleState: OpportunityLifecycleState = OpportunityLifecycleState.DISCOVERED,
    val rawCategory: String = "",
    val estimatedBenefit: String? = null,
    val contactEmail: String? = null,
    val provenance: OpportunityProvenance = OpportunityProvenance(),
    val riskAssessment: OpportunityRiskAssessment = OpportunityRiskAssessment(opportunityId = id)
)
