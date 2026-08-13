package com.example.services.automation

import com.example.data.models.StudentNotificationPreferences

data class NotificationDecision(
    val alert: StudentAlert,
    val shouldDeliver: Boolean,
    val deliveryChannel: String, // "PUSH", "IN_APP_ONLY", "BUNDLED", "SUPPRESSED"
    val decisionReason: String
)

data class GroupedAlertBundle(
    val bundleId: String = java.util.UUID.randomUUID().toString(),
    val categoryTitle: String,
    val iconEmoji: String,
    val alertCount: Int,
    val summaryText: String,
    val childAlerts: List<StudentAlert>
)

object NotificationDecisionEngine {

    /**
     * Evaluates whether an alert should be delivered, bundled, or suppressed
     */
    fun evaluate(
        alert: StudentAlert,
        preferences: StudentNotificationPreferences,
        currentHour24: Int = 14 // default 2 PM
    ): NotificationDecision {
        if (!preferences.masterNotificationsEnabled) {
            return NotificationDecision(
                alert = alert,
                shouldDeliver = false,
                deliveryChannel = "SUPPRESSED",
                decisionReason = "Notifications disabled in master settings"
            )
        }

        // Check Quiet Hours
        val isQuietHour = if (preferences.quietHoursEnabled) {
            val startHour = preferences.quietHoursStart.split(":")[0].toIntOrNull() ?: 22
            val endHour = preferences.quietHoursEnd.split(":")[0].toIntOrNull() ?: 7
            if (startHour > endHour) {
                currentHour24 >= startHour || currentHour24 < endHour
            } else {
                currentHour24 in startHour until endHour
            }
        } else false

        if (isQuietHour && alert.priority != AlertPriority.HIGH) {
            return NotificationDecision(
                alert = alert,
                shouldDeliver = true,
                deliveryChannel = "IN_APP_ONLY",
                decisionReason = "Quiet hours active (${preferences.quietHoursStart} - ${preferences.quietHoursEnd}). Stored for morning briefing."
            )
        }

        // Check Category Settings
        val categoryAllowed = when (alert.alertType) {
            AlertType.SCHOLARSHIP_MATCH_FOUND, AlertType.SCHOLARSHIP_ELIGIBILITY_CHANGED, AlertType.SCHOLARSHIP_DEADLINE_SOON, AlertType.SCHOLARSHIP_DEADLINE_EXTENDED -> preferences.scholarshipSettings.scholarshipMatches
            AlertType.NEW_JOB_MATCH, AlertType.NEW_INTERNSHIP_MATCH -> preferences.jobSettings.newJobMatches
            AlertType.NEW_COLLEGE_NOTICE, AlertType.EXAM_DEADLINE -> preferences.collegeSettings.collegeOfficialNotices
            else -> true
        }

        if (!categoryAllowed) {
            return NotificationDecision(
                alert = alert,
                shouldDeliver = false,
                deliveryChannel = "SUPPRESSED",
                decisionReason = "User disabled notifications for category ${alert.alertType}"
            )
        }

        return NotificationDecision(
            alert = alert,
            shouldDeliver = true,
            deliveryChannel = if (alert.priority == AlertPriority.HIGH) "PUSH" else "BUNDLED",
            decisionReason = "Approved by Notification Decision Engine"
        )
    }

    /**
     * Bundles multiple individual alerts into clean group summaries
     */
    fun createSmartBundles(alerts: List<StudentAlert>): List<GroupedAlertBundle> {
        val bundles = mutableListOf<GroupedAlertBundle>()

        // Group by category
        val scholarshipAlerts = alerts.filter { it.alertType.name.startsWith("SCHOLARSHIP") }
        if (scholarshipAlerts.size >= 2) {
            bundles.add(
                GroupedAlertBundle(
                    categoryTitle = "Scholarships & Grants",
                    iconEmoji = "🎓",
                    alertCount = scholarshipAlerts.size,
                    summaryText = "${scholarshipAlerts.size} New Scholarships & Eligibility Updates Match Your Profile",
                    childAlerts = scholarshipAlerts
                )
            )
        }

        val jobAlerts = alerts.filter { it.alertType == AlertType.NEW_JOB_MATCH || it.alertType == AlertType.NEW_INTERNSHIP_MATCH }
        if (jobAlerts.size >= 2) {
            bundles.add(
                GroupedAlertBundle(
                    categoryTitle = "Jobs & Internships",
                    iconEmoji = "💼",
                    alertCount = jobAlerts.size,
                    summaryText = "${jobAlerts.size} New Opportunities Matching Your Skills & District",
                    childAlerts = jobAlerts
                )
            )
        }

        val collegeAlerts = alerts.filter { it.alertType == AlertType.NEW_COLLEGE_NOTICE || it.alertType == AlertType.EXAM_DEADLINE }
        if (collegeAlerts.isNotEmpty()) {
            bundles.add(
                GroupedAlertBundle(
                    categoryTitle = "University & Campus Notices",
                    iconEmoji = "🏫",
                    alertCount = collegeAlerts.size,
                    summaryText = "${collegeAlerts.size} Important Campus Notices & Exam Schedules",
                    childAlerts = collegeAlerts
                )
            )
        }

        return bundles
    }
}
