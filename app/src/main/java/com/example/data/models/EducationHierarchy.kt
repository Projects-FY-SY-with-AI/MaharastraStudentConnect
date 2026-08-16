package com.example.data.models

import java.util.UUID

enum class InstitutionType(val displayName: String) {
    GOVERNMENT("Government College"),
    GOVERNMENT_AIDED("Government Aided College"),
    PRIVATE_UNAIDED("Private College"),
    AUTONOMOUS("Autonomous College"),
    UNIVERSITY_DEPARTMENT("University Department"),
    ENGINEERING_INSTITUTE("Engineering Institute"),
    POLYTECHNIC("Polytechnic / Diploma"),
    MEDICAL_COLLEGE("Medical & Health Sciences"),
    LAW_COLLEGE("Law College"),
    ARTS_COMMERCE_SCIENCE("Arts, Commerce & Science"),
    MANAGEMENT_INSTITUTE("Management / MBA Institute"),
    AGRICULTURE_COLLEGE("Agriculture & Agri-Tech"),
    PHARMACY_COLLEGE("Pharmacy Institute"),
    ARCHITECTURE_COLLEGE("Architecture & Planning"),
    VOCATIONAL_SKILL_INSTITUTE("Vocational & Skill Institute"),
    OTHER("Other")
}

enum class UniversityType(val displayName: String) {
    STATE_PUBLIC("State Public University"),
    DEEMED_UNIVERSITY("Deemed to be University"),
    CENTRAL_UNIVERSITY("Central University"),
    PRIVATE_UNIVERSITY("State Private University"),
    AUTONOMOUS_BOARD("Autonomous Education Board / MSBTE"),
    TECHNICAL_AUTHORITY("Technical Education Authority / DTE")
}

enum class DegreeLevel(val displayName: String) {
    CERTIFICATE("Certificate"),
    DIPLOMA("Diploma"),
    UNDERGRADUATE("Undergraduate (UG)"),
    POSTGRADUATE("Postgraduate (PG)"),
    DOCTORAL("Doctoral (Ph.D)"),
    PROFESSIONAL("Professional"),
    VOCATIONAL("Vocational")
}

enum class StreamType(val displayName: String) {
    COMPUTER_SCIENCE_IT("Computer Science & IT"),
    ENGINEERING_TECH("Engineering & Technology"),
    COMMERCE_FINANCE("Commerce & Management"),
    PURE_APPLIED_SCIENCES("Pure & Applied Sciences"),
    ARTS_HUMANITIES("Arts & Social Sciences"),
    AGRICULTURE_ALLIED("Agriculture & Agri-Tech"),
    HEALTHCARE_MEDICAL("Medical & Healthcare"),
    LAW_LEGAL_STUDIES("Law & Legal Studies"),
    SKILL_VOCATIONAL("Vocational & Trades")
}

data class University(
    val id: String,
    val name: String,
    val shortName: String,
    val type: UniversityType,
    val officialWebsite: String,
    val districtHeadquarters: String,
    val verificationStatus: SourceVerificationStatus = SourceVerificationStatus.VERIFIED,
    val officialSources: List<String> = emptyList(),
    val establishedYear: Int = 1949,
    val description: String = ""
)

data class AcademicCourse(
    val id: String,
    val name: String,
    val shortName: String,
    val degreeType: String, // e.g. "B.Sc", "B.Tech", "Diploma", "B.Com"
    val stream: StreamType,
    val level: DegreeLevel,
    val duration: String, // e.g. "3 Years", "4 Years"
    val eligibilitySummary: String,
    val courseCode: String? = null,
    val department: String,
    val officialSourceUrl: String,
    val verificationStatus: SourceVerificationStatus = SourceVerificationStatus.VERIFIED,
    val careerProspects: List<String> = emptyList(),
    val keySubjects: List<String> = emptyList()
)

data class CollegeCourseOffering(
    val id: String = UUID.randomUUID().toString(),
    val collegeId: String,
    val courseId: String,
    val courseName: String,
    val departmentName: String,
    val academicYear: String = "2026-2027",
    val availabilityStatus: String = "Open for Admission",
    val verifiedFeesPerYear: String? = null, // e.g. "₹24,500 / year"
    val feeSourceUrl: String? = null,
    val feeLastVerifiedDate: String = "13 Aug 2026",
    val intakeCapacity: Int? = 120,
    val eligibilityRuleText: String = "Class 12 Science with Min 50% marks",
    val admissionMode: String = "MHT-CET / Merit CAP Round",
    val officialSyllabusUrl: String? = null
)

data class AccreditationInfo(
    val naacGrade: String? = "A+", // A++, A+, A, B++, B, NA
    val naacCgpa: Double? = 3.45,
    val naacValidUntil: String? = "2028",
    val nbaAccredited: Boolean = true,
    val aicteApproved: Boolean = true,
    val ugc2f12bRecognized: Boolean = true,
    val nirfRankBand: String? = "Top 100 in Maharashtra",
    val verificationSource: String = "NAAC Official Portal (naac.gov.in)",
    val verifiedDate: String = "13 Aug 2026",
    val verificationStatus: SourceVerificationStatus = SourceVerificationStatus.VERIFIED
)

data class ProvenanceMetadata(
    val sourceName: String,
    val sourceUrl: String,
    val verificationStatus: SourceVerificationStatus = SourceVerificationStatus.VERIFIED,
    val lastVerifiedDate: String = "13 Aug 2026",
    val confidence: String = "HIGH" // HIGH, MEDIUM, COMMUNITY_REPORTED
)
