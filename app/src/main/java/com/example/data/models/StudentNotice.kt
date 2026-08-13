package com.example.data.models

import java.security.MessageDigest

enum class NoticeCategory {
    GENERAL,
    EXAM,
    RESULT,
    TIMETABLE,
    SCHOLARSHIP,
    FEE,
    PLACEMENT,
    INTERNSHIP,
    ADMISSION,
    ACADEMIC,
    EVENT,
    URGENT
}

enum class NoticePriority {
    URGENT,
    HIGH,
    MEDIUM,
    LOW
}

data class StudentNotice(
    val id: String,
    val title: String,
    val description: String?,
    val category: NoticeCategory,
    val priority: NoticePriority,
    val sourceUrl: String,
    val publishedAt: String?,
    val deadline: String? = null,
    val courseIds: List<String> = emptyList(),
    val collegeIds: List<String> = emptyList(),
    val universityIds: List<String> = emptyList(),
    val sourceInfo: DataSourceInfo,
    val createdAt: String,
    val contentHash: String = "",
    val isUpdated: Boolean = false,
    val updateNotes: String? = null
)

object NoticeNormalization {
    fun generateContentHash(sourceUrl: String, title: String, publishedAt: String?): String {
        val raw = "$sourceUrl|${title.trim().lowercase()}|${publishedAt ?: ""}"
        val bytes = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

object NoticePriorityEngine {
    fun calculateNoticePriority(
        notice: StudentNotice,
        context: StudentAcademicContext
    ): NoticePriority {
        val titleLower = notice.title.lowercase()
        val descLower = (notice.description ?: "").lowercase()

        // Highest priority: URGENT keywords or immediate deadline
        if (titleLower.contains("urgent") || titleLower.contains("immediate") || notice.category == NoticeCategory.URGENT) {
            return NoticePriority.URGENT
        }

        // Direct Course & Semester match
        val courseMatch = notice.courseIds.isEmpty() || notice.courseIds.contains(context.courseId)
        val collegeMatch = notice.collegeIds.isEmpty() || notice.collegeIds.contains(context.collegeId)

        if (courseMatch && collegeMatch) {
            if (titleLower.contains("exam") || titleLower.contains("timetable") ||
                titleLower.contains("fee") || titleLower.contains("practical") ||
                notice.category == NoticeCategory.EXAM || notice.category == NoticeCategory.TIMETABLE) {
                return NoticePriority.HIGH
            }
            if (titleLower.contains("scholarship") || notice.category == NoticeCategory.SCHOLARSHIP ||
                titleLower.contains("placement") || notice.category == NoticeCategory.PLACEMENT) {
                return NoticePriority.HIGH
            }
            return NoticePriority.MEDIUM
        }

        if (collegeMatch) {
            return NoticePriority.MEDIUM
        }

        return NoticePriority.LOW
    }
}
