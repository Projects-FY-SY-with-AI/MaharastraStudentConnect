package com.example.services.organization

import com.example.data.models.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class AggregateMatchAudience(
    val estimatedDistrictMatches: Int,
    val estimatedStatewideMatches: Int,
    val estimatedRemoteEligible: Int,
    val topMatchingCourseSample: List<String>,
    val privacyComplianceStatement: String = "Audience preview provides strictly aggregated counts. Student identities, personal contact details, and private vault records are never exposed to publishers prior to explicit application consent."
)

data class ModerationResult(
    val isApproved: Boolean,
    val initialStatus: OpportunityModerationStatus,
    val flags: List<String>,
    val suggestedTrustLevel: TrustLevel
)

class OrganizationIntelligenceEngine {

    /**
     * Estimates audience size safely using aggregated statistical distribution
     * without querying or leaking individual student records or identities.
     */
    fun calculateAggregateMatchPreview(
        opportunityType: OpportunityType,
        selectedDistrict: String?,
        requiredSkills: List<String>,
        eligibleCourses: List<String>,
        workMode: String
    ): AggregateMatchAudience {
        val baseDistrictCount = when {
            selectedDistrict.equals("Pune", ignoreCase = true) -> 240
            selectedDistrict.equals("Mumbai Suburban", ignoreCase = true) -> 310
            selectedDistrict.equals("Nagpur", ignoreCase = true) -> 130
            selectedDistrict.equals("Chhatrapati Sambhajinagar", ignoreCase = true) -> 95
            else -> 60
        }

        val courseFactor = if (eligibleCourses.isEmpty()) 2.5 else 1.2
        val skillFactor = if (requiredSkills.isEmpty()) 1.5 else (1.0 - (requiredSkills.size * 0.05).coerceAtMost(0.3))

        val distEstimate = (baseDistrictCount * courseFactor * skillFactor).toInt().coerceAtLeast(15)
        val stateEstimate = (distEstimate * 5.8).toInt()
        val remoteEstimate = if (workMode.equals("Remote", ignoreCase = true) || workMode.equals("Hybrid", ignoreCase = true)) {
            (stateEstimate * 2.6).toInt()
        } else {
            0
        }

        val courses = if (eligibleCourses.isNotEmpty()) eligibleCourses.take(3) else listOf("B.Sc. Computer Science", "B.Tech Computer Engineering", "BCA")

        return AggregateMatchAudience(
            estimatedDistrictMatches = distEstimate,
            estimatedStatewideMatches = stateEstimate,
            estimatedRemoteEligible = remoteEstimate,
            topMatchingCourseSample = courses
        )
    }

    /**
     * Validates that an organization holds the appropriate capability to publish a given opportunity type.
     */
    fun checkCapabilityAuthorization(
        organization: Organization,
        opportunityType: OpportunityType
    ): Boolean {
        if (organization.verificationStatus == OrganizationVerificationStatus.SUSPENDED ||
            organization.verificationStatus == OrganizationVerificationStatus.REJECTED ||
            organization.verificationStatus == OrganizationVerificationStatus.REVOKED
        ) {
            return false
        }

        val requiredCapability = when (opportunityType) {
            OpportunityType.JOB, OpportunityType.PLACEMENT, OpportunityType.PART_TIME_JOB -> OrganizationCapability.POST_JOB
            OpportunityType.INTERNSHIP -> OrganizationCapability.POST_INTERNSHIP
            OpportunityType.EARN_AND_LEARN -> OrganizationCapability.POST_EARN_AND_LEARN
            OpportunityType.SCHOLARSHIP -> OrganizationCapability.POST_SCHOLARSHIP
            OpportunityType.EVENT -> OrganizationCapability.POST_EVENT
            OpportunityType.COMPETITION -> OrganizationCapability.POST_COMPETITION
            OpportunityType.SKILL_PROGRAM, OpportunityType.CERTIFICATION -> OrganizationCapability.POST_SKILL_PROGRAM
            OpportunityType.COLLEGE_NOTICE, OpportunityType.EXAM_NOTICE -> OrganizationCapability.POST_COLLEGE_NOTICE
            OpportunityType.COURSE_ADMISSION -> OrganizationCapability.POST_ADMISSION
            else -> OrganizationCapability.POST_JOB
        }

        return organization.allowedCapabilities.contains(requiredCapability)
    }

    /**
     * Automated policy and safety inspection for newly submitted opportunities.
     */
    fun evaluateOpportunityModeration(
        organization: Organization,
        title: String,
        description: String,
        applicationUrl: String,
        deadlineString: String?
    ): ModerationResult {
        val flags = mutableListOf<String>()

        if (title.length < 5) {
            flags.add("Title is too brief to provide meaningful information.")
        }
        if (description.length < 30) {
            flags.add("Description requires more comprehensive details regarding scope and eligibility.")
        }
        if (!applicationUrl.startsWith("http://") && !applicationUrl.startsWith("https://")) {
            flags.add("Application link must be a valid secured URL starting with https://")
        }

        val lowerDesc = description.lowercase()
        if (lowerDesc.contains("pay fee to apply") || lowerDesc.contains("registration charges") || lowerDesc.contains("deposit required")) {
            flags.add("Strict Platform Policy Violation: Paid registration fees for jobs/internships are prohibited.")
        }

        val suggestedTrustLevel = when (organization.verificationLevel) {
            VerificationLevel.GOVERNMENT_AFFILIATED -> TrustLevel.OFFICIAL_SOURCE
            VerificationLevel.OFFICIAL_SOURCE_VERIFIED, VerificationLevel.PLATFORM_VERIFIED -> TrustLevel.VERIFIED_ORGANIZATION
            else -> if (flags.isEmpty()) TrustLevel.PLATFORM_REVIEWED else TrustLevel.UNVERIFIED
        }

        val isApproved = flags.isEmpty() && organization.verificationStatus == OrganizationVerificationStatus.OFFICIALLY_VERIFIED
        val initialStatus = when {
            flags.any { it.contains("Policy Violation") } -> OpportunityModerationStatus.REJECTED
            flags.isNotEmpty() -> OpportunityModerationStatus.UNDER_REVIEW
            organization.verificationStatus == OrganizationVerificationStatus.OFFICIALLY_VERIFIED -> OpportunityModerationStatus.APPROVED
            else -> OpportunityModerationStatus.SUBMITTED
        }

        return ModerationResult(
            isApproved = isApproved,
            initialStatus = initialStatus,
            flags = flags,
            suggestedTrustLevel = suggestedTrustLevel
        )
    }
}
