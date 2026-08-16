package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_colleges")
data class CollegeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val shortName: String,
    val district: String,
    val taluka: String,
    val location: String,
    val collegeType: String,
    val affiliation: String,
    val courseIdsJson: String,
    val studentCapacity: Int,
    val feeRange: String,
    val rating: Double,
    val facilitiesJson: String,
    val isScholarshipCompatible: Boolean,
    val officialWebsite: String,
    val naacGrade: String,
    val isAutonomous: Boolean,
    val lastVerifiedAt: String,
    val verificationStatus: String
)

@Entity(tableName = "student_college_shortlists")
data class CollegeShortlistEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val collegeId: String,
    val listName: String,
    val priority: String,
    val targetCourseId: String?,
    val notes: String,
    val addedAt: Long
)

@Entity(tableName = "student_college_research_checklists")
data class CollegeResearchChecklistEntity(
    @PrimaryKey val collegeId: String,
    val studentId: String,
    val checkedCourses: Boolean,
    val checkedEligibility: Boolean,
    val checkedFees: Boolean,
    val checkedAdmissionDates: Boolean,
    val checkedHostel: Boolean,
    val visitedOfficialWebsite: Boolean,
    val addedToShortlist: Boolean,
    val privateNotes: String,
    val updatedAt: Long
)

@Entity(tableName = "student_college_notes")
data class CollegeStudentNoteEntity(
    @PrimaryKey val id: String,
    val collegeId: String,
    val studentId: String,
    val content: String,
    val createdAt: Long,
    val isPrivate: Boolean
)
