package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "student_application_journeys")
data class ApplicationJourneyEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val opportunityId: String,
    val opportunityTitle: String,
    val opportunityType: String,
    val organizationName: String,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deadline: String?,
    val applicationUrl: String?,
    val applicationReferenceNumber: String?,
    val notes: String?,
    val nextAction: String?,
    val nextActionDate: String?,
    val completionPercentage: Int,
    val outcome: String?,
    val resultDate: String?,
    val isActionRequired: Boolean
)

@Entity(tableName = "application_requirements")
data class ApplicationRequirementEntity(
    @PrimaryKey val id: String,
    val applicationId: String,
    val requirementType: String,
    val title: String,
    val description: String,
    val required: Boolean,
    val status: String,
    val source: String,
    val verificationStatus: String,
    val matchingVaultDocumentId: String?,
    val documentExpiryDate: String?
)

@Entity(tableName = "application_timeline_events")
data class TimelineEventEntity(
    @PrimaryKey val id: String,
    val applicationId: String,
    val title: String,
    val description: String,
    val timestamp: Long,
    val status: String,
    val actor: String
)

@Entity(tableName = "student_calendar_events")
data class CalendarEventEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val title: String,
    val category: String,
    val dateIso: String,
    val timeText: String?,
    val relatedEntityId: String?,
    val relatedEntityType: String?,
    val description: String?,
    val isUrgent: Boolean,
    val isConflict: Boolean,
    val conflictNotes: String?
)

@Entity(tableName = "student_career_profiles")
data class CareerProfileEntity(
    @PrimaryKey val studentId: String,
    val careerGoalsJson: String,
    val targetRolesJson: String,
    val targetIndustriesJson: String,
    val preferredWorkTypesJson: String,
    val preferredLocationsJson: String,
    val salaryExpectationRange: String?,
    val internshipInterest: Boolean,
    val jobInterest: Boolean,
    val higherEducationInterest: Boolean,
    val governmentExamInterest: Boolean,
    val entrepreneurshipInterest: Boolean,
    val updatedAt: Long
)

@Entity(tableName = "student_skills")
data class StudentSkillEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val skillName: String,
    val category: String,
    val domain: String,
    val proficiency: String,
    val isVerifiedByProjectOrCert: Boolean,
    val addedAt: Long
)

@Entity(tableName = "student_resumes")
data class StudentResumeEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val title: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val location: String,
    val careerObjective: String,
    val educationSummary: String,
    val selectedSkillsJson: String,
    val projectsText: String,
    val certificationsText: String,
    val experienceText: String,
    val languagesText: String,
    val isPrimary: Boolean,
    val createdAt: Long
)

@Entity(tableName = "application_private_notes")
data class ApplicationPrivateNoteEntity(
    @PrimaryKey val id: String,
    val applicationId: String,
    val studentId: String,
    val content: String,
    val createdAt: Long,
    val updatedAt: Long
)
