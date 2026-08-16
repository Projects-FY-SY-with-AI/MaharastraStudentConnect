package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.StudentProfile
import com.example.ui.components.DocumentManagerSection
import com.example.ui.components.EditableStudentAvatar
import com.example.ui.components.ProfilePhotoEditorDialog
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.VerifiedGreen

@Composable
fun ProfileJourneyScreen(
    profile: StudentProfile,
    onOpenOnboarding: () -> Unit,
    onUpdateProfile: (StudentProfile) -> Unit,
    onSignOut: () -> Unit = {},
    onDeleteAccount: () -> Unit = {}
) {
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showPhotoEditorDialog by remember { mutableStateOf(false) }

    val hasCustomPhoto = remember(profile.photoUrl, profile.avatarLocalCacheUri, profile.avatarPath) {
        profile.photoUrl.isNotBlank() || profile.avatarLocalCacheUri.isNotBlank() || profile.avatarPath.isNotBlank()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    EditableStudentAvatar(
                        name = profile.name,
                        photoUrl = profile.photoUrl,
                        localCacheUri = profile.avatarLocalCacheUri,
                        size = 92.dp,
                        onClickChangePhoto = { showPhotoEditorDialog = true }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = profile.name.ifBlank { "Maharashtra Student" },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "${profile.currentCourse} @ ${profile.currentCollege}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "📍 ${profile.district} District (${profile.taluka} Taluka), MH",
                        style = MaterialTheme.typography.bodySmall,
                        color = PrimaryBlue
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Photo Status Pill & Quick Action
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (hasCustomPhoto) VerifiedGreen.copy(alpha = 0.12f) else PrimaryBlue.copy(alpha = 0.10f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (hasCustomPhoto) VerifiedGreen.copy(alpha = 0.3f) else PrimaryBlue.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.clickable { showPhotoEditorDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (hasCustomPhoto) Icons.Default.CheckCircle else Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                tint = if (hasCustomPhoto) VerifiedGreen else PrimaryBlue,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (hasCustomPhoto) "Custom Photo Active • Tap to Change" else "Using Initials Avatar • Tap to Upload",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                                color = if (hasCustomPhoto) VerifiedGreen else PrimaryBlue
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileMetricBadge("Category", profile.category)
                        ProfileMetricBadge("Income Tier", profile.familyIncomeRange)
                        ProfileMetricBadge("Profile Score", "${profile.profileStrengthScore}%")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onOpenOnboarding,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_profile_wizard_btn")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Edit Profile / Run Onboarding Wizard")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("btn_profile_signout")
                        ) {
                            Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sign Out")
                        }

                        TextButton(
                            onClick = { showDeleteConfirmDialog = true },
                            modifier = Modifier.weight(1f).testTag("btn_profile_delete_account")
                        ) {
                            Text("Delete Account", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Education Timeline Section
        item {
            Text("🎓 Academic Qualifications Timeline", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                profile.qualifications.forEach { q ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(PrimaryBlue.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.School, contentDescription = null, tint = PrimaryBlue)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(q.level, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                Text("${q.institution} • ${q.endYear}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Score: ${q.percentageOrCgpa}", style = MaterialTheme.typography.labelSmall.copy(color = AccentGreen, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }

        // Document Readiness Vault
        item {
            DocumentManagerSection(userId = profile.studentId)
        }
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Permanently Delete Account?") },
            text = {
                Text("This action will immediately revoke all active sessions, delete all uploaded documents from the encrypted vault, and erase your profile from the Maharashtra Student Connect network. This cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete My Data Permanently")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showPhotoEditorDialog) {
        ProfilePhotoEditorDialog(
            profile = profile,
            userId = profile.studentId,
            onDismiss = { showPhotoEditorDialog = false },
            onPhotoUpdated = { updated ->
                onUpdateProfile(updated)
            },
            onPhotoRemoved = { cleared ->
                onUpdateProfile(cleared)
            }
        )
    }
}

@Composable
private fun ProfileMetricBadge(title: String, value: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = Color.White))
        }
    }
}

@Composable
private fun DocumentItem(title: String, isReady: Boolean) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = Color.White)
            Text(
                text = if (isReady) "✓ Verified" else "⚠️ Pending",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = if (isReady) AccentGreen else AccentSaffron)
            )
        }
    }
}
