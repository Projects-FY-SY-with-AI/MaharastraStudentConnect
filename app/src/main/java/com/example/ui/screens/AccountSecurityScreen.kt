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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.ReauthenticationRequirement
import com.example.data.models.UserSessionInfo
import com.example.services.security.PlatformSecurityRepository
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSecurityScreen(
    securityRepository: PlatformSecurityRepository,
    onNavigateBack: () -> Unit
) {
    val activeSessions by securityRepository.sessionManager.activeSessions.collectAsStateWithLifecycle()
    val reauthChallenge by securityRepository.sessionManager.reauthChallenge.collectAsStateWithLifecycle()

    var showRevokeAllDialog by remember { mutableStateOf(false) }
    var actionToConfirmAfterReauth by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Account & Session Security", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite))
                        Text("Device Sessions & Identity Verification", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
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

            // 1. Security Overview Banner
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
                                    .background(ModernSuccessGreen.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = "Shield",
                                    tint = ModernSuccessGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Zero-Trust Device Integrity",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite)
                                )
                                Text(
                                    text = "All sensitive operations require verified cryptographic tokens & active consent.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = DarkBorderColor)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Active Devices", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                                Text("${activeSessions.size} Sessions", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ModernAccentBlue))
                            }
                            OutlinedButton(
                                onClick = { showRevokeAllDialog = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF5350)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Revoke Other Sessions", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // 2. Active Sessions Header
            item {
                Text(
                    text = "ACTIVE SESSIONS & SIGN-IN HISTORY",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = TextMuted)
                )
            }

            // 3. Session Items
            items(activeSessions, key = { it.sessionId }) { session ->
                SessionCard(
                    session = session,
                    dateFormat = dateFormat,
                    onRevoke = {
                        securityRepository.sessionManager.revokeSession(session.sessionId)
                        snackbarMessage = "Revoked session on ${session.deviceName}"
                    }
                )
            }

            // 4. Sensitive Actions & Re-Authentication Trigger Demo
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = ModernWarmAccent, modifier = Modifier.size(20.dp))
                            Text("Re-Authentication Safeguards", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "High-risk actions (e.g. exporting identity records, deleting account, or revoking all sessions) require fresh credential validation.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                securityRepository.sessionManager.triggerReauthentication(ReauthenticationRequirement.REVOKE_ALL_SESSIONS)
                                actionToConfirmAfterReauth = {
                                    val count = securityRepository.sessionManager.revokeAllOtherSessions()
                                    snackbarMessage = "Successfully revoked $count background sessions."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ModernAccentBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Test Re-Authentication Challenge")
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    // Re-Authentication Dialog
    if (reauthChallenge != ReauthenticationRequirement.NONE) {
        AlertDialog(
            onDismissRequest = {
                securityRepository.sessionManager.cancelReauthentication()
                pinInput = ""
                pinError = null
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.VpnKey, contentDescription = null, tint = ModernWarmAccent)
                    Text("Confirm Your Identity", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Reason: ${reauthChallenge.reason}",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Text(
                        text = "Enter your student account PIN or password to proceed:",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            pinInput = it
                            pinError = null
                        },
                        label = { Text("Security PIN / Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        isError = pinError != null,
                        supportingText = pinError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinInput.isNotBlank()) {
                            val success = securityRepository.sessionManager.completeReauthentication(pinInput)
                            if (success) {
                                actionToConfirmAfterReauth?.invoke()
                                actionToConfirmAfterReauth = null
                                pinInput = ""
                                pinError = null
                            } else {
                                pinError = "Invalid credentials. Please try again."
                            }
                        } else {
                            pinError = "Please enter your security PIN."
                        }
                    }
                ) {
                    Text("Verify & Continue")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        securityRepository.sessionManager.cancelReauthentication()
                        pinInput = ""
                        pinError = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Revoke All Dialog
    if (showRevokeAllDialog) {
        AlertDialog(
            onDismissRequest = { showRevokeAllDialog = false },
            title = { Text("Revoke All Other Sessions?") },
            text = {
                Text("This will immediately sign out all active web and mobile sessions except this current device. You will need to sign in again on those devices.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        val count = securityRepository.sessionManager.revokeAllOtherSessions()
                        showRevokeAllDialog = false
                        snackbarMessage = "Revoked $count active sessions."
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Text("Revoke All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRevokeAllDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SessionCard(
    session: UserSessionInfo,
    dateFormat: SimpleDateFormat,
    onRevoke: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (session.isCurrentSession) DarkSurfaceColor else Color(0xFF1E293B)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (session.deviceType.contains("Phone", ignoreCase = true)) Icons.Default.Smartphone else Icons.Default.Laptop,
                        contentDescription = null,
                        tint = if (session.isCurrentSession) ModernSuccessGreen else ModernAccentBlue,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = session.deviceName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhite)
                            )
                            if (session.isCurrentSession) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = ModernSuccessGreen.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "THIS DEVICE",
                                        color = ModernSuccessGreen,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = session.ipAddressMasked,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )
                    }
                }

                if (!session.isCurrentSession) {
                    IconButton(onClick = onRevoke) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Revoke",
                            tint = Color(0xFFEF5350)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "First seen: ${dateFormat.format(Date(session.createdAt))}",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 11.sp)
                )
                Text(
                    text = "Last active: ${dateFormat.format(Date(session.lastActiveAt))}",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 11.sp)
                )
            }
        }
    }
}
