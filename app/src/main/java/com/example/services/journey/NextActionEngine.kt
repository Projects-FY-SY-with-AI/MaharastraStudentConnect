package com.example.services.journey

import com.example.data.models.*

enum class NextActionPriority {
    CRITICAL,
    HIGH,
    MEDIUM,
    LOW
}

data class NextActionRecommendation(
    val title: String,
    val description: String,
    val deadlineText: String?,
    val priority: NextActionPriority,
    val targetScreenTab: String
)

class NextActionEngine {

    fun determineNextAction(
        journey: StudentApplicationJourney,
        checklist: List<ApplicationRequirement>
    ): NextActionRecommendation {
        val pendingReq = checklist.find { it.status != RequirementStatus.COMPLETED && it.status != RequirementStatus.VERIFIED_FROM_VAULT }

        if (pendingReq != null) {
            return NextActionRecommendation(
                title = "Complete Requirement: ${pendingReq.title}",
                description = pendingReq.description,
                deadlineText = journey.deadline,
                priority = NextActionPriority.HIGH,
                targetScreenTab = "PROFILE"
            )
        }

        return when (journey.status) {
            ApplicationJourneyStatus.DISCOVERED, ApplicationJourneyStatus.SAVED -> NextActionRecommendation(
                title = "Review Eligibility & Start Application",
                description = "You meet basic criteria. Start gathering required documents.",
                deadlineText = journey.deadline,
                priority = NextActionPriority.MEDIUM,
                targetScreenTab = "APPLICATION_DETAIL"
            )
            ApplicationJourneyStatus.PREPARING, ApplicationJourneyStatus.READY_TO_APPLY -> NextActionRecommendation(
                title = "Submit Official Application",
                description = "All documents and profile requirements are verified! Submit on MahaDBT / Portal.",
                deadlineText = journey.deadline,
                priority = NextActionPriority.CRITICAL,
                targetScreenTab = "APPLICATION_DETAIL"
            )
            ApplicationJourneyStatus.SUBMITTED, ApplicationJourneyStatus.UNDER_REVIEW -> NextActionRecommendation(
                title = "Track Application Reference Status",
                description = "Check official portal for updates or scrutiny comments.",
                deadlineText = journey.nextActionDate,
                priority = NextActionPriority.LOW,
                targetScreenTab = "APPLICATION_DETAIL"
            )
            ApplicationJourneyStatus.INTERVIEW -> NextActionRecommendation(
                title = "Prepare for Technical Screening Interview",
                description = "Review targeted resume, core subject concepts, and project notes.",
                deadlineText = journey.nextActionDate,
                priority = NextActionPriority.CRITICAL,
                targetScreenTab = "RESUME_BUILDER"
            )
            else -> NextActionRecommendation(
                title = "Keep Journey Notes Updated",
                description = "Log any correspondence or updates for future reference.",
                deadlineText = null,
                priority = NextActionPriority.LOW,
                targetScreenTab = "APPLICATION_DETAIL"
            )
        }
    }
}
