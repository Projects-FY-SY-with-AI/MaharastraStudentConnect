package com.example.services.changes

import com.example.data.models.*
import java.security.MessageDigest
import java.util.UUID

enum class OpportunityChangeType(val title: String, val badgeColorHex: String) {
    DEADLINE_EXTENDED("⏰ Application Deadline Extended", "#2E7D32"),
    CLOSED_OR_EXPIRED("🚫 Application Closed / Expired", "#D32F2F"),
    STIPEND_UPDATED("💰 Benefit / Stipend Amount Updated", "#1565C0"),
    ELIGIBILITY_CHANGED("📋 Eligibility Criteria Modified", "#F57C00"),
    NEW_DOCUMENT_REQUIRED("📄 New Document Required", "#C2185B"),
    VENUE_OR_MODE_CHANGED("📍 Location / Work Mode Updated", "#00838F")
}

data class OpportunityChangeEvent(
    val id: String = UUID.randomUUID().toString(),
    val opportunityId: String,
    val opportunityTitle: String,
    val sourceName: String,
    val changeType: OpportunityChangeType,
    val fieldName: String,
    val oldValue: String,
    val newValue: String,
    val explanation: String,
    val detectedTimestamp: String = "14 Aug 2026, 10:00 AM",
    val affectedStudentIds: List<String> = emptyList(),
    val requiresStudentAction: Boolean = false
)

object DataChangeDetectorEngine {

    fun computeOpportunityFingerprint(opportunity: UnifiedOpportunity): String {
        val raw = "${opportunity.id}|${opportunity.deadline}|${opportunity.estimatedBenefit}|${opportunity.eligibility.joinToString(",")}|${opportunity.requiredSkills.joinToString(",")}|${opportunity.applicationUrl}"
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(raw.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }

    fun detectChanges(
        previous: UnifiedOpportunity,
        current: UnifiedOpportunity,
        affectedStudents: List<String> = listOf("stu_pune_101")
    ): List<OpportunityChangeEvent> {
        val events = mutableListOf<OpportunityChangeEvent>()

        // 1. Check Deadline
        val prevDeadline = previous.deadline
        val currDeadline = current.deadline
        if (prevDeadline != null && currDeadline != null && prevDeadline != currDeadline && prevDeadline.isNotBlank() && currDeadline.isNotBlank()) {
            events.add(
                OpportunityChangeEvent(
                    opportunityId = current.id,
                    opportunityTitle = current.title,
                    sourceName = current.source,
                    changeType = OpportunityChangeType.DEADLINE_EXTENDED,
                    fieldName = "deadline",
                    oldValue = prevDeadline,
                    newValue = currDeadline,
                    explanation = "Deadline updated on official source from $prevDeadline to $currDeadline.",
                    affectedStudentIds = affectedStudents,
                    requiresStudentAction = false
                )
            )
        }

        // 2. Check Benefit / Stipend
        val prevBenefit = previous.estimatedBenefit
        val currBenefit = current.estimatedBenefit
        if (prevBenefit != null && currBenefit != null && prevBenefit != currBenefit) {
            events.add(
                OpportunityChangeEvent(
                    opportunityId = current.id,
                    opportunityTitle = current.title,
                    sourceName = current.source,
                    changeType = OpportunityChangeType.STIPEND_UPDATED,
                    fieldName = "estimatedBenefit",
                    oldValue = prevBenefit,
                    newValue = currBenefit,
                    explanation = "Benefit amount updated from $prevBenefit to $currBenefit.",
                    affectedStudentIds = affectedStudents,
                    requiresStudentAction = false
                )
            )
        }

        // 3. Check Eligibility / Required Documents
        if (previous.eligibility.size != current.eligibility.size || previous.requiredSkills.size != current.requiredSkills.size) {
            events.add(
                OpportunityChangeEvent(
                    opportunityId = current.id,
                    opportunityTitle = current.title,
                    sourceName = current.source,
                    changeType = OpportunityChangeType.ELIGIBILITY_CHANGED,
                    fieldName = "eligibility",
                    oldValue = "${previous.eligibility.size} criteria",
                    newValue = "${current.eligibility.size} criteria",
                    explanation = "Eligibility rules or required documents updated on official portal. Please review prior to submitting application.",
                    affectedStudentIds = affectedStudents,
                    requiresStudentAction = true
                )
            )
        }

        return events
    }
}
