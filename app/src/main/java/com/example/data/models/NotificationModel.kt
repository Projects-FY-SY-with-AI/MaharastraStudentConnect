package com.example.data.models

enum class NotificationType {
    SCHOLARSHIP_DEADLINE,
    OPPORTUNITY_NEW,
    APPLICATION_UPDATE,
    PROFILE_COMPLETION,
    SYSTEM_ALERT
}

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String = "Just now",
    val category: String = "System",
    var isRead: Boolean = false,
    val userId: String = "usr_default",
    val type: NotificationType = NotificationType.SYSTEM_ALERT,
    val actionUrl: String? = null
) {
    val isUrgent: Boolean get() = type == NotificationType.SCHOLARSHIP_DEADLINE || category.contains("Urgent", ignoreCase = true)
    val date: String get() = timeAgo
}
