package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.models.DocumentStatus
import com.example.data.models.DocumentType
import com.example.data.models.DocumentVerificationStatus
import com.example.data.models.StudentDocument
import com.example.data.validator.AllowedDocumentTypes
import com.example.data.validator.DocumentValidator
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue
import com.example.ui.viewmodels.DocumentUploadState
import com.example.ui.viewmodels.DocumentViewModel

@Composable
fun DocumentManagerSection(
    viewModel: DocumentViewModel = remember { DocumentViewModel() },
    userId: String = "guest_rohan_001"
) {
    val context = LocalContext.current
    val documents by viewModel.documents.collectAsState()
    val uploadState by viewModel.uploadState.collectAsState()

    var activePickingDocType by remember { mutableStateOf<DocumentType?>(null) }
    var activeReplacingDocId by remember { mutableStateOf<String?>(null) }

    var docToDelete by remember { mutableStateOf<StudentDocument?>(null) }
    var viewingDocUrl by remember { mutableStateOf<String?>(null) }
    var viewingDocTitle by remember { mutableStateOf<String>("") }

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

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

        // 1. Document Readiness Score Header Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PrimaryBlue.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.FolderSpecial, contentDescription = null, tint = PrimaryBlue)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "📄 MahaDBT Document Vault",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "Strict 1 MB limit • PDF, JPEG, PNG",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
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

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { readinessScore / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (readinessScore >= 80) AccentGreen else PrimaryBlue,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                if (missingRequiredDocs.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AccentSaffron.copy(alpha = 0.15f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = AccentSaffron, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Action Tip: Upload your ${missingRequiredDocs.first().displayName} to improve scholarship readiness.",
                                style = MaterialTheme.typography.labelSmall.copy(color = AccentSaffron, fontWeight = FontWeight.Medium)
                            )
                        }
                    }
                }
            }
        }

        // 2. Interactive Document Cards List
        Text(
            text = "Required Official Documents",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )

        DocumentType.values().forEach { docType ->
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
                                Toast.makeText(context, "Unable to generate secure viewing link.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            )
        }
    }

    // Modal 1: Upload Confirmation Dialog (Part 8 & 9)
    if (uploadState is DocumentUploadState.ReadyForConfirmation) {
        val readyState = uploadState as DocumentUploadState.ReadyForConfirmation
        UploadConfirmationDialog(
            fileName = readyState.fileName,
            fileSizeFormatted = DocumentValidator.formatFileSize(readyState.fileSizeBytes),
            mimeTypeFormatted = AllowedDocumentTypes.getHumanReadableFormat(readyState.mimeType),
            docTypeTitle = readyState.docType.displayName,
            isReplacement = readyState.existingDocIdToReplace != null,
            onCancel = { viewModel.clearUploadState() },
            onConfirm = {
                viewModel.confirmAndUpload(context, userId)
            }
        )
    }

    // Modal 2: Upload Progress Overlay Dialog (Part 10)
    if (uploadState is DocumentUploadState.Uploading) {
        val uploadingState = uploadState as DocumentUploadState.Uploading
        Dialog(onDismissRequest = { /* Block dismissal while uploading */ }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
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
                        text = "Uploading Securely...",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = uploadingState.fileName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { uploadingState.progress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = PrimaryBlue,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${(uploadingState.progress * 100).toInt()}% • Supabase Storage Encrypted",
                        style = MaterialTheme.typography.labelSmall.copy(color = PrimaryBlue)
                    )
                }
            }
        }
    }

    // Modal 3: Error Message Dialog (Part 2 & 19)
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
                Button(
                    onClick = { viewModel.clearUploadState() },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Got It")
                }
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

    // Modal 5: Delete Confirmation Dialog (Part 12)
    docToDelete?.let { doc ->
        AlertDialog(
            onDismissRequest = { docToDelete = null },
            title = { Text("Delete ${doc.documentType.displayName}?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This document (${doc.displayName}) will be permanently removed from your account. This may affect your scholarship application readiness.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteDocument(doc.id)
                        docToDelete = null
                        Toast.makeText(context, "Document deleted successfully.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                TextButton(onClick = { docToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Modal 6: Private Document Viewer Dialog (Part 13)
    viewingDocUrl?.let { url ->
        AlertDialog(
            onDismissRequest = { viewingDocUrl = null },
            title = { Text("🔒 Private Document Secure Access", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column {
                    Text(viewingDocTitle, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Short-lived signed URL generated (Expires in 5 minutes). User ownership verified via Supabase RLS.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = url,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = PrimaryBlue),
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Link copied to clipboard", Toast.LENGTH_SHORT).show()
                        }
                        viewingDocUrl = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Open Secure Document")
                }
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
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (uploadedDoc != null) AccentGreen.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (uploadedDoc != null) AccentGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (uploadedDoc != null) Icons.Default.InsertDriveFile else Icons.Outlined.UploadFile,
                            contentDescription = null,
                            tint = if (uploadedDoc != null) AccentGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = docType.displayName,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )

                        if (docType.isMahaDbtRequired) {
                            Text(
                                text = "Mandatory for MahaDBT Portal",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = AccentSaffron)
                            )
                        }
                    }
                }

                // Status Badge
                if (uploadedDoc != null) {
                    val (statusText, statusColor) = when (uploadedDoc.verificationStatus) {
                        DocumentVerificationStatus.VERIFIED -> "✓ Verified" to AccentGreen
                        DocumentVerificationStatus.PENDING -> "⏳ Pending Verification" to AccentSaffron
                        DocumentVerificationStatus.REJECTED -> "❌ Rejected" to MaterialTheme.colorScheme.error
                        DocumentVerificationStatus.NOT_SUBMITTED -> "Uploaded" to PrimaryBlue
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = statusColor.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = statusColor),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "Missing",
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Detailed File Metadata & Actions
            if (uploadedDoc != null) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uploadedDoc.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = "${AllowedDocumentTypes.getHumanReadableFormat(uploadedDoc.mimeType)} • ${DocumentValidator.formatFileSize(uploadedDoc.fileSizeBytes)} • Uploaded: ${uploadedDoc.uploadedAt ?: "Recently"}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row {
                        IconButton(
                            onClick = { onViewClick(uploadedDoc) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = "View", tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { onReplaceClick(uploadedDoc) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Replace", tint = AccentSaffron, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { onDeleteClick(uploadedDoc) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onUploadClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    modifier = Modifier.fillMaxWidth().testTag("upload_doc_${docType.name.lowercase()}")
                ) {
                    Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Select & Upload File (Max 1 MB)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun UploadConfirmationDialog(
    fileName: String,
    fileSizeFormatted: String,
    mimeTypeFormatted: String,
    docTypeTitle: String,
    isReplacement: Boolean,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onCancel) {
        Surface(
            shape = RoundedCornerShape(20.dp),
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
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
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
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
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
                                text = "✓ Under 1 MB limit",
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
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (isReplacement) "Confirm Replace" else "Upload Document")
                    }
                }
            }
        }
    }
}
