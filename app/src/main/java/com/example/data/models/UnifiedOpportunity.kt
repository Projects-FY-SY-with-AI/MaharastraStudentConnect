package com.example.data.models

enum class OpportunityType {
    SCHOLARSHIP,
    COLLEGE_NOTICE,
    EXAM_NOTICE,
    PLACEMENT,
    INTERNSHIP,
    EARN_AND_LEARN,
    PART_TIME_JOB,
    COURSE_ADMISSION,
    SKILL_PROGRAM,
    CERTIFICATION,
    COMPETITION,
    GOVERNMENT_SCHEME,
    EVENT,
    CAREER_RECOMMENDATION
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
    val applicationUrl: String = "https://mahasconnect.gov.in",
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
    val contactEmail: String? = null
)
