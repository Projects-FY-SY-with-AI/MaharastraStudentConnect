package com.example.services.automation

import com.example.data.models.StudentProfile
import com.example.services.ingestion.DataChangeEvent
import com.example.services.ingestion.DataChangeType

enum class StudentEligibilityShift {
    NOT_ELIGIBLE_TO_ELIGIBLE,
    ELIGIBLE_TO_NEEDS_INFO,
    DEADLINE_EXTENDED,
    CRITICAL_EXPIRING_SOON,
    INFO_UPDATED
}

data class StudentImpactAssessment(
    val studentId: String,
    val relatedEntityId: String,
    val relatedEntityType: String,
    val entityTitle: String,
    val shift: StudentEligibilityShift,
    val impactMessage: String,
    val isActionRequired: Boolean
)

object StudentImpactAnalyzer {

    /**
     * Evaluates whether a student profile is affected by a change event.
     */
    fun analyzeImpactForStudent(
        studentProfile: StudentProfile,
        changeEvent: DataChangeEvent
    ): StudentImpactAssessment? {
        when (changeEvent.changeType) {
            DataChangeType.ELIGIBILITY_CHANGED -> {
                // Example: Income limit revised upwards
                val isAffected = studentProfile.category in listOf("OBC", "EWS", "SEBC", "VJNT")
                if (isAffected) {
                    return StudentImpactAssessment(
                        studentId = studentProfile.studentId,
                        relatedEntityId = changeEvent.entityId,
                        relatedEntityType = changeEvent.entityType,
                        entityTitle = changeEvent.entityTitle,
                        shift = StudentEligibilityShift.NOT_ELIGIBLE_TO_ELIGIBLE,
                        impactMessage = "Eligibility rules updated! You are now likely eligible for ${changeEvent.entityTitle} based on your ${studentProfile.category} category and income bracket.",
                        isActionRequired = true
                    )
                }
            }

            DataChangeType.DEADLINE_CHANGED -> {
                return StudentImpactAssessment(
                    studentId = studentProfile.studentId,
                    relatedEntityId = changeEvent.entityId,
                    relatedEntityType = changeEvent.entityType,
                    entityTitle = changeEvent.entityTitle,
                    shift = StudentEligibilityShift.DEADLINE_EXTENDED,
                    impactMessage = "Deadline extended for ${changeEvent.entityTitle}! You now have extra time to submit required documents.",
                    isActionRequired = false
                )
            }

            DataChangeType.CREATED -> {
                // New opportunity or scheme published matching student's district or degree
                val isDistrictMatch = studentProfile.district.equals("Pune", ignoreCase = true) || changeEvent.summaryDescription.contains(studentProfile.district, ignoreCase = true)
                if (isDistrictMatch) {
                    return StudentImpactAssessment(
                        studentId = studentProfile.studentId,
                        relatedEntityId = changeEvent.entityId,
                        relatedEntityType = changeEvent.entityType,
                        entityTitle = changeEvent.entityTitle,
                        shift = StudentEligibilityShift.INFO_UPDATED,
                        impactMessage = "New ${changeEvent.entityType.lowercase()} published in ${studentProfile.district}: ${changeEvent.entityTitle}",
                        isActionRequired = true
                    )
                }
            }

            else -> {
                // Minor updates
            }
        }
        return null
    }
}
