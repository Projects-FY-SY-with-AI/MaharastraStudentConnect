package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.ConsentCategory
import com.example.data.models.ConsentState
import com.example.data.models.StudentProfile
import com.example.data.models.UserConsentRecord
import com.example.services.security.PlatformSecurityRepository
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyControlCenterScreen(
    studentProfile: StudentProfile,
    securityRepository: PlatformSecurityRepository,
    onNavigateBack: () -> Unit
) {
    val consents by securityRepository.consentEngine.userConsents.collectAsStateWithLifecycle()
    val exportRequests by securityRepository.dataRetentionEngine.exportRequests.collectAsStateWithLifecycle()
    val deletionRequests by securityRepository.dataRetentionEngine.deletionRequests.collectAsStateWithLifecycle()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var deleteReason by remember { mutableStateOf("") }
    var showExportSuccessDialog by remember { mutableStateOf(false) }
    var exportedJsonPreview by remember { mutableStateOf<String?>(null) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    // Privacy Preference Toggles
    var anonymizeExternalSearch by remember { mutableStateOf(true) }
    var shareAggregateAnalytics by remember { mutableStateOf(false) }
    var enablePersonalizedMitra by remember { mutableStateOf(true) }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.US) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Privacy & Consent Control", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite))
                        Text("Manage Consents, Data Export & Deletion", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SophisticatedDarkNavBg)
            )
        },
        containerColor = SophisticatedDarkNavBg
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // 1. Privacy Banner
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(ModernAccentBlue.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = ModernAccentBlue,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Explicit Consent & Data Minimization",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite)
                                )
                                Text(
                                    text = "You maintain sovereign control over your academic records, certificates, and resumes.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Active Consents Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ACTIVE DATA SHARING CONSENTS",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = TextMuted)
                    )
                    Text(
                        text = "${consents.count { it.state == ConsentState.ACTIVE }} Active",
                        style = MaterialTheme.typography.labelSmall.copy(color = ModernAccentBlue, fontWeight = FontWeight.Bold)
                    )
                }
            }

            items(consents, key = { it.consentId }) { consent ->
                ConsentCard(
                    consent = consent,
                    dateFormat = dateFormat,
                    onRevoke = {
                        securityRepository.consentEngine.revokeConsent(consent.consentId)
                        snackbarMessage = "Revoked consent for ${consent.recipientOrgName}"
                    }
                )
            }

            // 3. Data Minimization & Telemetry Settings
            item {
                Text(
                    text = "DATA MINIMIZATION & AI SETTINGS",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = TextMuted)
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Anonymize External Search Queries", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhite))
                                Text("Strips your PRN, name, income, and caste before searching scholarship engines.", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                            }
                            Switch(
                                checked = anonymizeExternalSearch,
                                onCheckedChange = { anonymizeExternalSearch = it }
                            )
                        }

                        HorizontalDivider(color = DarkBorderColor)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Mitra AI Context Sanitization", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhite))
                                Text("Auto-redacts financial figures and confidential documents before querying LLM providers.", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                            }
                            Switch(
                                checked = enablePersonalizedMitra,
                                onCheckedChange = { enablePersonalizedMitra = it }
                            )
                        }

                        HorizontalDivider(color = DarkBorderColor)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Aggregate Analytics Participation", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhite))
                                Text("Contribute anonymized placement stats to Maharashtra district reports.", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                            }
                            Switch(
                                checked = shareAggregateAnalytics,
                                onCheckedChange = { shareAggregateAnalytics = it }
                            )
                        }
                    }
                }
            }

            // 4. Data Export & Account Deletion
            item {
                Text(
                    text = "DATA PORTABILITY & RIGHT TO BE FORGOTTEN",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = TextMuted)
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = ModernAccentBlue)
                            Text("Export Student Data Archive", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhite))
                        }
                        Text(
                            "Download a complete, machine-readable JSON archive containing your academic profile, verified skills, and consent history.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )
                        OutlinedButton(
                            onClick = {
                                val req = securityRepository.dataRetentionEngine.requestDataExport(studentProfile.studentId)
                                exportedJsonPreview = securityRepository.dataRetentionEngine.generateExportJsonPayload(
                                    userId = studentProfile.studentId,
                                    fullName = studentProfile.name,
                                    email = studentProfile.email,
                                    college = studentProfile.currentCollege,
                                    skills = studentProfile.skills,
                                    savedOppCount = studentProfile.savedItemIds.size
                                )
                                showExportSuccessDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate Data Archive (.json)")
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        HorizontalDivider(color = DarkBorderColor)
                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Color(0xFFEF5350))
                            Text("Delete Student Account & Vault", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFFEF5350)))
                        }
                        Text(
                            "Permanently purge your account, uploaded certificates, and application records with a 7-day cancellation grace period.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )
                        Button(
                            onClick = { showDeleteDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Request Account Deletion")
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    // Export Success Dialog
    if (showExportSuccessDialog && exportedJsonPreview != null) {
        AlertDialog(
            onDismissRequest = { showExportSuccessDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ModernSuccessGreen)
                    Text("Data Archive Generated")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Your authenticated data payload is ready for export. Preview of included profile nodes:")
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF1E293B),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = exportedJsonPreview ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = TextWhite),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showExportSuccessDialog = false }) {
                    Text("Done")
                }
            }
        )
    }

    // Account Deletion Dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFEF5350))
                    Text("Confirm Account Deletion")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Are you sure you want to delete your account? This will initiate a 7-day grace period, after which all certificates, marksheets, and personal records will be permanently purged.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = deleteReason,
                        onValueChange = { deleteReason = it },
                        label = { Text("Reason for deletion (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        securityRepository.dataRetentionEngine.requestAccountDeletion(
                            userId = studentProfile.studentId,
                            reason = deleteReason.ifBlank { "User requested account closure" }
                        )
                        showDeleteDialog = false
                        snackbarMessage = "Account deletion initiated. You have 7 days to cancel before final purge."
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Text("Initiate Deletion")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ConsentCard(
    consent: UserConsentRecord,
    dateFormat: SimpleDateFormat,
    onRevoke: () -> Unit
) {
    val isActive = consent.state == ConsentState.ACTIVE

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) DarkSurfaceColor else Color(0xFF1E293B)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = when (consent.category) {
                            ConsentCategory.DOCUMENT -> Color(0xFF8E24AA).copy(alpha = 0.2f)
                            ConsentCategory.RESUME -> ModernAccentBlue.copy(alpha = 0.2f)
                            ConsentCategory.PROFILE -> ModernSuccessGreen.copy(alpha = 0.2f)
                            else -> ModernWarmAccent.copy(alpha = 0.2f)
                        }
                    ) {
                        Text(
                            text = consent.category.displayName,
                            color = when (consent.category) {
                                ConsentCategory.DOCUMENT -> Color(0xFFCE93D8)
                                ConsentCategory.RESUME -> ModernAccentBlue
                                ConsentCategory.PROFILE -> ModernSuccessGreen
                                else -> ModernWarmAccent
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (isActive) {
                        Surface(shape = RoundedCornerShape(4.dp), color = ModernSuccessGreen.copy(alpha = 0.2f)) {
                            Text("ACTIVE", color = ModernSuccessGreen, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                        }
                    } else {
                        Surface(shape = RoundedCornerShape(4.dp), color = Color(0xFFEF5350).copy(alpha = 0.2f)) {
                            Text("REVOKED", color = Color(0xFFEF5350), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                        }
                    }
                }

                if (isActive) {
                    TextButton(
                        onClick = onRevoke,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFEF5350)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Revoke", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = consent.recipientOrgName,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhite)
            )
            Text(
                text = "Purpose: ${consent.purpose}",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
            )
            Text(
                text = "Scope: ${consent.scopeDescription}",
                style = MaterialTheme.typography.bodySmall.copy(color = TextWhite, fontSize = 12.sp)
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isActive) "Valid until: ${dateFormat.format(Date(consent.expiresAt))}" else "Revoked by student",
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 11.sp)
            )
        }
    }
}
