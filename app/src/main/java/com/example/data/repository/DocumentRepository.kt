package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.models.DocumentStatus
import com.example.data.models.DocumentType
import com.example.data.models.StudentDocument
import com.example.data.models.DocumentVerificationStatus
import com.example.services.storage.DocumentStorageService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DocumentRepository(
    private val storageService: DocumentStorageService = DocumentStorageService()
) {
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.US)

    private val _documents = MutableStateFlow<List<StudentDocument>>(emptyList())
    val documents: StateFlow<List<StudentDocument>> = _documents.asStateFlow()

    fun getDocuments(): List<StudentDocument> = _documents.value

    fun clearUserData() {
        _documents.value = emptyList()
    }

    fun loadUserDocuments(docs: List<StudentDocument>) {
        _documents.value = docs
    }

    suspend fun uploadDocument(
        context: Context,
        userId: String,
        documentType: DocumentType,
        uri: Uri,
        onProgress: (Float) -> Unit
    ): Result<StudentDocument> {
        val meta = storageService.extractUriMetadata(context, uri)
        val docId = "doc_${documentType.name.lowercase()}_${System.currentTimeMillis()}"

        val storageResult = storageService.uploadDocument(
            context = context,
            userId = userId,
            documentType = documentType,
            documentId = docId,
            uri = uri,
            onProgress = onProgress
        )

        return storageResult.map { storagePath ->
            val todayStr = dateFormat.format(Date())
            val newDoc = StudentDocument(
                id = docId,
                userId = userId,
                documentType = documentType,
                displayName = meta.fileName,
                storagePath = storagePath,
                mimeType = meta.mimeType,
                fileSizeBytes = meta.fileSizeBytes,
                status = DocumentStatus.UPLOADED,
                verificationStatus = DocumentVerificationStatus.PENDING,
                uploadedAt = todayStr,
                createdAt = todayStr,
                updatedAt = todayStr
            )

            _documents.update { currentList ->
                // Replace if existing document of same type exists, else append
                val filtered = currentList.filterNot { it.documentType == documentType }
                filtered + newDoc
            }

            newDoc
        }
    }

    suspend fun replaceDocument(
        context: Context,
        userId: String,
        existingDocumentId: String,
        newUri: Uri,
        onProgress: (Float) -> Unit
    ): Result<StudentDocument> {
        val existingDoc = _documents.value.find { it.id == existingDocumentId }
            ?: return Result.failure(IllegalArgumentException("Existing document not found."))

        // 1. Upload new document first
        val uploadResult = uploadDocument(
            context = context,
            userId = userId,
            documentType = existingDoc.documentType,
            uri = newUri,
            onProgress = onProgress
        )

        // 2. Only delete old storage file AFTER successful replacement upload
        uploadResult.onSuccess { newDoc ->
            existingDoc.storagePath?.let { oldPath ->
                if (oldPath != newDoc.storagePath) {
                    storageService.deleteDocumentFromStorage(oldPath)
                }
            }
        }

        return uploadResult
    }

    suspend fun deleteDocument(documentId: String): Result<Boolean> {
        val targetDoc = _documents.value.find { it.id == documentId }
            ?: return Result.failure(IllegalArgumentException("Document not found"))

        targetDoc.storagePath?.let { path ->
            storageService.deleteDocumentFromStorage(path)
        }

        _documents.update { current ->
            current.filterNot { it.id == documentId }
        }

        return Result.success(true)
    }

    suspend fun getSignedViewingUrl(storagePath: String): Result<String> {
        return storageService.generateShortLivedSignedUrl(storagePath)
    }

    fun calculateDocumentReadinessScore(): Int {
        val requiredTypes = DocumentType.values().filter { it.isMahaDbtRequired }
        val uploadedRequired = _documents.value.filter { doc ->
            doc.status == DocumentStatus.UPLOADED && doc.documentType.isMahaDbtRequired
        }.map { it.documentType }.toSet()

        if (requiredTypes.isEmpty()) return 100
        val percentage = (uploadedRequired.size.toDouble() / requiredTypes.size.toDouble()) * 100
        return percentage.toInt().coerceIn(0, 100)
    }

    fun getMissingRequiredDocuments(): List<DocumentType> {
        val uploadedTypes = _documents.value.filter { it.status == DocumentStatus.UPLOADED }.map { it.documentType }.toSet()
        return DocumentType.values().filter { it.isMahaDbtRequired && !uploadedTypes.contains(it) }
    }

    companion object {
        val instance by lazy { DocumentRepository() }
    }
}
