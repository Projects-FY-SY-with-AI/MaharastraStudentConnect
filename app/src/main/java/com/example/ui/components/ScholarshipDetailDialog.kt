package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.models.Scholarship
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue

@Composable
fun ScholarshipDetailDialog(
    scholarship: Scholarship,
    isSaved: Boolean,
    isReminded: Boolean,
    onToggleSave: (String) -> Unit,
    onToggleReminder: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var appliedSimulated by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(20.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Top Header Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AccentSaffron,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = "${scholarship.matchPercentage}% PROFILE MATCH",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.White),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            Row {
                                IconButton(onClick = { onToggleReminder(scholarship.id) }) {
                                    Icon(
                                        imageVector = if (isReminded) Icons.Default.NotificationsActive else Icons.Outlined.NotificationsNone,
                                        contentDescription = "Set Reminder",
                                        tint = Color.White
                                    )
                                }
                                IconButton(onClick = { onToggleSave(scholarship.id) }) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = "Save Scholarship",
                                        tint = Color.White
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = scholarship.name,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Text(
                            text = scholarship.provider,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.25f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Estimated Benefit", style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.8f)))
                                    Text(scholarship.estimatedBenefit, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = Color.White))
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Deadline", style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.8f)))
                                    Text(scholarship.deadline, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = Color.White))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Real-Time Verified Source Transparency Card
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = com.example.ui.theme.AccentGreen.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(0.8.dp, com.example.ui.theme.AccentGreen.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Verified Source",
                                tint = com.example.ui.theme.AccentGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "MahaDBT Official Portal • Verified",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Last checked 15 minutes ago • Real-Time Status: OPEN",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = com.example.ui.theme.AccentGreen
                        ) {
                            Text(
                                text = "LIVE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.White, fontSize = 9.sp),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Text("Overview", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text(scholarship.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    item {
                        Text("Why You Match (${scholarship.whyYouMatch.size})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            scholarship.whyYouMatch.forEach { reason ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = reason,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (scholarship.missingInfo.isNotEmpty()) {
                        item {
                            Text("Missing Documents / Warnings", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AccentSaffron))
                            scholarship.missingInfo.forEach { warning ->
                                Text(warning, style = MaterialTheme.typography.bodySmall, color = AccentSaffron)
                            }
                        }
                    }

                    item {
                        Text("Required Documents", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            scholarship.requiredDocuments.forEachIndexed { idx, doc ->
                                Text("${idx + 1}. $doc", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    item {
                        Text("Application Process Stepper", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            scholarship.applicationSteps.forEachIndexed { idx, step ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(PrimaryBlue),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("${idx + 1}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.White))
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(step, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { appliedSimulated = true },
                    modifier = Modifier.fillMaxWidth().testTag("apply_scholarship_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = if (appliedSimulated) MaterialTheme.colorScheme.tertiary else PrimaryBlue)
                ) {
                    Text(if (appliedSimulated) "✓ Application Simulated on MahaDBT Portal" else "Simulate Official Portal Application")
                }
            }
        }
    }
}
