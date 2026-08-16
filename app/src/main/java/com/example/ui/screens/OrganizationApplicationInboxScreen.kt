package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.ApplicationJourneyStatus
import com.example.data.models.Organization
import com.example.data.models.OrganizationApplicationItem
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganizationApplicationInboxScreen(
    organization: Organization,
    applications: List<OrganizationApplicationItem>,
    onUpdateStatus: (String, ApplicationJourneyStatus) -> Unit,
    onBack: () -> Unit
) {
    var selectedStatusFilter by remember { mutableStateOf<ApplicationJourneyStatus?>(null) }
    var selectedApplicationDetail by remember { mutableStateOf<OrganizationApplicationItem?>(null) }

    val filteredApps = remember(applications, selectedStatusFilter) {
        if (selectedStatusFilter == null) applications
        else applications.filter { it.status == selectedStatusFilter }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Applications Inbox",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${filteredApps.size} applicants • ${organization.organizationName}",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // Privacy Isolation Notice
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AccentGreen.copy(alpha = 0.08f),
                border = androidx.compose.foundation.BorderStroke(1.dp, AccentGreen.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = AccentGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Consented Applications Only: Showing details explicitly authorized by students for recruitment review.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Status Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = selectedStatusFilter == null,
                        onClick = { selectedStatusFilter = null },
                        label = { Text("All (${applications.size})") }
                    )
                }
                val statuses = listOf(
                    ApplicationJourneyStatus.SUBMITTED,
                    ApplicationJourneyStatus.UNDER_REVIEW,
                    ApplicationJourneyStatus.INTERVIEW,
                    ApplicationJourneyStatus.SHORTLISTED,
                    ApplicationJourneyStatus.SELECTED
                )
                items(statuses) { status ->
                    val count = applications.count { it.status == status }
                    FilterChip(
                        selected = selectedStatusFilter == status,
                        onClick = { selectedStatusFilter = if (selectedStatusFilter == status) null else status },
                        label = { Text("${status.label} ($count)") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Applications List
            if (filteredApps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.Inbox, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No applications in this category",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("applications_inbox_list"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredApps) { app ->
                        ApplicationCard(
                            app = app,
                            onUpdateStatus = { newStatus -> onUpdateStatus(app.id, newStatus) },
                            onSelect = { selectedApplicationDetail = app }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }

    // Detail Bottom Sheet if selected
    selectedApplicationDetail?.let { detail ->
        ModalBottomSheet(
            onDismissRequest = { selectedApplicationDetail = null }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = detail.applicantName,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${detail.applicantEmail} • ${detail.applicantPhone ?: "Phone not shared"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PrimaryBlue.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "${detail.matchPercentage}% Match",
                            color = PrimaryBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(14.dp))

                Text(text = "Target Opportunity:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                Text(text = detail.opportunityTitle, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))

                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "Academic Background:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                Text(text = detail.educationSummary, style = MaterialTheme.typography.bodyMedium)

                detail.resumeTitle?.let { resTitle ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Attached Resume:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(text = resTitle, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                detail.resumeSummary?.let { Text(text = it, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp)) }
                            }
                        }
                    }
                }

                if (detail.sharedVaultDocumentNames.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Shared Vault Documents:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    detail.sharedVaultDocumentNames.forEach { doc ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AccentGreen, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = doc, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Update Candidate Pipeline Status:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        ApplicationJourneyStatus.UNDER_REVIEW,
                        ApplicationJourneyStatus.INTERVIEW,
                        ApplicationJourneyStatus.SHORTLISTED,
                        ApplicationJourneyStatus.SELECTED
                    ).forEach { status ->
                        val isCurrent = detail.status == status
                        Button(
                            onClick = {
                                onUpdateStatus(detail.id, status)
                                selectedApplicationDetail = null
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCurrent) AccentGreen else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = status.label, fontSize = 10.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApplicationCard(
    app: OrganizationApplicationItem,
    onUpdateStatus: (ApplicationJourneyStatus) -> Unit,
    onSelect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PrimaryBlue.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = app.applicantName.take(2).uppercase(),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        )
                    }
                    Column {
                        Text(
                            text = app.applicantName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${app.opportunityTitle} • ${app.studentDistrict}",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = getStatusColor(app.status).copy(alpha = 0.15f)
                ) {
                    Text(
                        text = app.status.label.uppercase(),
                        color = getStatusColor(app.status),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = app.educationSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (app.sharedVaultDocumentNames.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = AccentGreen, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${app.sharedVaultDocumentNames.size} Verified Vault Certificates Attached",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = AccentGreen)
                    )
                }
            }
        }
    }
}

private fun getStatusColor(status: ApplicationJourneyStatus): Color {
    return when (status) {
        ApplicationJourneyStatus.SUBMITTED -> PrimaryBlue
        ApplicationJourneyStatus.UNDER_REVIEW -> AccentSaffron
        ApplicationJourneyStatus.INTERVIEW -> Color(0xFF9C27B0)
        ApplicationJourneyStatus.SHORTLISTED -> Color(0xFF00897B)
        ApplicationJourneyStatus.SELECTED -> AccentGreen
        ApplicationJourneyStatus.REJECTED -> Color(0xFFC62828)
        else -> Color.Gray
    }
}
