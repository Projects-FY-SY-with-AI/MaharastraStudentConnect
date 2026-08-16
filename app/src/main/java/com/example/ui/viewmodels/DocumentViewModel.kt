package com.example.ui.viewmodels

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.models.DocumentCategory
import com.example.data.models.DocumentType
import com.example.data.models.StudentDocument
import com.example.data.repository.DocumentRepository
import com.example.data.validator.DocumentValidationResult
import com.example.data.validator.DocumentValidator
import com.example.services.storage.DocumentStorageService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface DocumentUploadState {
    data object Idle : DocumentUploadState
    data object Validating : DocumentUploadState
    data class ReadyForConfirmation(
        val uri: Uri,
        val fileName: String,
        val fileSizeBytes: Long,
        val mimeType: String,
        val docType: DocumentType,
        val existingDocIdToReplace: String? = null
    ) : DocumentUploadState

    data class Uploading(
        val progress: Float,
        val fileName: String
    ) : DocumentUploadState

    data class Success(
        val document: StudentDocument,
        val message: String
    ) : DocumentUploadState

    data class Error(
        val message: String
    ) : DocumentUploadState
}

enum class DocumentSortOption(val title: String) {
    NAME_ASC("Name (A-Z)"),
    DATE_DESC("Newest First"),
    SIZE_DESC("Largest First")
}

class DocumentViewModel(
    private val repository: DocumentRepository = DocumentRepository.instance,
    private val storageService: DocumentStorageService = DocumentStorageService()
) : ViewModel() {

    val documents: StateFlow<List<StudentDocument>> = repository.documents

    private val _uploadState = MutableStateFlow<DocumentUploadState>(DocumentUploadState.Idle)
    val uploadState: StateFlow<DocumentUploadState> = _uploadState.asStateFlow()

    private val _viewingUrl = MutableStateFlow<String?>(null)
    val viewingUrl: StateFlow<String?> = _viewingUrl.asStateFlow()

    private val _selectedCategory = MutableStateFlow<DocumentCategory?>(null)
    val selectedCategory: StateFlow<DocumentCategory?> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOption = MutableStateFlow(DocumentSortOption.DATE_DESC)
    val sortOption: StateFlow<DocumentSortOption> = _sortOption.asStateFlow()

    fun setSelectedCategory(category: DocumentCategory?) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortOption(sort: DocumentSortOption) {
        _sortOption.value = sort
    }

    fun onFileSelected(
        context: Context,
        uri: Uri,
        docType: DocumentType,
        existingDocIdToReplace: String? = null
    ) {
        _uploadState.value = DocumentUploadState.Validating

        val metadata = storageService.extractUriMetadata(context, uri)
        val validation = DocumentValidator.validateDocument(
            sizeBytes = metadata.fileSizeBytes,
            mimeType = metadata.mimeType,
            fileName = metadata.fileName,
            maxAllowedBytes = docType.maxSizeBytes
        )

        if (validation is DocumentValidationResult.Invalid) {
            _uploadState.value = DocumentUploadState.Error(validation.userMessage)
        } else {
            _uploadState.value = DocumentUploadState.ReadyForConfirmation(
                uri = uri,
                fileName = metadata.fileName,
                fileSizeBytes = metadata.fileSizeBytes,
                mimeType = metadata.mimeType,
                docType = docType,
                existingDocIdToReplace = existingDocIdToReplace
            )
        }
    }

    fun confirmAndUpload(context: Context, userId: String) {
        val currentState = _uploadState.value
        if (currentState !is DocumentUploadState.ReadyForConfirmation) return

        viewModelScope.launch {
            _uploadState.value = DocumentUploadState.Uploading(0.1f, currentState.fileName)

            val result = if (currentState.existingDocIdToReplace != null) {
                repository.replaceDocument(
                    context = context,
                    userId = userId,
                    existingDocumentId = currentState.existingDocIdToReplace,
                    newUri = currentState.uri,
                    onProgress = { progress ->
                        _uploadState.value = DocumentUploadState.Uploading(progress, currentState.fileName)
                    }
                )
            } else {
                repository.uploadDocument(
                    context = context,
                    userId = userId,
                    documentType = currentState.docType,
                    uri = currentState.uri,
                    onProgress = { progress ->
                        _uploadState.value = DocumentUploadState.Uploading(progress, currentState.fileName)
                    }
                )
            }

            result.fold(
                onSuccess = { doc ->
                    val actionText = if (currentState.existingDocIdToReplace != null) "replaced" else "uploaded"
                    _uploadState.value = DocumentUploadState.Success(
                        document = doc,
                        message = "${doc.displayName} successfully $actionText!"
                    )
                },
                onFailure = { err ->
                    _uploadState.value = DocumentUploadState.Error(
                        message = err.message ?: "Document upload failed. Please verify network connection and try again."
                    )
                }
            )
        }
    }

    fun deleteDocument(docId: String) {
        viewModelScope.launch {
            repository.deleteDocument(docId)
        }
    }

    fun generateSignedViewingUrl(storagePath: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val res = repository.getSignedViewingUrl(storagePath)
            res.fold(
                onSuccess = { url ->
                    _viewingUrl.value = url
                    onResult(url)
                },
                onFailure = {
                    onResult(null)
                }
            )
        }
    }

    fun clearUploadState() {
        _uploadState.value = DocumentUploadState.Idle
    }

    fun clearViewingUrl() {
        _viewingUrl.value = null
    }

    fun getReadinessScore(): Int {
        return repository.calculateDocumentReadinessScore()
    }

    fun getMissingRequiredDocuments(): List<DocumentType> {
        return repository.getMissingRequiredDocuments()
    }
}
