package com.example.data.models

enum class DeadlineGroup {
    TODAY,
    TOMORROW,
    CRITICAL_THIS_WEEK,
    NEXT_WEEK,
    UPCOMING,
    NO_DEADLINE
}

data class DeadlineTimelineItem(
    val opportunityId: String,
    val title: String,
    val type: OpportunityType,
    val deadlineText: String,
    val group: DeadlineGroup,
    val priorityLevel: UnifiedPriorityLevel,
    val sourceName: String
)

object DeadlineIntelligenceService {

    fun buildTimeline(opportunities: List<UnifiedOpportunity>): Map<DeadlineGroup, List<DeadlineTimelineItem>> {
        val items = opportunities.mapNotNull { opp ->
            val deadlineStr = opp.deadline ?: return@mapNotNull null
            val group = when {
                deadlineStr.contains("Today", ignoreCase = true) || deadlineStr.contains("13 Aug", ignoreCase = true) -> DeadlineGroup.TODAY
                deadlineStr.contains("Tomorrow", ignoreCase = true) || deadlineStr.contains("14 Aug", ignoreCase = true) || deadlineStr.contains("15 Aug", ignoreCase = true) -> DeadlineGroup.TOMORROW
                deadlineStr.contains("16 Aug", ignoreCase = true) || deadlineStr.contains("18 Aug", ignoreCase = true) || deadlineStr.contains("20 Aug", ignoreCase = true) -> DeadlineGroup.CRITICAL_THIS_WEEK
                deadlineStr.contains("25 Aug", ignoreCase = true) || deadlineStr.contains("28 Aug", ignoreCase = true) || deadlineStr.contains("31 Aug", ignoreCase = true) -> DeadlineGroup.NEXT_WEEK
                else -> DeadlineGroup.UPCOMING
            }

            DeadlineTimelineItem(
                opportunityId = opp.id,
                title = opp.title,
                type = opp.type,
                deadlineText = deadlineStr,
                group = group,
                priorityLevel = opp.priorityLevel,
                sourceName = opp.source
            )
        }

        return items.groupBy { it.group }
    }
}
