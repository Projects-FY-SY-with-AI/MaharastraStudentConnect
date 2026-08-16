package com.example.data.repository

import com.example.data.models.NotificationItem
import com.example.data.models.NotificationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NotificationRepository {
    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    fun markAsRead(id: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == id) it.copy(isRead = true) else it
        }
    }

    fun addNotification(notification: NotificationItem) {
        _notifications.value = listOf(notification) + _notifications.value
    }

    fun clearUserData() {
        _notifications.value = emptyList()
    }
}
