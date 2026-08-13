package com.example.data.models

data class StudentAcademicContext(
    val collegeId: String = "col_1",
    val collegeName: String = "College of Engineering Pune (COEP Tech)",
    val universityId: String? = "univ_sppu",
    val universityName: String? = "Savitribai Phule Pune University (SPPU)",
    val courseId: String = "crs_cs",
    val courseName: String = "B.Sc Computer Science / B.Tech CSE",
    val departmentId: String? = "dept_cs",
    val departmentName: String? = "Department of Computer Science & Engineering",
    val academicYear: String = "2026-2027",
    val semester: Int = 2
)

enum class CollegeSourceType {
    COLLEGE_WEBSITE,
    NOTICE_BOARD,
    DEPARTMENT,
    UNIVERSITY,
    EXAMINATION,
    SCHOLARSHIP,
    PLACEMENT,
    CAREER,
    ADMISSION,
    TIMETABLE,
    RESULT
}

data class CollegeSourceRegistry(
    val id: String,
    val collegeId: String,
    val sourceName: String,
    val sourceType: CollegeSourceType,
    val sourceUrl: String,
    val isOfficial: Boolean = true,
    val courseId: String? = null,
    val department: String? = null,
    val lastCheckedAt: String,
    val lastSuccessfulFetch: String?,
    val verificationStatus: SourceVerificationStatus = SourceVerificationStatus.VERIFIED,
    val active: Boolean = true
)

object CollegeSourceDiscoveryService {
    fun discoverOfficialSources(context: StudentAcademicContext): List<CollegeSourceRegistry> {
        val nowStr = "13 Aug 2026, 03:30 PM"
        return listOf(
            CollegeSourceRegistry(
                id = "src_1",
                collegeId = context.collegeId,
                sourceName = "${context.collegeName} Official Notice Board",
                sourceType = CollegeSourceType.NOTICE_BOARD,
                sourceUrl = "https://www.coep.org.in/notices",
                isOfficial = true,
                lastCheckedAt = nowStr,
                lastSuccessfulFetch = nowStr,
                verificationStatus = SourceVerificationStatus.VERIFIED
            ),
            CollegeSourceRegistry(
                id = "src_2",
                collegeId = context.collegeId,
                sourceName = "${context.departmentName ?: "Department"} Cell",
                sourceType = CollegeSourceType.DEPARTMENT,
                sourceUrl = "https://www.coep.org.in/departments/cs/notices",
                isOfficial = true,
                courseId = context.courseId,
                department = context.departmentId,
                lastCheckedAt = nowStr,
                lastSuccessfulFetch = nowStr,
                verificationStatus = SourceVerificationStatus.VERIFIED
            ),
            CollegeSourceRegistry(
                id = "src_3",
                collegeId = context.collegeId,
                sourceName = "${context.universityName ?: "University"} Exam & Timetable Portal",
                sourceType = CollegeSourceType.EXAMINATION,
                sourceUrl = "https://unipune.ac.in/examination_schedules",
                isOfficial = true,
                lastCheckedAt = nowStr,
                lastSuccessfulFetch = nowStr,
                verificationStatus = SourceVerificationStatus.VERIFIED
            ),
            CollegeSourceRegistry(
                id = "src_4",
                collegeId = context.collegeId,
                sourceName = "${context.collegeName} Training & Placement Cell",
                sourceType = CollegeSourceType.PLACEMENT,
                sourceUrl = "https://www.coep.org.in/placements/drives2026",
                isOfficial = true,
                lastCheckedAt = nowStr,
                lastSuccessfulFetch = nowStr,
                verificationStatus = SourceVerificationStatus.VERIFIED
            )
        )
    }
}
