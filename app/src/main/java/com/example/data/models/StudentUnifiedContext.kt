package com.example.data.models

data class StudentPreferenceSignals(
    val categoryInterestScores: Map<String, Int> = emptyMap(),
    val dismissedItemIds: Set<String> = emptySet(),
    val appliedItemIds: Set<String> = emptySet(),
    val savedItemIds: Set<String> = emptySet(),
    val customNotes: String = ""
)

data class StudentUnifiedContext(
    val studentId: String = "",
    val name: String = "",
    val age: Int = 18,
    val gender: String = "Not Specified",
    val category: String = "General",
    val familyIncomeRange: String = "Not Specified",
    val disabilityStatus: String = "No",
    val minorityStatus: String = "No",
    val collegeName: String = "",
    val universityName: String = "",
    val courseName: String = "",
    val departmentName: String = "",
    val semester: Int = 1,
    val academicYear: String = "",
    val state: String = "Maharashtra",
    val district: String = "",
    val taluka: String = "",
    val localArea: String = "",
    val skills: List<String> = emptyList(),
    val interests: List<String> = emptyList(),
    val careerGoals: List<String> = emptyList(),
    val preferenceSignals: StudentPreferenceSignals = StudentPreferenceSignals(),
    val profileStrengthScore: Int = 0
)

object StudentContextAggregator {
    fun aggregate(
        profile: StudentProfile,
        academicContext: StudentAcademicContext,
        signals: StudentPreferenceSignals = StudentPreferenceSignals()
    ): StudentUnifiedContext {
        return StudentUnifiedContext(
            studentId = profile.studentId,
            name = profile.name,
            age = profile.age,
            gender = profile.gender,
            category = profile.category,
            familyIncomeRange = profile.familyIncomeRange,
            disabilityStatus = profile.disabilityStatus,
            minorityStatus = profile.minorityStatus,
            collegeName = academicContext.collegeName,
            universityName = academicContext.universityName ?: profile.currentCollege,
            courseName = academicContext.courseName,
            departmentName = academicContext.departmentName ?: "Computer Science Dept",
            semester = academicContext.semester,
            academicYear = academicContext.academicYear,
            state = profile.state,
            district = profile.district,
            taluka = profile.taluka,
            localArea = profile.localArea,
            skills = profile.skills,
            interests = profile.interests,
            careerGoals = profile.careerGoals,
            preferenceSignals = signals.copy(savedItemIds = profile.savedItemIds),
            profileStrengthScore = profile.profileStrengthScore
        )
    }
}
