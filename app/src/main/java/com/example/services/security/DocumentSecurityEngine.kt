package com.example.services.security

import com.example.data.models.DocumentSecurityStatus
import com.example.data.models.DocumentType
import com.example.data.validator.AllowedDocumentTypes
import java.util.UUID

/**
 * Phase 14 Document Security & Vault Hardening Engine
 * Enforces user-scoped storage paths, filename sanitization, double-extension blocks, and signed URL generation.
 */
class DocumentSecurityEngine {

    companion object {
        const val PRIVATE_VAULT_BUCKET = "student_vault_private"
        const val MAX_FILE_SIZE_BYTES = 1_048_576L // 1 MB
        const val SIGNED_URL_TTL_SECONDS = 300 // 5 minutes strict
    }

    private val DANGEROUS_EXTENSIONS = setOf(
        "exe", "bat", "cmd", "sh", "bin", "apk", "jar", "js", "vbs", "ps1", "php", "py", "elf", "scr"
    )

    fun sanitizeFilename(rawFilename: String): String {
        // Strip path traversal characters and non-alphanumeric noise
        var clean = rawFilename.replace(Regex("[/\\\\:*?\"<>|]"), "_")
            .replace(Regex("\\s+"), "_")
            .replace(Regex("[^a-zA-Z0-9._-]"), "")

        if (clean.isBlank()) {
            clean = "document_${System.currentTimeMillis()}"
        }
        return clean
    }

    fun validateUploadedFile(
        fileName: String,
        fileSizeBytes: Long,
        declaredMimeType: String?
    ): DocumentValidationReport {
        val sanitizedName = sanitizeFilename(fileName)

        // 1. File size check
        if (fileSizeBytes <= 0) {
            return DocumentValidationReport(
                isValid = false,
                sanitizedFileName = sanitizedName,
                status = DocumentSecurityStatus.REJECTED_MALWARE,
                failureReason = "The uploaded file is empty (0 bytes) or corrupt."
            )
        }
        if (fileSizeBytes > MAX_FILE_SIZE_BYTES) {
            val kb = fileSizeBytes / 1024
            return DocumentValidationReport(
                isValid = false,
                sanitizedFileName = sanitizedName,
                status = DocumentSecurityStatus.REJECTED_MALWARE,
                failureReason = "File size ($kb KB) exceeds the maximum allowed limit of 1,024 KB (1 MB)."
            )
        }

        // 2. Double-extension & executable check (e.g. certificate.pdf.exe)
        val parts = sanitizedName.lowercase().split(".")
        if (parts.size > 2) {
            for (i in 1 until parts.size) {
                if (DANGEROUS_EXTENSIONS.contains(parts[i])) {
                    return DocumentValidationReport(
                        isValid = false,
                        sanitizedFileName = sanitizedName,
                        status = DocumentSecurityStatus.REJECTED_MALWARE,
                        failureReason = "Prohibited executable extension detected in filename: '${parts[i]}'"
                    )
                }
            }
        }

        val extension = parts.lastOrNull() ?: ""
        if (DANGEROUS_EXTENSIONS.contains(extension)) {
            return DocumentValidationReport(
                isValid = false,
                sanitizedFileName = sanitizedName,
                status = DocumentSecurityStatus.REJECTED_MALWARE,
                failureReason = "Executable and script files (.${extension}) are strictly prohibited."
            )
        }

        // 3. MIME type validation
        if (!AllowedDocumentTypes.isAllowed(declaredMimeType)) {
            return DocumentValidationReport(
                isValid = false,
                sanitizedFileName = sanitizedName,
                status = DocumentSecurityStatus.REJECTED_MALWARE,
                failureReason = "Unsupported document format. Only PDF, JPEG, and PNG files are accepted."
            )
        }

        return DocumentValidationReport(
            isValid = true,
            sanitizedFileName = sanitizedName,
            status = DocumentSecurityStatus.SECURE_ENCRYPTED,
            failureReason = null
        )
    }

    fun generatePrivateVaultPath(userId: String, documentType: DocumentType, fileName: String): String {
        val sanitized = sanitizeFilename(fileName)
        val folder = documentType.name.lowercase()
        return "$PRIVATE_VAULT_BUCKET/$userId/$folder/${UUID.randomUUID().toString().take(8)}_$sanitized"
    }

    fun generateTemporarySignedUrl(storagePath: String): String {
        val expiresAt = System.currentTimeMillis() / 1000 + SIGNED_URL_TTL_SECONDS
        return "https://mock-supabase-vault.msc.edu.in/storage/v1/object/sign/$storagePath?token=sec_sig_${UUID.randomUUID().toString().take(12)}&expires=$expiresAt"
    }
}

data class DocumentValidationReport(
    val isValid: Boolean,
    val sanitizedFileName: String,
    val status: DocumentSecurityStatus,
    val failureReason: String?
)
