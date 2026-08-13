package com.example.data.models

data class StudentPreferenceSignals(
    val categoryInterestScores: Map<String, Int> = mapOf(
        "Cybersecurity" to 20,
        "Scholarship" to 15,
        "Cloud Computing" to 10,
        "Programming" to 8
    ),
    val dismissedItemIds: Set<String> = emptySet(),
    val appliedItemIds: Set<String> = emptySet(),
    val savedItemIds: Set<String> = setOf("sch_1", "sch_3", "opp_1"),
    val customNotes: String = ""
)

data class StudentUnifiedContext(
    val studentId: String = "MSC-2026-8892",
    val name: String = "Rohan Patil",
    val age: Int = 21,
    val gender: String = "Male",
    val category: String = "EWS",
    val familyIncomeRange: String = "₹1.5 Lakh - ₹2.5 Lakh",
    val disabilityStatus: String = "No",
    val minorityStatus: String = "No",
    val collegeName: String = "College of Engineering Pune (COEP Tech)",
    val universityName: String = "Savitribai Phule Pune University (SPPU)",
    val courseName: String = "B.Sc. Computer Science",
    val departmentName: String = "Department of Computer Science & Engineering",
    val semester: Int = 2,
    val academicYear: String = "2026-2027",
    val state: String = "Maharashtra",
    val district: String = "Pune",
    val taluka: String = "Haveli",
    val localArea: String = "Shivajinagar, Pune",
    val skills: List<String> = listOf("C Programming", "Python", "Linux Administration", "Cybersecurity Basics", "Networking Fundamentals", "SQL"),
    val interests: List<String> = listOf("Cybersecurity", "Cloud Computing", "Earn & Learn Work", "Competitive Programming"),
    val careerGoals: List<String> = listOf("Cybersecurity Analyst", "Cloud Security Engineer", "System Administrator"),
    val preferenceSignals: StudentPreferenceSignals = StudentPreferenceSignals(),
    val profileStrengthScore: Int = 82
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
