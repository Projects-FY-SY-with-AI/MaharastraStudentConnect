package com.example.services.organization

import com.example.data.models.*

class ContentModerationEngine(
    private val riskEngine: OpportunityRiskEngine = OpportunityRiskEngine(),
    private val deduplicationEngine: OpportunityDeduplicationEngine = OpportunityDeduplicationEngine()
) {

    fun moderateSubmission(
        opportunity: UnifiedOpportunity,
        existingOpportunities: List<UnifiedOpportunity>,
        isPublisherVerified: Boolean
    ): Pair<ContentModerationState, String> {
        // Step 1: Risk Assessment
        val risk = riskEngine.evaluateRisk(
            title = opportunity.title,
            description = opportunity.description,
            organizationName = opportunity.source,
            contactEmail = opportunity.contactEmail,
            applicationUrl = opportunity.applicationUrl,
            isDirectVerified = isPublisherVerified,
            opportunityId = opportunity.id
        )

        if (risk.riskLevel == OpportunityRiskLevel.RESTRICTED) {
            return ContentModerationState.RESTRICTED to "Blocked: ${risk.signals.firstOrNull()?.description ?: "Violates platform safety policies"}"
        }

        if (risk.riskLevel == OpportunityRiskLevel.HIGH_RISK) {
            return ContentModerationState.PENDING_REVIEW to "Held for moderator verification due to safety flags."
        }

        // Step 2: Duplicate check
        val deduplication = deduplicationEngine.evaluateDuplicate(opportunity, existingOpportunities)
        if (deduplication.state == DeduplicationState.CONFIRMED_DUPLICATE) {
            return ContentModerationState.AUTO_APPROVED to "Merged with existing canonical listing (${deduplication.canonicalOpportunityId})."
        }

        // Step 3: Publisher Trust Check
        if (isPublisherVerified && risk.riskLevel == OpportunityRiskLevel.SAFE) {
            return ContentModerationState.AUTO_APPROVED to "Auto-approved from verified institutional publisher."
        }

        return ContentModerationState.PUBLISHED to "Published after automated safety checks passed."
    }
}
