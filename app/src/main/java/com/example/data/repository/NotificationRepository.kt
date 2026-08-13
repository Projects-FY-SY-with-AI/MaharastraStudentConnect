package com.example.data.repository

import com.example.data.models.NotificationItem
import com.example.data.models.NotificationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NotificationRepository {
    private val _notifications = MutableStateFlow<List<NotificationItem>>(
        listOf(
            NotificationItem(
                id = "notif_1",
                userId = "guest_rohan_001",
                type = NotificationType.SCHOLARSHIP_DEADLINE,
                title = "Deadline Alert: Rajarshi Shahu Maharaj EBC",
                message = "Application closes on Aug 30, 2026. Ensure income certificate is uploaded.",
                isRead = false,
                timeAgo = "2 hours ago"
            ),
            NotificationItem(
                id = "notif_2",
                userId = "guest_rohan_001",
                type = NotificationType.OPPORTUNITY_NEW,
                title = "New Earn & Learn Opportunity in Pune",
                message = "Fergusson College Computer Lab Assistant posted (1.2 km away).",
                isRead = false,
                timeAgo = "1 day ago"
            ),
            NotificationItem(
                id = "notif_3",
                userId = "guest_rohan_001",
                type = NotificationType.PROFILE_COMPLETION,
                title = "Upload Caste Validity Certificate",
                message = "Complete your profile verification to unlock 100% eligibility score.",
                isRead = true,
                timeAgo = "3 days ago"
            )
        )
    )
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    fun markAsRead(id: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == id) it.copy(isRead = true) else it
        }
    }
}
