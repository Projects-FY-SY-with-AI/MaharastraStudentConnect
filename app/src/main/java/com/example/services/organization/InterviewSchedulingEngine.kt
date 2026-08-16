package com.example.services.organization

import com.example.data.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class InterviewSchedulingEngine {

    private val _schedules = MutableStateFlow<List<InterviewSchedule>>(
        listOf(
            InterviewSchedule(
                id = "int_01",
                applicationId = "app_cyber_01",
                studentId = "std_pune_01",
                studentName = "Rohan Deshmukh",
                organizationId = "org_tcs",
                organizationName = "TCS Innovation Labs Pune",
                opportunityTitle = "Cybersecurity Associate Trainee",
                title = "Technical Round 1: Network & Linux Basics",
                description = "30-minute virtual discussion on practical firewall concepts, TCP/IP headers, and personal projects.",
                scheduledTime = System.currentTimeMillis() + 86400000L * 2,
                durationMinutes = 30,
                mode = InterviewMode.ONLINE,
                meetingLinkOrVenue = "https://meet.google.com/pune-tcs-cyber-eval",
                instructions = "Please ensure a quiet environment with a working microphone and screen sharing.",
                status = InterviewStatus.PROPOSED
            )
        )
    )
    val schedules: StateFlow<List<InterviewSchedule>> = _schedules.asStateFlow()

    fun proposeInterview(
        applicationId: String,
        studentId: String,
        studentName: String,
        organizationId: String,
        organizationName: String,
        opportunityTitle: String,
        title: String,
        description: String,
        scheduledTime: Long,
        durationMinutes: Int,
        mode: InterviewMode,
        venueOrLink: String,
        instructions: String
    ): InterviewSchedule {
        val newSchedule = InterviewSchedule(
            id = UUID.randomUUID().toString(),
            applicationId = applicationId,
            studentId = studentId,
            studentName = studentName,
            organizationId = organizationId,
            organizationName = organizationName,
            opportunityTitle = opportunityTitle,
            title = title,
            description = description,
            scheduledTime = scheduledTime,
            durationMinutes = durationMinutes,
            mode = mode,
            meetingLinkOrVenue = venueOrLink,
            instructions = instructions,
            status = InterviewStatus.PROPOSED
        )
        _schedules.value = _schedules.value + newSchedule
        return newSchedule
    }

    fun updateStatus(scheduleId: String, newStatus: InterviewStatus) {
        _schedules.value = _schedules.value.map {
            if (it.id == scheduleId) it.copy(status = newStatus) else it
        }
    }

    fun getSchedulesForStudent(studentId: String): List<InterviewSchedule> {
        return _schedules.value.filter { it.studentId == studentId }
    }

    fun getSchedulesForOrganization(orgId: String): List<InterviewSchedule> {
        return _schedules.value.filter { it.organizationId == orgId }
    }
}
