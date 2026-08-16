package com.example.data.models

data class Qualification(
    val id: String,
    val level: String, // Class 10, Class 12, B.Sc. Computer Science, etc.
    val institution: String,
    val boardOrUniversity: String,
    val course: String,
    val specialization: String = "",
    val startYear: String,
    val endYear: String,
    val status: String, // Completed, Pursuing
    val percentageOrCgpa: String,
    val backlogs: Int = 0
)

data class StudentProfile(
    val studentId: String = "",
    val name: String = "",
    val photoUrl: String = "",
    val avatarPath: String = "",
    val avatarUpdatedAt: Long = 0L,
    val avatarSizeBytes: Long = 0L,
    val avatarMimeType: String = "image/webp",
    val avatarLocalCacheUri: String = "",
    val dateOfBirth: String = "",
    val age: Int = 18,
    val gender: String = "Not Specified",
    val mobile: String = "",
    val email: String = "",
    val preferredLanguage: String = "English", // English, Marathi, Hindi
    val state: String = "Maharashtra",
    val district: String = "",
    val taluka: String = "",
    val localArea: String = "",
    val category: String = "General", // General, OBC, EWS, SC, ST, SEBC, VJNT
    val familyIncomeRange: String = "Not Specified",
    val disabilityStatus: String = "No",
    val minorityStatus: String = "No",
    val currentCollege: String = "",
    val currentCourse: String = "",
    val profileStrengthScore: Int = 0,
    val qualifications: List<Qualification> = emptyList(),
    val skills: List<String> = emptyList(),
    val bio: String = "",
    val interests: List<String> = emptyList(),
    val careerGoals: List<String> = emptyList(),
    val savedItemIds: Set<String> = emptySet()
) {
    val universityName: String get() = qualifications.lastOrNull()?.boardOrUniversity ?: ""
    val academicYear: String get() = qualifications.lastOrNull()?.let { "${it.startYear}-${it.endYear}" } ?: ""
    val stream: String get() = qualifications.lastOrNull()?.specialization ?: ""
    val educationLevel: String get() = qualifications.lastOrNull()?.level ?: ""

    /**
     * Extracts crisp, professional 1-2 character uppercase initials from student name.
     * e.g., "Rohan Salunke" -> "RS", "Pooja" -> "P", "" -> "MH"
     */
    val initials: String get() {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return "MH"
        val parts = trimmed.split("\\s+".toRegex()).filter { it.isNotBlank() }
        return when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts.size == 1 && parts[0].isNotEmpty() -> "${parts[0].take(2)}".uppercase()
            else -> "MH"
        }
    }

    /**
     * Resolves the active avatar display image target:
     * 1. Local cached file URI (offline-first, highest speed)
     * 2. Remote photo URL / Supabase signed URL
     * 3. null (meaning generate initials avatar)
     */
    val activeAvatarImage: String? get() {
        return when {
            avatarLocalCacheUri.isNotBlank() -> avatarLocalCacheUri
            photoUrl.isNotBlank() -> photoUrl
            else -> null
        }
    }

    companion object {
        fun createEmpty(studentId: String = "MSC-STD-${System.currentTimeMillis() % 100000}", name: String = "", email: String = ""): StudentProfile {
            return StudentProfile(
                studentId = studentId,
                name = name,
                photoUrl = "",
                avatarPath = "",
                avatarUpdatedAt = 0L,
                avatarSizeBytes = 0L,
                avatarMimeType = "image/webp",
                avatarLocalCacheUri = "",
                dateOfBirth = "",
                age = 18,
                gender = "Not Specified",
                mobile = "",
                email = email,
                preferredLanguage = "English",
                state = "Maharashtra",
                district = "",
                taluka = "",
                localArea = "",
                category = "General",
                familyIncomeRange = "Not Specified",
                disabilityStatus = "No",
                minorityStatus = "No",
                currentCollege = "",
                currentCourse = "",
                profileStrengthScore = 0,
                qualifications = emptyList(),
                skills = emptyList(),
                bio = "",
                interests = emptyList(),
                careerGoals = emptyList(),
                savedItemIds = emptySet()
            )
        }
    }
}
