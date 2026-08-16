package com.example.services.organization

import com.example.data.models.*

class OpportunityChangeDetectionEngine {

    fun detectChanges(
        oldOpp: UnifiedOpportunity,
        newOpp: UnifiedOpportunity
    ): List<OpportunityVersion> {
        val versions = mutableListOf<OpportunityVersion>()

        if (oldOpp.deadline != newOpp.deadline && !newOpp.deadline.isNullOrBlank()) {
            versions.add(
                OpportunityVersion(
                    opportunityId = oldOpp.id,
                    changedField = "deadline",
                    oldValue = oldOpp.deadline ?: "N/A",
                    newValue = newOpp.deadline ?: "N/A",
                    impactLevel = ChangeImpactLevel.CRITICAL,
                    impactSummary = "Deadline changed from ${oldOpp.deadline} to ${newOpp.deadline}."
                )
            )
        }

        if (oldOpp.estimatedBenefit != newOpp.estimatedBenefit && !newOpp.estimatedBenefit.isNullOrBlank()) {
            versions.add(
                OpportunityVersion(
                    opportunityId = oldOpp.id,
                    changedField = "estimatedBenefit",
                    oldValue = oldOpp.estimatedBenefit ?: "N/A",
                    newValue = newOpp.estimatedBenefit ?: "N/A",
                    impactLevel = ChangeImpactLevel.HIGH,
                    impactSummary = "Stipend/Compensation updated to ${newOpp.estimatedBenefit}."
                )
            )
        }

        if (oldOpp.applicationUrl != newOpp.applicationUrl && newOpp.applicationUrl.isNotBlank()) {
            versions.add(
                OpportunityVersion(
                    opportunityId = oldOpp.id,
                    changedField = "applicationUrl",
                    oldValue = oldOpp.applicationUrl,
                    newValue = newOpp.applicationUrl,
                    impactLevel = ChangeImpactLevel.CRITICAL,
                    impactSummary = "Official application link was updated."
                )
            )
        }

        if (oldOpp.requiredSkills != newOpp.requiredSkills) {
            versions.add(
                OpportunityVersion(
                    opportunityId = oldOpp.id,
                    changedField = "requiredSkills",
                    oldValue = oldOpp.requiredSkills.joinToString(),
                    newValue = newOpp.requiredSkills.joinToString(),
                    impactLevel = ChangeImpactLevel.MEDIUM,
                    impactSummary = "Required skills updated to include: ${newOpp.requiredSkills.take(3).joinToString()}."
                )
            )
        }

        return versions
    }
}
