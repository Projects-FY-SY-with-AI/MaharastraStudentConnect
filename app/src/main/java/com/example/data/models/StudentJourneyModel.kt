package com.example.data.models

import java.util.UUID

enum class ApplicationJourneyStatus(val label: String, val badgeColorHex: String) {
    DISCOVERED("Discovered", "#757575"),
    SAVED("Saved", "#1976D2"),
    RESEARCHING("Researching", "#0288D1"),
    PREPARING("Preparing", "#F57C00"),
    APPLICATION_STARTED("Application Started", "#EF6C00"),
    READY_TO_APPLY("Ready to Apply", "#2E7D32"),
    SUBMITTED("Submitted", "#00838F"),
    UNDER_REVIEW("Under Review", "#1565C0"),
    DOCUMENT_VERIFICATION("Document Verification", "#6A1B9A"),
    SHORTLISTED("Shortlisted", "#7B1FA2"),
    INTERVIEW("Interview", "#C2185B"),
    WAITLISTED("Waitlisted", "#D84315"),
    SELECTED("Selected", "#2E7D32"),
    COMPLETED("Completed", "#2E7D32"),
    REJECTED("Rejected", "#C62828"),
    EXPIRED("Expired", "#616161"),
    WITHDRAWN("Withdrawn", "#757575")
}

enum class JourneyCategory(val label: String) {
    SCHOLARSHIP("Scholarship"),
    JOB("Job"),
    INTERNSHIP("Internship"),
    COLLEGE_ADMISSION("College Admission"),
    COMPETITION("Skill Competition"),
    EXAM("Entrance Exam")
}

enum class RequirementType(val label: String) {
    PROFILE_DATA("Profile Field"),
    ACADEMIC_MARKS("Academic Marks"),
    MAHADBT_DOCUMENT("MahaDBT Verified Document"),
    CUSTOM_FILE("Custom Document Upload"),
    STATEMENT_OF_PURPOSE("SOP / Essay"),
    FEES_PAYMENT("Fee Receipt / Payment"),
    INTERVIEW_PREP("Interview Preparation")
}

enum class RequirementStatus(val label: String) {
    NOT_STARTED("Not Started"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    VERIFIED_FROM_VAULT("Verified via Vault"),
    FAILED_VALIDATION("Failed Validation")
}

data class ApplicationRequirement(
    val id: String = UUID.randomUUID().toString(),
    val applicationId: String,
    val type: RequirementType,
    val title: String,
    val description: String,
    val isRequired: Boolean = true,
    val status: RequirementStatus = RequirementStatus.NOT_STARTED,
    val matchingVaultDocumentId: String? = null
)

data class ApplicationTimelineEvent(
    val id: String = UUID.randomUUID().toString(),
    val applicationId: String,
    val title: String,
    val dateIso: String,
    val description: String,
    val isCompleted: Boolean = false,
    val isImportant: Boolean = false
)

data class StudentApplicationJourney(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String,
    val opportunityId: String,
    val opportunityTitle: String,
    val opportunityType: JourneyCategory,
    val organizationName: String,
    val status: ApplicationJourneyStatus = ApplicationJourneyStatus.DISCOVERED,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val deadline: String? = null,
    val applicationUrl: String? = null,
    val referenceNumber: String? = null,
    val notes: String? = null,
    val nextAction: String? = null,
    val nextActionDate: String? = null,
    val completionPercentage: Int = 0,
    val resultOutcome: String? = null,
    val resultDate: String? = null,
    val isActionRequired: Boolean = false
)

data class ApplicationNote(
    val id: String = UUID.randomUUID().toString(),
    val applicationId: String,
    val studentId: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
