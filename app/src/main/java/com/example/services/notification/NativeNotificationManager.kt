package com.example.services.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.services.automation.AlertPriority
import com.example.services.automation.AlertType
import com.example.services.automation.NotificationDecisionEngine
import com.example.services.automation.StudentAlert

class NativeNotificationManager(private val context: Context) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        const val CHANNEL_URGENT = "channel_urgent"
        const val CHANNEL_SCHOLARSHIPS = "channel_scholarships"
        const val CHANNEL_JOBS = "channel_jobs_and_internships"
        const val CHANNEL_NOTICES = "channel_college_notices"
        const val CHANNEL_DEADLINES = "channel_deadlines"
        const val CHANNEL_GENERAL = "channel_general"

        const val EXTRA_DEEP_LINK_TYPE = "deep_link_type"
        const val EXTRA_DEEP_LINK_ID = "deep_link_id"
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_URGENT,
                    "Urgent Student Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Critical deadline alerts and immediate student actions required"
                },
                NotificationChannel(
                    CHANNEL_SCHOLARSHIPS,
                    "Scholarship Updates",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "MahaDBT and private scholarship eligibility matches"
                },
                NotificationChannel(
                    CHANNEL_JOBS,
                    "Jobs & Internships",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Campus placements and district career opportunities"
                },
                NotificationChannel(
                    CHANNEL_NOTICES,
                    "College & University Notices",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "SPPU/DTE notices, exam updates, and hostel announcements"
                },
                NotificationChannel(
                    CHANNEL_DEADLINES,
                    "Upcoming Deadlines",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Countdown alerts for expiring applications"
                },
                NotificationChannel(
                    CHANNEL_GENERAL,
                    "General & System Briefings",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Daily briefings and profile completeness tips"
                }
            )

            channels.forEach { channel ->
                notificationManager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun postAlertNotification(alert: StudentAlert): Boolean {
        if (!hasNotificationPermission()) return false

        val channelId = when (alert.priority) {
            AlertPriority.HIGH -> CHANNEL_URGENT
            else -> when (alert.alertType) {
                AlertType.SCHOLARSHIP_MATCH_FOUND, AlertType.SCHOLARSHIP_ELIGIBILITY_CHANGED -> CHANNEL_SCHOLARSHIPS
                AlertType.SCHOLARSHIP_DEADLINE_SOON, AlertType.EXAM_DEADLINE -> CHANNEL_DEADLINES
                AlertType.NEW_JOB_MATCH, AlertType.NEW_INTERNSHIP_MATCH -> CHANNEL_JOBS
                AlertType.NEW_COLLEGE_NOTICE -> CHANNEL_NOTICES
                else -> CHANNEL_GENERAL
            }
        }

        // Deep Link Intent
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_DEEP_LINK_TYPE, alert.relatedEntityType ?: "ALERT")
            putExtra(EXTRA_DEEP_LINK_ID, alert.relatedEntityId ?: alert.id)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            alert.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(alert.title)
            .setContentText(alert.description)
            .setPriority(
                if (alert.priority == AlertPriority.HIGH) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(alert.id.hashCode(), notification)
        return true
    }
}
