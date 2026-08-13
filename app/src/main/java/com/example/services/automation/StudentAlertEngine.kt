package com.example.services.automation

import java.util.UUID

enum class AlertType {
    SCHOLARSHIP_MATCH_FOUND,
    SCHOLARSHIP_ELIGIBILITY_CHANGED,
    SCHOLARSHIP_DEADLINE_SOON,
    SCHOLARSHIP_DEADLINE_EXTENDED,
    NEW_COLLEGE_NOTICE,
    EXAM_DEADLINE,
    NEW_JOB_MATCH,
    NEW_INTERNSHIP_MATCH,
    PROFILE_IMPROVEMENT,
    DOCUMENT_EXPIRING,
    SOURCE_CHANGED,
    DAILY_BRIEFING,
    WEEKLY_BRIEFING
}

enum class AlertPriority {
    HIGH,
    MEDIUM,
    LOW
}

data class StudentAlert(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String,
    val alertType: AlertType,
    val priority: AlertPriority = AlertPriority.MEDIUM,
    val title: String,
    val description: String,
    val relatedEntityType: String? = null,
    val relatedEntityId: String? = null,
    val source: String = "SYSTEM",
    val createdAt: String = "2026-08-13 08:30 AM",
    val isRead: Boolean = false,
    val isDismissed: Boolean = false
)

class StudentAlertEngine {

    private val alertStore = mutableListOf<StudentAlert>()

    init {
        // Pre-populate intelligent sample alerts
        seedInitialAlerts()
    }

    private fun seedInitialAlerts() {
        alertStore.addAll(
            listOf(
                StudentAlert(
                    id = "alt_101",
                    studentId = "stu_aarav_001",
                    alertType = AlertType.SCHOLARSHIP_ELIGIBILITY_CHANGED,
                    priority = AlertPriority.HIGH,
                    title = "🎓 MahaDBT Income Cap Revised to ₹8 Lakh",
                    description = "Good news! EBC Tuition Fee Waiver income ceiling updated. Your profile qualifies for 50% tuition waiver.",
                    relatedEntityType = "SCHOLARSHIP",
                    relatedEntityId = "sch_1",
                    source = "MahaDBT Sync",
                    createdAt = "Today, 08:15 AM"
                ),
                StudentAlert(
                    id = "alt_102",
                    studentId = "stu_aarav_001",
                    alertType = AlertType.EXAM_DEADLINE,
                    priority = AlertPriority.HIGH,
                    title = "⏰ SPPU Practical Exam Seat Allotment Choice Due",
                    description = "Submit your college exam center preference before August 25, 2026.",
                    relatedEntityType = "COLLEGE_NOTICE",
                    relatedEntityId = "not_sppu_101",
                    source = "SPPU Portal",
                    createdAt = "Yesterday"
                ),
                StudentAlert(
                    id = "alt_103",
                    studentId = "stu_aarav_001",
                    alertType = AlertType.NEW_INTERNSHIP_MATCH,
                    priority = AlertPriority.MEDIUM,
                    title = "💼 3 New Software Internships in Pune",
                    description = "Matching your B.Sc Computer Science profile with stipends up to ₹15,000/month.",
                    relatedEntityType = "JOB",
                    relatedEntityId = "job_101",
                    source = "Campus Career Feed",
                    createdAt = "2 days ago"
                )
            )
        )
    }

    fun getUnreadAlerts(studentId: String): List<StudentAlert> {
        return alertStore.filter { it.studentId == studentId && !it.isRead && !it.isDismissed }
    }

    fun getAllAlerts(studentId: String): List<StudentAlert> {
        return alertStore.filter { it.studentId == studentId && !it.isDismissed }
            .sortedByDescending { it.createdAt }
    }

    fun markAsRead(alertId: String) {
        val index = alertStore.indexOfFirst { it.id == alertId }
        if (index != -1) {
            alertStore[index] = alertStore[index].copy(isRead = true)
        }
    }

    fun dismissAlert(alertId: String) {
        val index = alertStore.indexOfFirst { it.id == alertId }
        if (index != -1) {
            alertStore[index] = alertStore[index].copy(isDismissed = true)
        }
    }

    fun publishAlert(alert: StudentAlert) {
        // Avoid duplicates
        val duplicate = alertStore.any {
            it.studentId == alert.studentId &&
                    it.alertType == alert.alertType &&
                    it.relatedEntityId == alert.relatedEntityId
        }
        if (!duplicate) {
            alertStore.add(0, alert)
        }
    }
}
