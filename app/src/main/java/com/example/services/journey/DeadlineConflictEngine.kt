package com.example.services.journey

import com.example.data.models.StudentCalendarEvent

data class DeadlineConflict(
    val conflictDateIso: String,
    val primaryEventTitle: String,
    val secondaryEventTitle: String,
    val conflictType: String, // e.g. "OVERLAPPING_DEADLINES", "EXAM_INTERVIEW_COLLISION", "DOCUMENT_EXPIRY_RISK"
    val warningMessage: String,
    val recommendedResolution: String
)

class DeadlineConflictEngine {

    fun detectConflicts(events: List<StudentCalendarEvent>): List<DeadlineConflict> {
        val conflicts = mutableListOf<DeadlineConflict>()
        val groupedByDate = events.groupBy { it.dateIso }

        for ((date, eventList) in groupedByDate) {
            if (eventList.size > 1) {
                val hasExam = eventList.any { it.category.name == "EXAM" }
                val hasInterview = eventList.any { it.category.name == "INTERVIEW" }
                val hasDeadline = eventList.any { it.category.name == "SCHOLARSHIP" || it.category.name == "APPLICATION" }

                val type = when {
                    hasExam && hasInterview -> "EXAM_INTERVIEW_COLLISION"
                    hasExam && hasDeadline -> "EXAM_DEADLINE_COLLISION"
                    else -> "OVERLAPPING_DEADLINES"
                }

                val primary = eventList[0]
                val secondary = eventList[1]

                conflicts.add(
                    DeadlineConflict(
                        conflictDateIso = date,
                        primaryEventTitle = primary.title,
                        secondaryEventTitle = secondary.title,
                        conflictType = type,
                        warningMessage = "Schedule Conflict: '${primary.title}' and '${secondary.title}' occur on $date.",
                        recommendedResolution = "Review requirements early to complete document submissions prior to $date."
                    )
                )
            }
        }

        return conflicts
    }
}
