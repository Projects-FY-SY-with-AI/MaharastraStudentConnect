package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.*
import com.example.services.journey.ApplicationReadinessEngine
import com.example.services.journey.NextActionEngine
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplicationDetailJourneyScreen(
    journey: StudentApplicationJourney,
    profile: StudentProfile,
    userDocuments: List<StudentDocument>,
    notes: List<ApplicationNote>,
    onBackClick: () -> Unit,
    onStatusChange: (ApplicationJourneyStatus) -> Unit,
    onAddNote: (String) -> Unit,
    onOpenDocumentVault: () -> Unit
) {
    val readinessEngine = remember { ApplicationReadinessEngine() }
    val nextActionEngine = remember { NextActionEngine() }

    val readinessReport = remember(journey, profile, userDocuments) {
        readinessEngine.calculateReadiness(journey, emptyList(), profile, userDocuments)
    }
    val nextAction = remember(journey) {
        nextActionEngine.determineNextAction(journey, readinessReport.checklistItems)
    }

    var noteText by remember { mutableStateOf("") }
    var showStatusPicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Application Detail", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = { showStatusPicker = true }) {
                        Text("Update Status", fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .testTag("application_detail_journey_screen")
        ) {
            // Header Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = journey.opportunityType.label.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(android.graphics.Color.parseColor(journey.status.badgeColorHex)).copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = journey.status.label,
                                    color = Color(android.graphics.Color.parseColor(journey.status.badgeColorHex)),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = journey.opportunityTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = journey.organizationName,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (!journey.deadline.isNullOrEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Event, null, tint = AccentSaffron, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Deadline: ${journey.deadline}",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = AccentSaffron
                                )
                            }
                        }
                    }
                }
            }

            // Readiness Meter Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Application Readiness Score",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${readinessReport.scorePercentage}%",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = PrimaryBlue
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { readinessReport.scorePercentage / 100f },
                            color = PrimaryBlue,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Status: ${readinessReport.readinessStatusLabel}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        readinessReport.unknownRequirementsWarning?.let { warning ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "⚠ $warning",
                                fontSize = 11.sp,
                                color = AccentSaffron
                            )
                        }
                    }
                }
            }

            // Dynamic Requirement Checklist
            item {
                Text(
                    text = "Dynamic Requirement Checklist",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            items(readinessReport.checklistItems, key = { it.id }) { req ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(
                            imageVector = if (req.status == RequirementStatus.COMPLETED) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (req.status == RequirementStatus.COMPLETED) PrimaryBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = req.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = req.description,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            req.matchingVaultDocumentId?.let {
                                Text(
                                    text = "✓ Verified from Document Vault",
                                    fontSize = 11.sp,
                                    color = PrimaryBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (req.status != RequirementStatus.COMPLETED) {
                            TextButton(onClick = onOpenDocumentVault) {
                                Text("Vault", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Private Application Notes Section
            item {
                Text(
                    text = "Private Student Notes",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        placeholder = { Text("Add private note (e.g. Reference No., interview tips)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (noteText.isNotBlank()) {
                                onAddNote(noteText)
                                noteText = ""
                            }
                        }
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Add Note", tint = PrimaryBlue)
                    }
                }
            }

            items(notes, key = { it.id }) { note ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "• ${note.content}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }

    if (showStatusPicker) {
        AlertDialog(
            onDismissRequest = { showStatusPicker = false },
            title = { Text("Update Application Status") },
            text = {
                Column {
                    ApplicationJourneyStatus.values().take(8).forEach { status ->
                        TextButton(
                            onClick = {
                                onStatusChange(status)
                                showStatusPicker = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(status.label, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStatusPicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
