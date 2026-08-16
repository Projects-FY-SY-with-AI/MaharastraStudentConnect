package com.example.data.models

import java.util.UUID

enum class OrganizationType(val displayName: String, val badgeColorHex: String) {
    COLLEGE("Affiliated College", "#1976D2"),
    UNIVERSITY("State / Public University", "#6A1B9A"),
    EMPLOYER("Enterprise Employer", "#00838F"),
    COMPANY("Tech / IT Company", "#0288D1"),
    STARTUP("DPIIT Recognized Startup", "#F57C00"),
    NGO("Registered NGO / Foundation", "#2E7D32"),
    SCHOLARSHIP_FOUNDATION("Scholarship Trust", "#C2185B"),
    EDUCATIONAL_TRUST("Educational Society & Trust", "#5E35B1"),
    TRAINING_PROVIDER("Govt / Private Training Provider", "#E65100"),
    SKILL_PROVIDER("Skill Development Institute", "#00695C"),
    GOVERNMENT_BODY("State / Central Govt Department", "#D84315"),
    OTHER("Verified Student Partner", "#455A64")
}

enum class OrganizationVerificationStatus(val label: String, val badgeColorHex: String) {
    UNVERIFIED("Unverified", "#757575"),
    PENDING("Pending Verification", "#F57C00"),
    UNDER_REVIEW("Under Manual Review", "#0288D1"),
    BASIC_VERIFIED("Basic Verified", "#388E3C"),
    OFFICIALLY_VERIFIED("Officially Verified", "#1B5E20"),
    REJECTED("Verification Rejected", "#C62828"),
    SUSPENDED("Account Suspended", "#B71C1C"),
    REVOKED("Verification Revoked", "#424242")
}

enum class VerificationLevel(val label: String, val description: String) {
    UNVERIFIED("Unverified", "Identity not yet reviewed by platform moderation."),
    PLATFORM_VERIFIED("Platform Verified", "Verified through official domain email, registration documents & contact audit."),
    OFFICIAL_SOURCE_VERIFIED("Official Source Verified", "Directly integrated with state government or university statutory records."),
    GOVERNMENT_AFFILIATED("Government / Statutory Body", "Official state department, Directorate (DTE/DHE) or state public university.")
}

enum class OrganizationCapability(val title: String, val description: String) {
    POST_JOB("Post Jobs", "Publish full-time entry level and graduate jobs"),
    POST_INTERNSHIP("Post Internships", "Publish paid summer and semester internships"),
    POST_EARN_AND_LEARN("Post Earn & Learn", "Publish campus and part-time student work"),
    POST_SCHOLARSHIP("Post Scholarships", "Publish trust grants and financial assistance"),
    POST_EVENT("Post Events", "Publish workshops, seminars, and technical conferences"),
    POST_COMPETITION("Post Competitions", "Publish hackathons, skill challenges, and contests"),
    POST_SKILL_PROGRAM("Post Skill Programs", "Publish vocational courses and certification tracks"),
    POST_COLLEGE_NOTICE("Post College Notices", "Publish official campus notices and timetables"),
    POST_DEPARTMENT_NOTICE("Post Department Notices", "Publish department specific updates"),
    POST_ADMISSION("Post Admissions", "Publish CAP round cutoffs and seat admissions"),
    VIEW_APPLICATIONS("View Applications", "Review student applications and shared resumes"),
    MANAGE_ORGANIZATION("Manage Organization", "Update organization profile, branding, and contact details"),
    MANAGE_TEAM("Manage Team", "Invite members and assign role-based permissions"),
    VIEW_ANALYTICS("View Analytics", "Access privacy-safe aggregate reach and application metrics")
}

enum class OrganizationRole(val title: String, val description: String) {
    OWNER("Owner", "Full administrative control, team management, and legal accountability"),
    ADMIN("Administrator", "Can publish opportunities, manage team members, and review applications"),
    PUBLISHER("Opportunity Publisher", "Can create, edit, and publish opportunities within allowed capabilities"),
    RECRUITER("Recruiter / Reviewer", "Can review incoming applications, update candidate status, and download consented resumes"),
    ANALYST("Analytics Viewer", "Can view privacy-safe aggregate match and reach metrics"),
    VIEWER("Read Only Viewer", "Can view published opportunities and organization profile")
}

enum class TrustLevel(val label: String, val badgeColorHex: String) {
    OFFICIAL_SOURCE("Official Government / University", "#2E7D32"),
    VERIFIED_ORGANIZATION("Verified Organization", "#1976D2"),
    PLATFORM_REVIEWED("Platform Reviewed", "#0288D1"),
    COMMUNITY_REPORTED("Community Sourced", "#F57C00"),
    UNVERIFIED("Unverified Listing", "#757575")
}

enum class OpportunityModerationStatus(val label: String, val badgeColorHex: String) {
    DRAFT("Draft Saved Locally", "#757575"),
    SUBMITTED("Submitted for Review", "#F57C00"),
    UNDER_REVIEW("Under Platform Moderation", "#0288D1"),
    APPROVED("Approved & Published", "#2E7D32"),
    PUBLISHED("Live & Active", "#1B5E20"),
    REJECTED("Changes Requested / Rejected", "#C62828"),
    FLAGGED("Flagged for Audit", "#E65100"),
    PAUSED("Temporarily Paused", "#616161"),
    EXPIRED("Deadline Expired", "#424242"),
    ARCHIVED("Archived", "#212121")
}

enum class RequirementTypeTag(val label: String) {
    MIN_QUALIFICATION("Minimum Qualification"),
    COURSE_ELIGIBILITY("Eligible Degree / Course"),
    SPECIFIC_SKILL("Required Technical / Functional Skill"),
    RESUME_REQUIRED("Updated Resume Required"),
    VAULT_DOCUMENT_TYPE("MahaDBT / State Vault Document"),
    STATEMENT_OF_PURPOSE("Statement of Purpose / Essay"),
    PORTFOLIO_LINK("Portfolio / GitHub URL"),
    CUSTOM_QUESTION("Specific Screening Question")
}

enum class RequirementMandatoryLevel(val label: String) {
    REQUIRED("Strictly Required"),
    OPTIONAL("Optional (Bonus)"),
    RECOMMENDED("Recommended")
}

data class OpportunityRequirementItem(
    val id: String = UUID.randomUUID().toString(),
    val typeTag: RequirementTypeTag,
    val title: String,
    val description: String = "",
    val mandatoryLevel: RequirementMandatoryLevel = RequirementMandatoryLevel.REQUIRED,
    val documentTypeRequired: String? = null,
    val specificSkillName: String? = null
)

data class Organization(
    val id: String,
    val organizationName: String,
    val legalName: String,
    val organizationType: OrganizationType,
    val description: String,
    val logoUrl: String? = null,
    val officialWebsite: String,
    val officialEmail: String,
    val officialPhone: String,
    val address: String,
    val state: String = "Maharashtra",
    val district: String,
    val city: String,
    val pincode: String,
    val verificationStatus: OrganizationVerificationStatus = OrganizationVerificationStatus.OFFICIALLY_VERIFIED,
    val verificationLevel: VerificationLevel = VerificationLevel.PLATFORM_VERIFIED,
    val verificationSource: String? = "Maharashtra Higher & Technical Directorate / Registrar",
    val verifiedAt: String? = "2026-01-15",
    val createdAt: Long = System.currentTimeMillis() - 864000000L,
    val updatedAt: Long = System.currentTimeMillis(),
    val accountStatus: String = "ACTIVE",
    val dataQualityStatus: String = "HEALTHY",
    val lastActivityAt: Long = System.currentTimeMillis(),
    val organizationOwnerUserId: String = "org_admin_01",
    val linkedCollegeId: String? = null,
    val allowedCapabilities: List<OrganizationCapability> = listOf(
        OrganizationCapability.POST_JOB,
        OrganizationCapability.POST_INTERNSHIP,
        OrganizationCapability.POST_EARN_AND_LEARN,
        OrganizationCapability.POST_SCHOLARSHIP,
        OrganizationCapability.POST_EVENT,
        OrganizationCapability.POST_COMPETITION,
        OrganizationCapability.VIEW_APPLICATIONS,
        OrganizationCapability.MANAGE_ORGANIZATION,
        OrganizationCapability.MANAGE_TEAM,
        OrganizationCapability.VIEW_ANALYTICS
    ),
    val activeOpportunityCount: Int = 3,
    val totalHiresCount: Int = 42,
    val studentRating: Double = 4.8
)

data class OrganizationMember(
    val id: String = UUID.randomUUID().toString(),
    val organizationId: String,
    val userId: String,
    val userName: String,
    val userEmail: String,
    val role: OrganizationRole = OrganizationRole.RECRUITER,
    val joinedAt: Long = System.currentTimeMillis(),
    val isInvited: Boolean = false,
    val invitedBy: String? = null
)

data class ApplicationConsent(
    val id: String = UUID.randomUUID().toString(),
    val applicationId: String,
    val opportunityId: String,
    val studentId: String,
    val organizationId: String,
    val consentedName: Boolean = true,
    val consentedEmail: Boolean = true,
    val consentedEducationSummary: Boolean = true,
    val consentedResume: Boolean = true,
    val consentedPhone: Boolean = false,
    val consentedPortfolio: Boolean = false,
    val consentedVaultDocumentIds: List<String> = emptyList(),
    val consentTimestamp: Long = System.currentTimeMillis()
)

data class OrganizationApplicationItem(
    val id: String = UUID.randomUUID().toString(),
    val opportunityId: String,
    val opportunityTitle: String,
    val opportunityType: OpportunityType = OpportunityType.INTERNSHIP,
    val organizationId: String = "",
    val studentId: String,
    val applicantName: String,
    val applicantEmail: String,
    val applicantPhone: String? = null,
    val educationSummary: String,
    val studentDistrict: String = "Pune",
    val matchPercentage: Int = 92,
    val resumeTitle: String? = null,
    val resumeSummary: String? = null,
    val sharedVaultDocumentNames: List<String> = emptyList(),
    val applicationNotes: String? = null,
    val status: ApplicationJourneyStatus = ApplicationJourneyStatus.SUBMITTED,
    val appliedAt: Long = System.currentTimeMillis() - 86400000L,
    val updatedAt: Long = System.currentTimeMillis()
)

data class OrganizationDashboardSummary(
    val activeOpportunities: Int = 5,
    val draftOpportunities: Int = 2,
    val underReviewOpportunities: Int = 1,
    val totalApplicationsReceived: Int = 38,
    val newApplicationsCount: Int = 8,
    val totalViews: Int = 1420,
    val totalSaves: Int = 186,
    val studentMatchesCount: Int = 340,
    val closingSoonCount: Int = 2,
    val itemsNeedAttention: Int = 3,
    val verificationStatus: OrganizationVerificationStatus = OrganizationVerificationStatus.OFFICIALLY_VERIFIED
)

data class OrganizationAnalytics(
    val totalImpressions: Int = 3800,
    val totalUniqueViews: Int = 1420,
    val totalSaves: Int = 186,
    val totalApplications: Int = 38,
    val conversionRatePercent: Double = 2.67,
    val topMatchingCourses: List<Pair<String, Int>> = listOf(
        "B.Sc. Computer Science" to 142,
        "B.Tech Computer Engineering" to 98,
        "BCA (Computer Applications)" to 64,
        "Diploma in Information Technology" to 36
    ),
    val topDistrictsReach: List<Pair<String, Int>> = listOf(
        "Pune" to 184,
        "Mumbai Suburban" to 82,
        "Chhatrapati Sambhajinagar" to 38,
        "Nagpur" to 24,
        "Kolhapur" to 12
    ),
    val topSkillsDemand: List<Pair<String, Int>> = listOf(
        "Python Programming" to 310,
        "Linux & Networking" to 240,
        "Cybersecurity Fundamentals" to 180,
        "SQL & Databases" to 145
    )
)

enum class ReportCategory(val displayName: String) {
    INCORRECT_INFO("Incorrect / Misleading Information"),
    EXPIRED_OPPORTUNITY("Expired Opportunity Still Listed"),
    FAKE_ORGANIZATION("Fake or Impersonating Organization"),
    FRAUD_SCAM("Fraud, Scam or Asking for Fees"),
    MISLEADING_SCHOLARSHIP("Misleading Scholarship Terms"),
    SPAM("Spam or Promotional Advertising"),
    INAPPROPRIATE_CONTENT("Inappropriate or Offensive Content"),
    DUPLICATE_LISTING("Duplicate Listing")
}

enum class ReportStatus(val label: String) {
    OPEN("Report Received"),
    UNDER_REVIEW("Under Investigation"),
    RESOLVED("Issue Resolved"),
    DISMISSED("Dismissed (False Report)"),
    ACTION_TAKEN("Action Taken (Listing Removed)")
}

data class ContentReport(
    val id: String = UUID.randomUUID().toString(),
    val targetOpportunityId: String,
    val targetOpportunityTitle: String,
    val targetOrganizationId: String,
    val targetOrganizationName: String,
    val reporterStudentIdAnon: String,
    val category: ReportCategory,
    val description: String,
    val status: ReportStatus = ReportStatus.OPEN,
    val createdAt: Long = System.currentTimeMillis(),
    val resolutionNotes: String? = null
)

data class OrganizationAuditLog(
    val id: String = UUID.randomUUID().toString(),
    val organizationId: String,
    val actorUserId: String,
    val actorName: String,
    val actionType: String,
    val targetResource: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)
