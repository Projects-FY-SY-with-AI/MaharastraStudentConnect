package com.example.data.validator

import java.util.Locale

object AllowedDocumentTypes {
    const val PDF = "application/pdf"
    const val JPEG = "image/jpeg"
    const val JPG = "image/jpg"
    const val PNG = "image/png"
    const val WEBP = "image/webp"
    const val TXT = "text/plain"
    const val DOC = "application/msword"
    const val DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    const val XLS = "application/vnd.ms-excel"
    const val XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    const val PPT = "application/vnd.ms-powerpoint"
    const val PPTX = "application/vnd.openxmlformats-officedocument.presentationml.presentation"

    val ALL_MIMES = listOf(PDF, JPEG, JPG, PNG, WEBP, TXT, DOC, DOCX, XLS, XLSX, PPT, PPTX)

    val ALLOWED_EXTENSIONS = listOf("pdf", "jpg", "jpeg", "png", "webp", "txt", "doc", "docx", "xls", "xlsx", "ppt", "pptx")

    val DANGEROUS_EXTENSIONS = listOf(
        "exe", "apk", "bat", "cmd", "sh", "vbs", "js", "jar", "msi", "bin",
        "elf", "dmg", "scr", "pif", "com", "gadget", "wsf", "ps1"
    )

    fun isAllowedMime(mimeType: String?): Boolean {
        if (mimeType.isNullOrBlank()) return false
        val clean = mimeType.lowercase().trim()
        return ALL_MIMES.contains(clean) || clean.startsWith("image/") || clean.startsWith("application/pdf")
    }

    fun isAllowed(mimeType: String?): Boolean = isAllowedMime(mimeType)

    fun isAllowedExtension(fileName: String): Boolean {
        val ext = fileName.substringAfterLast('.', "").lowercase().trim()
        return ALLOWED_EXTENSIONS.contains(ext)
    }

    fun containsDangerousDoubleExtension(fileName: String): Boolean {
        val parts = fileName.lowercase().trim().split('.')
        if (parts.size > 2) {
            val lastExt = parts.last()
            if (DANGEROUS_EXTENSIONS.contains(lastExt)) return true
        }
        return false
    }

    fun isDangerousExtension(fileName: String): Boolean {
        val ext = fileName.substringAfterLast('.', "").lowercase().trim()
        return DANGEROUS_EXTENSIONS.contains(ext)
    }

    fun getHumanReadableFormat(mimeType: String?, fileName: String = ""): String {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        return when {
            mimeType?.contains("pdf") == true || ext == "pdf" -> "PDF Document"
            mimeType?.contains("jpeg") == true || mimeType?.contains("jpg") == true || ext in listOf("jpg", "jpeg") -> "JPEG Image"
            mimeType?.contains("png") == true || ext == "png" -> "PNG Image"
            mimeType?.contains("webp") == true || ext == "webp" -> "WebP Image"
            mimeType?.contains("word") == true || ext in listOf("doc", "docx") -> "Word Document"
            mimeType?.contains("excel") == true || mimeType?.contains("spreadsheet") == true || ext in listOf("xls", "xlsx") -> "Spreadsheet"
            mimeType?.contains("presentation") == true || mimeType?.contains("powerpoint") == true || ext in listOf("ppt", "pptx") -> "Presentation"
            mimeType?.contains("text") == true || ext == "txt" -> "Text File"
            else -> "Document"
        }
    }
}

sealed interface DocumentValidationResult {
    object Valid : DocumentValidationResult
    data class Invalid(val userMessage: String) : DocumentValidationResult
}

object DocumentValidator {
    // Configurable tiered limits
    const val MAX_IDENTITY_SIZE_BYTES: Long = 5 * 1024 * 1024L // 5 MB
    const val MAX_ACADEMIC_SIZE_BYTES: Long = 15 * 1024 * 1024L // 15 MB
    const val MAX_GENERAL_SIZE_BYTES: Long = 25 * 1024 * 1024L // 25 MB

    fun validateFileSize(sizeBytes: Long, maxAllowedBytes: Long = MAX_GENERAL_SIZE_BYTES): DocumentValidationResult {
        return if (sizeBytes > maxAllowedBytes) {
            val actualFormatted = formatFileSize(sizeBytes)
            val maxFormatted = formatFileSize(maxAllowedBytes)
            DocumentValidationResult.Invalid("File size ($actualFormatted) exceeds the maximum allowed limit of $maxFormatted.")
        } else if (sizeBytes <= 0) {
            DocumentValidationResult.Invalid("The selected file appears to be empty (0 bytes).")
        } else {
            DocumentValidationResult.Valid
        }
    }

    fun validateFileNameAndType(fileName: String, mimeType: String?): DocumentValidationResult {
        if (fileName.isBlank()) {
            return DocumentValidationResult.Invalid("File name cannot be empty.")
        }

        if (AllowedDocumentTypes.isDangerousExtension(fileName) || AllowedDocumentTypes.containsDangerousDoubleExtension(fileName)) {
            return DocumentValidationResult.Invalid("Security Warning: Executable and script files (.exe, .apk, .bat, .sh) are prohibited for safety.")
        }

        val hasValidExt = AllowedDocumentTypes.isAllowedExtension(fileName)
        val hasValidMime = AllowedDocumentTypes.isAllowedMime(mimeType)

        if (!hasValidExt && !hasValidMime) {
            return DocumentValidationResult.Invalid(
                "Unsupported file type. Allowed formats: PDF, JPG, PNG, WEBP, DOCX, XLSX, PPTX, TXT."
            )
        }

        return DocumentValidationResult.Valid
    }

    fun validateDocument(
        sizeBytes: Long,
        mimeType: String?,
        fileName: String,
        maxAllowedBytes: Long = MAX_GENERAL_SIZE_BYTES
    ): DocumentValidationResult {
        val fileCheck = validateFileNameAndType(fileName, mimeType)
        if (fileCheck is DocumentValidationResult.Invalid) return fileCheck

        val sizeCheck = validateFileSize(sizeBytes, maxAllowedBytes)
        if (sizeCheck is DocumentValidationResult.Invalid) return sizeCheck

        return DocumentValidationResult.Valid
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
            else -> String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
        }
    }
}
