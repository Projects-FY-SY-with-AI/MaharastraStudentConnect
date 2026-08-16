package com.example.data.models

enum class DocumentCategory(val displayName: String, val description: String) {
    IDENTITY("Identity & Domicile", "Aadhaar, Maharashtra Domicile, PAN & identity proofs"),
    CATEGORY_ELIGIBILITY("Category & Eligibility", "Income, Caste, Validity, Non-Creamy Layer, EWS"),
    ACADEMIC("Academic Records", "10th, 12th, Diploma, Degree Marksheets, Bonafide, Fee Receipts"),
    CAREER_PORTFOLIO("Career & Portfolio", "Resume, Skill Certificates, Project Reports, Experience"),
    OTHER("Custom & Other", "Custom student documents, affidavits & references")
}

enum class DocumentType(
    val displayName: String,
    val isMahaDbtRequired: Boolean = false,
    val category: DocumentCategory = DocumentCategory.ACADEMIC,
    val maxSizeBytes: Long = 15 * 1024 * 1024L
) {
    // Identity
    AADHAAR_NPCI("Aadhaar-linked Bank Account Proof", true, DocumentCategory.IDENTITY, 5 * 1024 * 1024L),
    DOMICILE("Maharashtra Domicile Certificate", true, DocumentCategory.IDENTITY, 5 * 1024 * 1024L),
    PAN_CARD("PAN Card / ID Proof", false, DocumentCategory.IDENTITY, 5 * 1024 * 1024L),

    // Category & Eligibility
    INCOME("Family Income Certificate (Tahshildar)", true, DocumentCategory.CATEGORY_ELIGIBILITY, 10 * 1024 * 1024L),
    CASTE("Caste Certificate", true, DocumentCategory.CATEGORY_ELIGIBILITY, 10 * 1024 * 1024L),
    CASTE_VALIDITY("Caste Validity Certificate", true, DocumentCategory.CATEGORY_ELIGIBILITY, 10 * 1024 * 1024L),
    NON_CREAMY_LAYER("Non-Creamy Layer Certificate", true, DocumentCategory.CATEGORY_ELIGIBILITY, 10 * 1024 * 1024L),
    EWS("EWS Eligibility Certificate", false, DocumentCategory.CATEGORY_ELIGIBILITY, 10 * 1024 * 1024L),

    // Academic
    MARKSHEET_10("Class 10 (SSC) Marksheet", false, DocumentCategory.ACADEMIC, 15 * 1024 * 1024L),
    MARKSHEET_12("Class 12 (HSC) Marksheet", false, DocumentCategory.ACADEMIC, 15 * 1024 * 1024L),
    MARKSHEET_DIPLOMA("Diploma Marksheet", false, DocumentCategory.ACADEMIC, 15 * 1024 * 1024L),
    MARKSHEET_DEGREE("Degree Semester Marksheet", true, DocumentCategory.ACADEMIC, 15 * 1024 * 1024L),
    BONAFIDE("College Bonafide Certificate", true, DocumentCategory.ACADEMIC, 10 * 1024 * 1024L),
    FEE_RECEIPT("College Fee Receipt", true, DocumentCategory.ACADEMIC, 10 * 1024 * 1024L),

    // Career & Portfolio
    RESUME_PDF("Targeted Resume / CV", false, DocumentCategory.CAREER_PORTFOLIO, 25 * 1024 * 1024L),
    SKILL_CERTIFICATE("Technical / Skill Certificate", false, DocumentCategory.CAREER_PORTFOLIO, 25 * 1024 * 1024L),
    EXPERIENCE_LETTER("Work / Internship Experience Letter", false, DocumentCategory.CAREER_PORTFOLIO, 25 * 1024 * 1024L),

    // Other
    OTHER("Custom Document", false, DocumentCategory.OTHER, 25 * 1024 * 1024L)
}

enum class DocumentStatus {
    MISSING,
    UPLOADING,
    UPLOADED,
    FAILED,
    EXPIRED,
    NEEDS_REVIEW
}

enum class DocumentVerificationStatus {
    NOT_SUBMITTED,
    PENDING,
    VERIFIED,
    REJECTED
}

data class StudentDocument(
    val id: String,
    val userId: String = "",
    val documentType: DocumentType,
    val displayName: String,
    val storagePath: String? = null,
    val mimeType: String = "application/pdf",
    val fileSizeBytes: Long = 0L,
    val status: DocumentStatus = DocumentStatus.MISSING,
    val verificationStatus: DocumentVerificationStatus = DocumentVerificationStatus.NOT_SUBMITTED,
    val uploadedAt: String? = null,
    val expiresAt: String? = null,
    val customFileName: String? = null,
    val category: DocumentCategory = documentType.category,
    val tags: List<String> = emptyList(),
    val createdAt: String = "2026-08-13",
    val updatedAt: String = "2026-08-13"
) {
    val isExpired: Boolean get() = status == DocumentStatus.EXPIRED || (expiresAt != null && expiresAt < "2026-08-15")
    val isUploaded: Boolean get() = status == DocumentStatus.UPLOADED && !storagePath.isNullOrBlank()
}

// Backward-compatibility bridge
typealias StudentDocumentItem = StudentDocument
