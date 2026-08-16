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
import com.example.data.models.Opportunity
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OpportunityDetailDialog(
    opportunity: Opportunity,
    isSaved: Boolean,
    onToggleSave: (String) -> Unit,
    onDismiss: () -> Unit,
    onApplyConsent: ((Opportunity) -> Unit)? = null,
    onReport: ((Opportunity) -> Unit)? = null
) {
    var applied by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(20.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "${opportunity.matchPercentage}% PROFILE MATCH",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Row {
                        if (onReport != null) {
                            IconButton(onClick = { onReport(opportunity) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Flag,
                                    contentDescription = "Report Listing",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        IconButton(onClick = { onToggleSave(opportunity.id) }) {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Save Opportunity",
                                tint = AccentSaffron
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = opportunity.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "🏢 ${opportunity.organization} • ${opportunity.category}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Stipend / Earnings", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(opportunity.earnings, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Work Mode", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${opportunity.workType} (${opportunity.location})", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Text("Description & Scope", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text(opportunity.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    item {
                        Text("Required Skills", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            opportunity.requiredSkills.forEach { skill ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = PrimaryBlue.copy(alpha = 0.15f)
                                ) {
                                    Text(skill, style = MaterialTheme.typography.labelSmall.copy(color = PrimaryBlue), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }

                    item {
                        Text("Additional Info", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("• Duration: ${opportunity.duration}", style = MaterialTheme.typography.bodySmall)
                        Text("• District: ${opportunity.district} (${opportunity.taluka} Taluka)", style = MaterialTheme.typography.bodySmall)
                        Text("• Posted: ${opportunity.postedTime} • ${opportunity.applicantCount} Applicants", style = MaterialTheme.typography.bodySmall)
                        Text("• Contact Desk: ${opportunity.contactEmail}", style = MaterialTheme.typography.bodySmall)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (onApplyConsent != null) {
                            onApplyConsent(opportunity)
                            onDismiss()
                        } else {
                            applied = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("apply_opportunity_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = if (applied) MaterialTheme.colorScheme.tertiary else PrimaryBlue)
                ) {
                    Text(if (applied) "✓ Application Submitted to Organization" else "Apply with Verified Consent")
                }
            }
        }
    }
}

@Composable
fun PostOpportunityDialog(
    onDismiss: () -> Unit,
    onPost: (Opportunity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var org by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Part-Time Job") }
    var workType by remember { mutableStateOf("On-site") }
    var earnings by remember { mutableStateOf("₹8,000 - ₹12,000 / month") }
    var skillsText by remember { mutableStateOf("Communication, Python, MS Office") }
    var description by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.90f)
                .clip(RoundedCornerShape(20.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Post Student Opportunity", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Opportunity Title") },
                            modifier = Modifier.fillMaxWidth().testTag("post_opp_title")
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = org,
                            onValueChange = { org = it },
                            label = { Text("Organization / Institution Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = earnings,
                            onValueChange = { earnings = it },
                            label = { Text("Stipend / Expected Earnings") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = skillsText,
                            onValueChange = { skillsText = it },
                            label = { Text("Required Skills (Comma separated)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Detailed Description & Requirements") },
                            modifier = Modifier.fillMaxWidth().height(100.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val newOpp = Opportunity(
                            id = "opp_${System.currentTimeMillis()}",
                            title = if (title.isBlank()) "Student Support Associate" else title,
                            organization = if (org.isBlank()) "Pune Campus Org" else org,
                            district = "Pune",
                            taluka = "Haveli",
                            location = "Shivajinagar, Pune",
                            distanceKm = 2.0,
                            category = category,
                            workType = workType,
                            earnings = earnings,
                            requiredSkills = skillsText.split(",").map { it.trim() },
                            duration = "Flexible Hours",
                            matchPercentage = 88,
                            postedTime = "Just now",
                            applicantCount = 1,
                            description = if (description.isBlank()) "Looking for motivated students to support organization tasks." else description
                        )
                        onPost(newOpp)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth().testTag("publish_opp_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Publish Opportunity to MSC Feed")
                }
            }
        }
    }
}
