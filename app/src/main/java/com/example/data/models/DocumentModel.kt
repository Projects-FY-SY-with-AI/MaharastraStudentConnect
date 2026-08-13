package com.example.data.models

enum class DocumentType(val displayName: String, val isMahaDbtRequired: Boolean = false) {
    DOMICILE("Maharashtra Domicile Certificate", true),
    INCOME("Family Income Certificate", true),
    CASTE("Caste Certificate", true),
    CASTE_VALIDITY("Caste Validity Certificate", true),
    EWS("EWS Eligibility Certificate", false),
    AADHAAR_NPCI("Aadhaar-linked Bank Account Proof", true),
    BONAFIDE("College Bonafide Certificate", true),
    FEE_RECEIPT("College Fee Receipt", true),
    MARKSHEET_10("Class 10 Marksheet", false),
    MARKSHEET_12("Class 12 Marksheet", false),
    MARKSHEET_DIPLOMA("Diploma Marksheet", false),
    MARKSHEET_DEGREE("Degree Semester Marksheet", true),
    OTHER("Other Supporting Document", false)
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
    val userId: String = "guest_rohan_001",
    val documentType: DocumentType,
    val displayName: String,
    val storagePath: String? = null,
    val mimeType: String = "application/pdf",
    val fileSizeBytes: Long = 0L,
    val status: DocumentStatus = DocumentStatus.MISSING,
    val verificationStatus: DocumentVerificationStatus = DocumentVerificationStatus.NOT_SUBMITTED,
    val uploadedAt: String? = null,
    val expiresAt: String? = null,
    val createdAt: String = "2026-08-13",
    val updatedAt: String = "2026-08-13"
)

// Backward-compatibility bridge
typealias StudentDocumentItem = StudentDocument
