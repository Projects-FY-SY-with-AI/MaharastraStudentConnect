package com.example.data.models

import java.util.UUID

data class College(
    val id: String,
    val name: String,
    val shortName: String,
    val district: String,
    val taluka: String,
    val location: String,
    val collegeType: String, // Government, Autonomous, Private, Deemed
    val affiliation: String, // e.g. Savitribai Phule Pune University
    val courseIds: List<String>,
    val studentCapacity: Int,
    val feeRange: String,
    val rating: Double,
    val facilities: List<String>,
    val isScholarshipCompatible: Boolean = true,
    val heroImageUrl: String = "",
    val description: String = "",
    // Phase 9 Education Intelligence Fields
    val officialWebsite: String = "https://unipune.ac.in",
    val officialContact: String = "+91 20 2569 0000",
    val officialEmail: String = "info@college.edu.in",
    val establishmentYear: Int = 1950,
    val pincode: String = "411004",
    val latitude: Double? = 18.5204,
    val longitude: Double? = 73.8567,
    val universityId: String = "univ_sppu",
    val institutionCategory: InstitutionType = InstitutionType.AUTONOMOUS,
    val isAutonomous: Boolean = true,
    val isGovernment: Boolean = false,
    val minorityStatus: String? = null,
    val hostelAvailable: Boolean = true,
    val genderRestriction: String = "Co-ed", // Co-ed, Women Only, Men Only
    val naacGrade: String = "A+",
    val nbaAccredited: Boolean = true,
    val approvalAuthority: String = "AICTE / UGC / DTE Maharashtra",
    val lastVerifiedAt: String = "13 Aug 2026",
    val verificationStatus: SourceVerificationStatus = SourceVerificationStatus.VERIFIED,
    val provenance: ProvenanceMetadata = ProvenanceMetadata(
        sourceName = "Directorate of Higher Education / University Portal",
        sourceUrl = "https://dhemis.maharashtra.gov.in",
        verificationStatus = SourceVerificationStatus.VERIFIED,
        lastVerifiedDate = "13 Aug 2026",
        confidence = "HIGH"
    )
)

data class Course(
    val id: String,
    val name: String,
    val category: String, // Computer Science, Engineering, Commerce, Arts, Science, Medical, Law, Management, Agriculture, ITI, Diploma, Skill Development
    val durationYears: String,
    val degreeType: String, // B.Sc, B.Tech, Diploma, Certificate, M.Sc, etc.
    val requiredQualification: String,
    val avgFeePerYear: String,
    val skillsLearned: List<String>,
    val careerPaths: List<String>,
    val description: String = "",
    val level: DegreeLevel = DegreeLevel.UNDERGRADUATE,
    val stream: StreamType = StreamType.COMPUTER_SCIENCE_IT,
    val officialSyllabusUrl: String = "https://unipune.ac.in/syllabi"
)

enum class ShortlistPriority(val displayName: String, val badgeColorHex: String) {
    DREAM("Dream Option", "#E65100"),
    TARGET("Target Option", "#1976D2"),
    SAFE("Safe Option", "#2E7D32"),
    INTERESTED("Interested", "#0288D1"),
    COMPARING("Under Comparison", "#7B1FA2")
}

data class CollegeShortlistItem(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String,
    val collegeId: String,
    val listName: String = "Main Shortlist", // e.g. "B.Sc CS Options", "Pune Tech Colleges"
    val priority: ShortlistPriority = ShortlistPriority.TARGET,
    val targetCourseId: String? = null,
    val notes: String = "",
    val addedAt: Long = System.currentTimeMillis()
)

data class CollegeResearchChecklist(
    val collegeId: String,
    val studentId: String,
    val checkedCourses: Boolean = false,
    val checkedEligibility: Boolean = false,
    val checkedFees: Boolean = false,
    val checkedAdmissionDates: Boolean = false,
    val checkedHostel: Boolean = false,
    val visitedOfficialWebsite: Boolean = false,
    val addedToShortlist: Boolean = false,
    val privateNotes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

data class CollegeStudentNote(
    val id: String = UUID.randomUUID().toString(),
    val collegeId: String,
    val studentId: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isPrivate: Boolean = true
)

data class AdmissionNotice(
    val id: String = UUID.randomUUID().toString(),
    val collegeId: String,
    val collegeName: String,
    val title: String,
    val degreeLevel: String = "Undergraduate",
    val academicYear: String = "2026-2027",
    val startDate: String = "15 Jun 2026",
    val deadlineDate: String = "28 Aug 2026",
    val capRoundStage: String = "CAP Round II", // Direct, CAP Round I, CAP Round II, Institutional Round
    val entranceRequirement: String = "MHT-CET / 12th Board Merit",
    val requiredDocuments: List<String> = listOf("10th & 12th Marksheets", "Domicile Certificate", "Caste Certificate (if applicable)", "MahaDBT Income Cert"),
    val officialApplicationLink: String = "https://fe2026.mahacet.org",
    val seatIntakeVerified: Boolean = true,
    val sourceName: String = "State Common Entrance Test Cell, Maharashtra",
    val lastVerifiedDate: String = "13 Aug 2026",
    val isUrgent: Boolean = false
)

data class CollegeMatchResult(
    val collegeId: String,
    val matchPercentage: Int,
    val positiveFactors: List<String>,
    val cautionFactors: List<String>,
    val courseMatchFound: Boolean,
    val locationMatch: Boolean,
    val feeAffordable: Boolean,
    val careerAlignment: Boolean
)

