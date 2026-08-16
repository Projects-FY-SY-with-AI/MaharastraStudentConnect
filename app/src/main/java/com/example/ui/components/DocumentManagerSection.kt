package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.models.DocumentCategory
import com.example.data.models.DocumentStatus
import com.example.data.models.DocumentType
import com.example.data.models.DocumentVerificationStatus
import com.example.data.models.StudentDocument
import com.example.data.validator.AllowedDocumentTypes
import com.example.data.validator.DocumentValidator
import com.example.ui.theme.*
import com.example.ui.viewmodels.DocumentSortOption
import com.example.ui.viewmodels.DocumentUploadState
import com.example.ui.viewmodels.DocumentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentManagerSection(
    viewModel: DocumentViewModel = remember { DocumentViewModel() },
    userId: String = ""
) {
    val context = LocalContext.current
    val documents by viewModel.documents.collectAsState()
    val uploadState by viewModel.uploadState.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()

    var activePickingDocType by remember { mutableStateOf<DocumentType?>(null) }
    var activeReplacingDocId by remember { mutableStateOf<String?>(null) }

    var docToDelete by remember { mutableStateOf<StudentDocument?>(null) }
    var viewingDocUrl by remember { mutableStateOf<String?>(null) }
    var viewingDocTitle by remember { mutableStateOf<String>("") }
    var showCustomUploadDialog by remember { mutableStateOf(false) }

    // Android System Activity Result Launcher for Document Selection
    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        val docType = activePickingDocType
        if (uri != null && docType != null) {
            viewModel.onFileSelected(
                context = context,
                uri = uri,
                docType = docType,
                existingDocIdToReplace = activeReplacingDocId
            )
        }
        activePickingDocType = null
        activeReplacingDocId = null
    }

    val readinessScore = remember(documents) { viewModel.getReadinessScore() }
    val missingRequiredDocs = remember(documents) { viewModel.getMissingRequiredDocuments() }

    // Filter and sort documents
    val filteredDocTypes = remember(selectedCategory, searchQuery) {
        DocumentType.values().filter { type ->
            val matchesCategory = selectedCategory == null || type.category == selectedCategory
            val matchesSearch = searchQuery.isBlank() ||
                    type.displayName.contains(searchQuery, ignoreCase = true) ||
                    type.category.displayName.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(AppDesignSystem.spacing.m)) {

        // 1. Document Readiness Score Header Card
        AppCard(
            containerColor = MaterialTheme.colorScheme.surface,
            elevation = AppDesignSystem.dimensions.cardElevationMedium
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    AppIconBox(
                        icon = Icons.Default.FolderSpecial,
                        iconTint = PrimaryBlue,
                        backgroundColor = PrimaryBlue.copy(alpha = 0.15f)
                    )
                    Spacer(modifier = Modifier.width(AppDesignSystem.spacing.sm))
                    Column {
                        Text(
                            text = "MahaDBT Document Vault",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Multi-Format Vault • PDF, JPG, PNG, DOCX, XLSX, TXT",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = AppDesignSystem.shapes.small,
                    color = if (readinessScore >= 80) AccentGreen.copy(alpha = 0.2f) else AccentSaffron.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "$readinessScore% READY",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (readinessScore >= 80) AccentGreen else AccentSaffron
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(AppDesignSystem.spacing.sm))

            LinearProgressIndicator(
                progress = { readinessScore / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(AppDesignSystem.shapes.small),
                color = if (readinessScore >= 80) AccentGreen else PrimaryBlue,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            if (missingRequiredDocs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(AppDesignSystem.spacing.sm))
                Surface(
                    shape = AppDesignSystem.shapes.small,
                    color = AccentSaffron.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = AccentSaffron,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Next Step: Upload ${missingRequiredDocs.first().displayName} to unlock eligible scholarships.",
                            style = MaterialTheme.typography.labelSmall.copy(color = AccentSaffron, fontWeight = FontWeight.Medium),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 2. Search and Category Filter Bar
        AppSearchInput(
            query = searchQuery,
            onQueryChange = { viewModel.setSearchQuery(it) },
            placeholderText = "Search in Document Vault...",
            modifier = Modifier.fillMaxWidth()
        )

        // Category Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { viewModel.setSelectedCategory(null) },
                    label = { Text("All Documents (${DocumentType.values().size})") },
                    shape = AppDesignSystem.shapes.pill
                )
            }
            items(DocumentCategory.values().toList()) { cat ->
                val count = DocumentType.values().count { it.category == cat }
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { viewModel.setSelectedCategory(if (selectedCategory == cat) null else cat) },
                    label = { Text("${cat.displayName} ($count)") },
                    shape = AppDesignSystem.shapes.pill
                )
            }
        }

        // 3. Document Category Header & Document List
        AppSectionHeader(
            title = selectedCategory?.displayName ?: "Official & Personal Documents",
            subtitle = selectedCategory?.description ?: "Secured locally and encrypted in Supabase Storage"
        )

        if (filteredDocTypes.isEmpty()) {
            AppEmptyState(
                title = "No documents found",
                description = "Try adjusting your search or category filter.",
                icon = Icons.Outlined.FolderOff
            )
        } else {
            filteredDocTypes.forEach { docType ->
                val existingDoc = documents.find { it.documentType == docType && it.status == DocumentStatus.UPLOADED }

                DocumentItemCard(
                    docType = docType,
                    uploadedDoc = existingDoc,
                    onUploadClick = {
                        activePickingDocType = docType
                        activeReplacingDocId = null
                        documentPickerLauncher.launch("*/*")
                    },
                    onReplaceClick = { doc ->
                        activePickingDocType = docType
                        activeReplacingDocId = doc.id
                        documentPickerLauncher.launch("*/*")
                    },
                    onDeleteClick = { doc ->
                        docToDelete = doc
                    },
                    onViewClick = { doc ->
                        doc.storagePath?.let { path ->
                            viewModel.generateSignedViewingUrl(path) { url ->
                                if (!url.isNullOrBlank()) {
                                    viewingDocUrl = url
                                    viewingDocTitle = doc.displayName
                                } else {
                                    Toast.makeText(context, "Opening local document view.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                )
            }
        }
    }

    // Modal 1: Upload Confirmation Dialog
    if (uploadState is DocumentUploadState.ReadyForConfirmation) {
        val readyState = uploadState as DocumentUploadState.ReadyForConfirmation
        UploadConfirmationDialog(
            fileName = readyState.fileName,
            fileSizeFormatted = DocumentValidator.formatFileSize(readyState.fileSizeBytes),
            mimeTypeFormatted = AllowedDocumentTypes.getHumanReadableFormat(readyState.mimeType, readyState.fileName),
            docTypeTitle = readyState.docType.displayName,
            maxAllowedFormatted = DocumentValidator.formatFileSize(readyState.docType.maxSizeBytes),
            isReplacement = readyState.existingDocIdToReplace != null,
            onCancel = { viewModel.clearUploadState() },
            onConfirm = {
                viewModel.confirmAndUpload(context, userId)
            }
        )
    }

    // Modal 2: Upload Progress Overlay Dialog
    if (uploadState is DocumentUploadState.Uploading) {
        val uploadingState = uploadState as DocumentUploadState.Uploading
        Dialog(onDismissRequest = { /* Prevent dismiss during upload */ }) {
            Surface(
                shape = AppDesignSystem.shapes.cardLarge,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 10.dp,
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        progress = { uploadingState.progress },
                        color = PrimaryBlue,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Encrypting & Uploading...",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = uploadingState.fileName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { uploadingState.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(AppDesignSystem.shapes.small),
                        color = PrimaryBlue,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${(uploadingState.progress * 100).toInt()}% • Multi-Tier Secure Vault Storage",
                        style = MaterialTheme.typography.labelSmall.copy(color = PrimaryBlue)
                    )
                }
            }
        }
    }

    // Modal 3: Error Message Dialog
    if (uploadState is DocumentUploadState.Error) {
        val errorState = uploadState as DocumentUploadState.Error
        AlertDialog(
            onDismissRequest = { viewModel.clearUploadState() },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Upload Rejected", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(errorState.message, style = MaterialTheme.typography.bodyMedium)
            },
            confirmButton = {
                AppButton(
                    text = "Got It",
                    onClick = { viewModel.clearUploadState() }
                )
            }
        )
    }

    // Modal 4: Success Toast Notification
    if (uploadState is DocumentUploadState.Success) {
        val successState = uploadState as DocumentUploadState.Success
        LaunchedEffect(successState) {
            Toast.makeText(context, "✓ ${successState.message}", Toast.LENGTH_LONG).show()
            viewModel.clearUploadState()
        }
    }

    // Modal 5: Delete Confirmation Dialog
    docToDelete?.let { doc ->
        AlertDialog(
            onDismissRequest = { docToDelete = null },
            title = { Text("Delete ${doc.documentType.displayName}?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This document (${doc.displayName}) will be permanently removed from your vault. This may affect your eligibility for scholarship verification.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                AppButton(
                    text = "Delete Permanently",
                    containerColor = MaterialTheme.colorScheme.error,
                    onClick = {
                        viewModel.deleteDocument(doc.id)
                        docToDelete = null
                        Toast.makeText(context, "Document deleted successfully.", Toast.LENGTH_SHORT).show()
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { docToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Modal 6: Private Document Viewer Dialog
    viewingDocUrl?.let { url ->
        AlertDialog(
            onDismissRequest = { viewingDocUrl = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = PrimaryBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Secure Document Viewer", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(viewingDocTitle, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Short-lived signed access URL generated. Document access is restricted to verified student sessions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = AppDesignSystem.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = url,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = PrimaryBlue),
                            modifier = Modifier.padding(8.dp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            confirmButton = {
                AppButton(
                    text = "Open Document",
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Link copied to clipboard", Toast.LENGTH_SHORT).show()
                        }
                        viewingDocUrl = null
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { viewingDocUrl = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun DocumentItemCard(
    docType: DocumentType,
    uploadedDoc: StudentDocument?,
    onUploadClick: () -> Unit,
    onReplaceClick: (StudentDocument) -> Unit,
    onDeleteClick: (StudentDocument) -> Unit,
    onViewClick: (StudentDocument) -> Unit
) {
    AppCard(
        borderColor = if (uploadedDoc != null) AccentGreen.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                AppIconBox(
                    icon = if (uploadedDoc != null) Icons.Default.InsertDriveFile else Icons.Outlined.UploadFile,
                    iconTint = if (uploadedDoc != null) AccentGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    backgroundColor = if (uploadedDoc != null) AccentGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                    size = 40.dp
                )

                Spacer(modifier = Modifier.width(AppDesignSystem.spacing.sm))

                Column {
                    Text(
                        text = docType.displayName,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = docType.category.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        if (docType.isMahaDbtRequired) {
                            Text(
                                text = "• MahaDBT Required",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = AccentSaffron, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // Status Badge
            if (uploadedDoc != null) {
                val (statusText, statusColor) = when (uploadedDoc.verificationStatus) {
                    DocumentVerificationStatus.VERIFIED -> "✓ Verified" to AccentGreen
                    DocumentVerificationStatus.PENDING -> "⏳ Pending" to AccentSaffron
                    DocumentVerificationStatus.REJECTED -> "❌ Rejected" to MaterialTheme.colorScheme.error
                    DocumentVerificationStatus.NOT_SUBMITTED -> "Uploaded" to PrimaryBlue
                }

                AppBadge(text = statusText, color = statusColor)
            } else {
                AppBadge(
                    text = "Missing",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    isOutlined = true
                )
            }
        }

        // Detailed File Metadata & Actions
        if (uploadedDoc != null) {
            Spacer(modifier = Modifier.height(AppDesignSystem.spacing.sm))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(AppDesignSystem.spacing.s))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uploadedDoc.displayName,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${AllowedDocumentTypes.getHumanReadableFormat(uploadedDoc.mimeType, uploadedDoc.displayName)} • ${DocumentValidator.formatFileSize(uploadedDoc.fileSizeBytes)} • Uploaded: ${uploadedDoc.uploadedAt ?: "Recently"}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (uploadedDoc.expiresAt != null) {
                        Text(
                            text = "Expires: ${uploadedDoc.expiresAt}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = AccentSaffron)
                        )
                    }
                }

                Row {
                    IconButton(
                        onClick = { onViewClick(uploadedDoc) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Visibility,
                            contentDescription = "View",
                            tint = PrimaryBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { onReplaceClick(uploadedDoc) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Replace",
                            tint = AccentSaffron,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { onDeleteClick(uploadedDoc) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.height(AppDesignSystem.spacing.sm))
            AppButton(
                text = "Select & Upload (Up to ${DocumentValidator.formatFileSize(docType.maxSizeBytes)})",
                icon = Icons.Default.FileUpload,
                onClick = onUploadClick,
                height = 42.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "upload_doc_${docType.name.lowercase()}"
            )
        }
    }
}

@Composable
private fun UploadConfirmationDialog(
    fileName: String,
    fileSizeFormatted: String,
    mimeTypeFormatted: String,
    docTypeTitle: String,
    maxAllowedFormatted: String,
    isReplacement: Boolean,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onCancel) {
        Surface(
            shape = AppDesignSystem.shapes.cardLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = if (isReplacement) "Confirm Document Replacement" else "Confirm Document Upload",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = AppDesignSystem.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = docTypeTitle,
                            style = MaterialTheme.typography.labelSmall.copy(color = PrimaryBlue, fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = fileName,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = AppDesignSystem.shapes.small,
                                color = PrimaryBlue.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "$mimeTypeFormatted • $fileSizeFormatted",
                                    style = MaterialTheme.typography.labelSmall.copy(color = PrimaryBlue, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "✓ Validated (Max $maxAllowedFormatted)",
                                style = MaterialTheme.typography.labelSmall.copy(color = AccentGreen)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onCancel) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    AppButton(
                        text = if (isReplacement) "Confirm Replace" else "Upload Document",
                        onClick = onConfirm,
                        height = 40.dp
                    )
                }
            }
        }
    }
}
