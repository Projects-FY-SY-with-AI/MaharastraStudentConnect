package com.example.data.repository

import com.example.data.models.DataConfidence
import com.example.data.models.DataSourceInfo
import com.example.data.models.NoticeCategory
import com.example.data.models.NoticeNormalization
import com.example.data.models.NoticePriority
import com.example.data.models.NoticePriorityEngine
import com.example.data.models.SourceType
import com.example.data.models.StudentAcademicContext
import com.example.data.models.StudentNotice
import com.example.data.models.SourceVerificationStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StudentNoticeRepository {

    private val _notices = MutableStateFlow<List<StudentNotice>>(emptyList())
    val notices: StateFlow<List<StudentNotice>> = _notices.asStateFlow()

    private val _lastRefreshedAt = MutableStateFlow("13 Aug 2026, 03:30 PM")
    val lastRefreshedAt: StateFlow<String> = _lastRefreshedAt.asStateFlow()

    private val _isOfflineCached = MutableStateFlow(false)
    val isOfflineCached: StateFlow<Boolean> = _isOfflineCached.asStateFlow()

    init {
        loadDefaultNotices(StudentAcademicContext())
    }

    fun loadDefaultNotices(context: StudentAcademicContext) {
        val nowStr = "13 Aug 2026, 03:30 PM"
        
        val rawNotices = listOf(
            StudentNotice(
                id = "not_1",
                title = "SPPU Semester II B.Sc Computer Science Practical Exam Schedule Released",
                description = "The Examination Cell of Savitribai Phule Pune University has released the official timetable for Semester II practical exams. Batch allocations are posted on the departmental portal.",
                category = NoticeCategory.EXAM,
                priority = NoticePriority.HIGH,
                sourceUrl = "https://unipune.ac.in/examination/bsc_cs_sem2_practicals.pdf",
                publishedAt = "13 Aug 2026, 09:00 AM",
                deadline = "25 Aug 2026",
                courseIds = listOf(context.courseId, "crs_cs"),
                collegeIds = listOf(context.collegeId, "col_1"),
                universityIds = listOf(context.universityId ?: "univ_sppu"),
                sourceInfo = DataSourceInfo(
                    sourceName = "SPPU Examination Department",
                    sourceUrl = "https://unipune.ac.in",
                    sourceType = SourceType.EXAMINATION_CELL,
                    fetchedAt = nowStr,
                    publishedAt = "13 Aug 2026, 09:00 AM",
                    lastVerifiedAt = nowStr,
                    verificationStatus = SourceVerificationStatus.VERIFIED,
                    confidence = DataConfidence.HIGH
                ),
                createdAt = nowStr,
                contentHash = NoticeNormalization.generateContentHash(
                    "https://unipune.ac.in/examination/bsc_cs_sem2_practicals.pdf",
                    "SPPU Semester II B.Sc Computer Science Practical Exam Schedule Released",
                    "13 Aug 2026"
                ),
                isUpdated = true,
                updateNotes = "Batch 3 timings shifted to 02:00 PM as per official revision notice."
            ),
            StudentNotice(
                id = "not_2",
                title = "MahaDBT Scholarship Aadhaar-NPCI Bank Seeding Mandatory Reminder",
                description = "All students applying for EBC / Rajarshi Shahu Maharaj Scholarship must verify their active bank account is linked to NPCI mapper before 20th August 2026.",
                category = NoticeCategory.SCHOLARSHIP,
                priority = NoticePriority.HIGH,
                sourceUrl = "https://mahadbt.maharashtra.gov.in/notices/npci_seeding_aug2026.pdf",
                publishedAt = "12 Aug 2026, 04:15 PM",
                deadline = "20 Aug 2026",
                courseIds = emptyList(),
                collegeIds = emptyList(),
                universityIds = emptyList(),
                sourceInfo = DataSourceInfo(
                    sourceName = "MahaDBT Official Portal",
                    sourceUrl = "https://mahadbt.maharashtra.gov.in",
                    sourceType = SourceType.GOVERNMENT_PORTAL,
                    fetchedAt = nowStr,
                    publishedAt = "12 Aug 2026, 04:15 PM",
                    lastVerifiedAt = nowStr,
                    verificationStatus = SourceVerificationStatus.VERIFIED,
                    confidence = DataConfidence.HIGH
                ),
                createdAt = nowStr,
                contentHash = NoticeNormalization.generateContentHash(
                    "https://mahadbt.maharashtra.gov.in/notices/npci_seeding_aug2026.pdf",
                    "MahaDBT Scholarship Aadhaar-NPCI Bank Seeding Mandatory Reminder",
                    "12 Aug 2026"
                )
            ),
            StudentNotice(
                id = "not_3",
                title = "COEP Tech Campus Recruitment Drive: Tata Consultancy Services & Persistent Systems",
                description = "On-campus placement registration opened for final year and pre-final year B.Tech/B.Sc CS students. Eligible CGPA cutoff: 6.5 and above.",
                category = NoticeCategory.PLACEMENT,
                priority = NoticePriority.HIGH,
                sourceUrl = "https://www.coep.org.in/placements/drives/tcs_persistent_2026",
                publishedAt = "11 Aug 2026, 11:30 AM",
                deadline = "18 Aug 2026",
                courseIds = listOf(context.courseId, "crs_cs"),
                collegeIds = listOf(context.collegeId, "col_1"),
                universityIds = emptyList(),
                sourceInfo = DataSourceInfo(
                    sourceName = "COEP Training & Placement Cell",
                    sourceUrl = "https://www.coep.org.in/placements",
                    sourceType = SourceType.PLACEMENT_CELL,
                    fetchedAt = nowStr,
                    publishedAt = "11 Aug 2026, 11:30 AM",
                    lastVerifiedAt = nowStr,
                    verificationStatus = SourceVerificationStatus.VERIFIED,
                    confidence = DataConfidence.HIGH
                ),
                createdAt = nowStr,
                contentHash = NoticeNormalization.generateContentHash(
                    "https://www.coep.org.in/placements/drives/tcs_persistent_2026",
                    "COEP Tech Campus Recruitment Drive",
                    "11 Aug 2026"
                )
            ),
            StudentNotice(
                id = "not_4",
                title = "Department of CS Internal Project Submission Guidelines & Rubric",
                description = "Mini-project milestone 2 submission portal is live on Moodle. PDF report and GitHub repository URL required.",
                category = NoticeCategory.ACADEMIC,
                priority = NoticePriority.MEDIUM,
                sourceUrl = "https://www.coep.org.in/departments/cs/moodle/project_rubric",
                publishedAt = "10 Aug 2026, 02:00 PM",
                deadline = "28 Aug 2026",
                courseIds = listOf(context.courseId, "crs_cs"),
                collegeIds = listOf(context.collegeId, "col_1"),
                universityIds = emptyList(),
                sourceInfo = DataSourceInfo(
                    sourceName = "COEP Department of Computer Science",
                    sourceUrl = "https://www.coep.org.in/departments/cs",
                    sourceType = SourceType.DEPARTMENT_PAGE,
                    fetchedAt = nowStr,
                    publishedAt = "10 Aug 2026, 02:00 PM",
                    lastVerifiedAt = nowStr,
                    verificationStatus = SourceVerificationStatus.VERIFIED,
                    confidence = DataConfidence.HIGH
                ),
                createdAt = nowStr,
                contentHash = NoticeNormalization.generateContentHash(
                    "https://www.coep.org.in/departments/cs/moodle/project_rubric",
                    "Department of CS Internal Project Submission Guidelines",
                    "10 Aug 2026"
                )
            ),
            StudentNotice(
                id = "not_5",
                title = "Monsoon Earn & Learn Scheme Second Installment Disbursement Notice",
                description = "Work log verification complete for July 2026. Approved stipends will be credited directly to registered Aadhaar-linked bank accounts by August 16.",
                category = NoticeCategory.SCHOLARSHIP,
                priority = NoticePriority.MEDIUM,
                sourceUrl = "https://www.coep.org.in/studentwelfare/earnlearn_july2026",
                publishedAt = "09 Aug 2026, 01:00 PM",
                deadline = "16 Aug 2026",
                courseIds = emptyList(),
                collegeIds = listOf(context.collegeId, "col_1"),
                universityIds = emptyList(),
                sourceInfo = DataSourceInfo(
                    sourceName = "COEP Student Welfare Board",
                    sourceUrl = "https://www.coep.org.in/studentwelfare",
                    sourceType = SourceType.COLLEGE_WEBSITE,
                    fetchedAt = nowStr,
                    publishedAt = "09 Aug 2026, 01:00 PM",
                    lastVerifiedAt = nowStr,
                    verificationStatus = SourceVerificationStatus.VERIFIED,
                    confidence = DataConfidence.HIGH
                ),
                createdAt = nowStr,
                contentHash = NoticeNormalization.generateContentHash(
                    "https://www.coep.org.in/studentwelfare/earnlearn_july2026",
                    "Monsoon Earn & Learn Scheme Second Installment",
                    "09 Aug 2026"
                )
            )
        )

        // Rank by NoticePriorityEngine
        val rankedNotices = rawNotices.map { notice ->
            val computedPriority = NoticePriorityEngine.calculateNoticePriority(notice, context)
            notice.copy(priority = computedPriority)
        }.sortedWith(compareByDescending<StudentNotice> { it.priority.ordinal }.thenByDescending { it.publishedAt })

        _notices.value = rankedNotices
        _lastRefreshedAt.value = nowStr
        _isOfflineCached.value = false
    }

    fun getFilteredNotices(
        categoryFilter: NoticeCategory? = null,
        priorityFilter: NoticePriority? = null
    ): List<StudentNotice> {
        return _notices.value.filter { notice ->
            (categoryFilter == null || notice.category == categoryFilter) &&
                    (priorityFilter == null || notice.priority == priorityFilter)
        }
    }
}
