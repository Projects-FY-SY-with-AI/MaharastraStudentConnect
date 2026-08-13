package com.example.data.validator

import java.util.Locale

object AllowedDocumentTypes {
    const val PDF = "application/pdf"
    const val JPEG = "image/jpeg"
    const val JPG = "image/jpg"
    const val PNG = "image/png"

    val ALL = listOf(PDF, JPEG, JPG, PNG)

    fun isAllowed(mimeType: String?): Boolean {
        if (mimeType.isNullOrBlank()) return false
        val clean = mimeType.lowercase().trim()
        return ALL.contains(clean)
    }

    fun getHumanReadableFormat(mimeType: String?): String {
        return when (mimeType?.lowercase()?.trim()) {
            PDF -> "PDF Document"
            JPEG, JPG -> "JPEG Image"
            PNG -> "PNG Image"
            else -> "Document"
        }
    }
}

sealed interface DocumentValidationResult {
    object Valid : DocumentValidationResult
    data class Invalid(val userMessage: String) : DocumentValidationResult
}

object DocumentValidator {
    const val MAX_DOCUMENT_SIZE_BYTES: Long = 1_048_576L // 1 MB strictly

    fun validateFileSize(sizeBytes: Long): DocumentValidationResult {
        return if (sizeBytes > MAX_DOCUMENT_SIZE_BYTES) {
            val actualFormatted = formatFileSize(sizeBytes)
            val maxFormatted = formatFileSize(MAX_DOCUMENT_SIZE_BYTES)
            DocumentValidationResult.Invalid("This file is $actualFormatted. The maximum allowed size is $maxFormatted.")
        } else if (sizeBytes <= 0) {
            DocumentValidationResult.Invalid("The selected file appears to be empty or corrupted (0 bytes).")
        } else {
            DocumentValidationResult.Valid
        }
    }

    fun validateMimeType(mimeType: String?): DocumentValidationResult {
        return if (AllowedDocumentTypes.isAllowed(mimeType)) {
            DocumentValidationResult.Valid
        } else {
            DocumentValidationResult.Invalid("Unsupported file type '${mimeType ?: "unknown"}'. Only PDF, JPEG, and PNG documents under 1 MB are allowed.")
        }
    }

    fun validateDocument(sizeBytes: Long, mimeType: String?, fileName: String): DocumentValidationResult {
        val sizeCheck = validateFileSize(sizeBytes)
        if (sizeCheck is DocumentValidationResult.Invalid) return sizeCheck

        val mimeCheck = validateMimeType(mimeType)
        if (mimeCheck is DocumentValidationResult.Invalid) return mimeCheck

        return DocumentValidationResult.Valid
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        return if (bytes < 1024 * 1024) {
            String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        } else {
            String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
        }
    }
}
