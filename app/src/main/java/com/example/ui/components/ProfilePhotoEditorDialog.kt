package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.models.StudentProfile
import com.example.services.storage.ProfilePhotoOptimizer
import com.example.services.storage.ProfilePhotoState
import com.example.services.storage.ProfilePhotoStorageService
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.VerifiedGreen
import kotlinx.coroutines.launch

@Composable
fun ProfilePhotoEditorDialog(
    profile: StudentProfile,
    userId: String,
    onDismiss: () -> Unit,
    onPhotoUpdated: (StudentProfile) -> Unit,
    onPhotoRemoved: (StudentProfile) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val storageService = remember { ProfilePhotoStorageService.instance }

    var photoState by remember { mutableStateOf<ProfilePhotoState>(ProfilePhotoState.Idle) }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var uploadProgress by remember { mutableFloatStateOf(0f) }
    var statusMessage by remember { mutableStateOf("") }
    var showRemoveConfirmDialog by remember { mutableStateOf(false) }

    val hasExistingPhoto = remember(profile.photoUrl, profile.avatarLocalCacheUri, profile.avatarPath) {
        profile.photoUrl.isNotBlank() || profile.avatarLocalCacheUri.isNotBlank() || profile.avatarPath.isNotBlank()
    }

    // Photo picker launcher supporting standard images (JPEG, PNG, WEBP)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedUri = uri
            // Immediately validate and start upload flow
            val validation = ProfilePhotoOptimizer.validateImage(context, uri)
            if (!validation.isValid) {
                photoState = ProfilePhotoState.Error(
                    errorMessage = validation.errorMessage ?: "Invalid photo selected. Max size is 5MB.",
                    canRetry = false,
                    failedUri = uri
                )
            } else {
                // Trigger upload
                uploadProgress = 0.1f
                statusMessage = "Preparing image..."
                photoState = ProfilePhotoState.Uploading(0.1f, "Optimizing photo...")

                scope.launch {
                    val resolvedUserId = if (userId.isNotBlank()) userId else profile.studentId.ifBlank { "usr_${System.currentTimeMillis()}" }
                    val result = storageService.uploadProfilePhoto(
                        context = context,
                        authenticatedUserId = resolvedUserId,
                        imageUri = uri,
                        onProgress = { p, msg ->
                            uploadProgress = p
                            statusMessage = msg
                            photoState = ProfilePhotoState.Uploading(p, msg)
                        }
                    )

                    result.onSuccess { uploadResult ->
                        photoState = ProfilePhotoState.Success(uploadResult)
                        val updatedProfile = profile.copy(
                            photoUrl = uploadResult.avatarUrl,
                            avatarPath = uploadResult.avatarPath,
                            avatarLocalCacheUri = uploadResult.localCacheUri,
                            avatarUpdatedAt = uploadResult.updatedAt,
                            avatarSizeBytes = uploadResult.sizeBytes,
                            avatarMimeType = uploadResult.mimeType
                        )
                        onPhotoUpdated(updatedProfile)
                    }.onFailure { error ->
                        photoState = ProfilePhotoState.Error(
                            errorMessage = error.localizedMessage ?: "Upload failed. Please check network and try again.",
                            canRetry = true,
                            failedUri = uri
                        )
                    }
                }
            }
        }
    }

    Dialog(
        onDismissRequest = {
            if (photoState !is ProfilePhotoState.Uploading) onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .clip(RoundedCornerShape(24.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Student Profile Photo",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = onDismiss,
                        enabled = photoState !is ProfilePhotoState.Uploading,
                        modifier = Modifier.testTag("btn_close_photo_dialog")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Avatar Live Preview
                Box(
                    modifier = Modifier.size(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    StudentAvatar(
                        name = profile.name,
                        photoUrl = if (selectedUri != null && photoState is ProfilePhotoState.Success) (photoState as ProfilePhotoState.Success).result.avatarUrl else profile.photoUrl,
                        localCacheUri = if (selectedUri != null) selectedUri.toString() else profile.avatarLocalCacheUri,
                        size = 120.dp,
                        elevation = 6.dp,
                        borderWidth = 3.dp,
                        borderColor = PrimaryBlue.copy(alpha = 0.4f),
                        testTag = "dialog_preview_avatar"
                    )

                    // Upload overlay spinner
                    if (photoState is ProfilePhotoState.Uploading) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(
                                    progress = { uploadProgress.coerceIn(0.1f, 1.0f) },
                                    color = AccentSaffron,
                                    modifier = Modifier.size(48.dp),
                                    strokeWidth = 3.dp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${(uploadProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Name and Status
                Text(
                    text = profile.name.ifBlank { "Maharashtra Student" },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = if (hasExistingPhoto || selectedUri != null) "Custom Profile Photo Active" else "Dynamic Initials Avatar Active",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (hasExistingPhoto || selectedUri != null) VerifiedGreen else PrimaryBlue
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Status message & progress bar during upload
                if (photoState is ProfilePhotoState.Uploading) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        LinearProgressIndicator(
                            progress = { uploadProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = PrimaryBlue,
                            trackColor = PrimaryBlue.copy(alpha = 0.2f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Success Message Banner
                if (photoState is ProfilePhotoState.Success) {
                    val res = (photoState as ProfilePhotoState.Success).result
                    Card(
                        colors = CardDefaults.cardColors(containerColor = VerifiedGreen.copy(alpha = 0.15f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = VerifiedGreen)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (res.isOfflineQueued) "Saved to Local Cache (Offline Ready)" else "Uploaded & Encrypted in Supabase",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = VerifiedGreen
                                )
                                Text(
                                    text = "512×512 WEBP • ${(res.sizeBytes / 1024).coerceAtLeast(1)} KB",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Error Message Banner with Retry
                if (photoState is ProfilePhotoState.Error) {
                    val err = photoState as ProfilePhotoState.Error
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Upload Failed",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = err.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            if (err.canRetry && err.failedUri != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(
                                    onClick = {
                                        photoState = ProfilePhotoState.Uploading(0.2f, "Retrying upload...")
                                        scope.launch {
                                            val resolvedUserId = if (userId.isNotBlank()) userId else profile.studentId.ifBlank { "usr_${System.currentTimeMillis()}" }
                                            val result = storageService.uploadProfilePhoto(
                                                context = context,
                                                authenticatedUserId = resolvedUserId,
                                                imageUri = err.failedUri,
                                                onProgress = { p, msg ->
                                                    uploadProgress = p
                                                    statusMessage = msg
                                                    photoState = ProfilePhotoState.Uploading(p, msg)
                                                }
                                            )
                                            result.onSuccess { uploadResult ->
                                                photoState = ProfilePhotoState.Success(uploadResult)
                                                val updatedProfile = profile.copy(
                                                    photoUrl = uploadResult.avatarUrl,
                                                    avatarPath = uploadResult.avatarPath,
                                                    avatarLocalCacheUri = uploadResult.localCacheUri,
                                                    avatarUpdatedAt = uploadResult.updatedAt,
                                                    avatarSizeBytes = uploadResult.sizeBytes,
                                                    avatarMimeType = uploadResult.mimeType
                                                )
                                                onPhotoUpdated(updatedProfile)
                                            }.onFailure { error ->
                                                photoState = ProfilePhotoState.Error(
                                                    errorMessage = error.localizedMessage ?: "Retry failed.",
                                                    canRetry = true,
                                                    failedUri = err.failedUri
                                                )
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Retry Upload")
                                }
                            }
                        }
                    }
                }

                // Storage and Optimization Specs Card
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Shield, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Security & Storage Specs",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryBlue
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "• Max original file: 5 MB\n• Optimized to: ~512 × 512 WEBP\n• Formats: JPG, JPEG, PNG, WEBP\n• Path: profile-photos/{user_id}/avatar\n• Row Level Security: Private user-scoped write isolation",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 16.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Button(
                    onClick = {
                        photoPickerLauncher.launch("image/*")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(12.dp),
                    enabled = photoState !is ProfilePhotoState.Uploading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_select_gallery_photo")
                ) {
                    Icon(
                        imageVector = if (hasExistingPhoto) Icons.Default.SwapHoriz else Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (hasExistingPhoto) "Replace Photo from Gallery" else "Upload Photo from Gallery",
                        fontWeight = FontWeight.Bold
                    )
                }

                if (hasExistingPhoto) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showRemoveConfirmDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        enabled = photoState !is ProfilePhotoState.Uploading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_remove_photo")
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Remove Photo & Use Initials Avatar")
                    }
                }
            }
        }
    }

    // Confirm Removal Dialog
    if (showRemoveConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showRemoveConfirmDialog = false },
            title = { Text("Remove Profile Photo?") },
            text = {
                Text("Your profile will switch back to the professional dynamic initials avatar generated from your name.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRemoveConfirmDialog = false
                        scope.launch {
                            val resolvedUserId = if (userId.isNotBlank()) userId else profile.studentId.ifBlank { "usr_temp" }
                            storageService.removeProfilePhoto(context, resolvedUserId)
                            val clearedProfile = profile.copy(
                                photoUrl = "",
                                avatarPath = "",
                                avatarLocalCacheUri = "",
                                avatarUpdatedAt = 0L,
                                avatarSizeBytes = 0L
                            )
                            onPhotoRemoved(clearedProfile)
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
