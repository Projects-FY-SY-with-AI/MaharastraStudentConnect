package com.example.services.organization

import com.example.data.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class ApplicationMessagingEngine {

    private val _conversations = MutableStateFlow<List<ApplicationConversation>>(
        listOf(
            ApplicationConversation(
                id = "conv_01",
                applicationId = "app_cyber_01",
                opportunityId = "opp_cyber_01",
                opportunityTitle = "Cybersecurity Associate Trainee",
                organizationId = "org_tcs",
                organizationName = "TCS Innovation Labs Pune",
                studentId = "std_pune_01",
                studentName = "Rohan Deshmukh",
                lastMessage = "Your profile matches our requirements. We have proposed an online discussion slot.",
                lastMessageAt = System.currentTimeMillis() - 3600000L,
                unreadStudentCount = 1,
                unreadOrgCount = 0
            )
        )
    )
    val conversations: StateFlow<List<ApplicationConversation>> = _conversations.asStateFlow()

    private val _messages = MutableStateFlow<Map<String, List<ApplicationMessage>>>(
        mapOf(
            "conv_01" to listOf(
                ApplicationMessage(
                    id = "msg_01",
                    conversationId = "conv_01",
                    senderId = "system",
                    senderRole = "SYSTEM",
                    senderName = "Maharashtra Student Connect Security",
                    category = MessageCategory.SYSTEM,
                    content = "Application submitted securely. Direct communication enabled with verified organization.",
                    timestamp = System.currentTimeMillis() - 86400000L
                ),
                ApplicationMessage(
                    id = "msg_02",
                    conversationId = "conv_01",
                    senderId = "recruiter_tcs_01",
                    senderRole = "ORGANIZATION",
                    senderName = "Neha Kulkarni (Campus Hiring)",
                    category = MessageCategory.INTERVIEW,
                    content = "Hello Rohan, we reviewed your resume and cybersecurity certifications. We'd love to schedule a preliminary video discussion.",
                    timestamp = System.currentTimeMillis() - 7200000L
                ),
                ApplicationMessage(
                    id = "msg_03",
                    conversationId = "conv_01",
                    senderId = "std_pune_01",
                    senderRole = "STUDENT",
                    senderName = "Rohan Deshmukh",
                    category = MessageCategory.GENERAL,
                    content = "Thank you Neha! Looking forward to the discussion.",
                    timestamp = System.currentTimeMillis() - 3600000L
                )
            )
        )
    )
    val messages: StateFlow<Map<String, List<ApplicationMessage>>> = _messages.asStateFlow()

    fun sendMessage(
        conversationId: String,
        senderId: String,
        senderRole: String,
        senderName: String,
        category: MessageCategory,
        content: String
    ): ApplicationMessage {
        val newMsg = ApplicationMessage(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = senderId,
            senderRole = senderRole,
            senderName = senderName,
            category = category,
            content = content,
            timestamp = System.currentTimeMillis()
        )

        val currentList = _messages.value[conversationId] ?: emptyList()
        _messages.value = _messages.value + (conversationId to (currentList + newMsg))

        // Update conversation last message
        _conversations.value = _conversations.value.map {
            if (it.id == conversationId) {
                it.copy(
                    lastMessage = content,
                    lastMessageAt = System.currentTimeMillis()
                )
            } else it
        }

        return newMsg
    }

    fun blockConversation(conversationId: String, blockedBy: String) {
        _conversations.value = _conversations.value.map {
            if (it.id == conversationId) it.copy(isBlocked = true, blockedBy = blockedBy) else it
        }
    }
}
