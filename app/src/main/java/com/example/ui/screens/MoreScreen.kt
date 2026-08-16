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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.StudentProfile
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(
    studentProfile: StudentProfile,
    onNavigateToMyCollege: () -> Unit,
    onNavigateToAcademicProfile: () -> Unit,
    onNavigateToSkills: () -> Unit,
    onNavigateToDeadlines: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToOpportunityPreferences: () -> Unit,
    onNavigateToNotificationPreferences: () -> Unit,
    onNavigateToMitraAi: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToAppearance: () -> Unit = {},
    onNavigateToAboutMsc: () -> Unit = {},
    onNavigateToOrganizations: () -> Unit = {},
    onSwitchToOrganizationWorkspace: () -> Unit = {},
    onRegisterOrganization: () -> Unit = {},
    onNavigateToSafetyCenter: () -> Unit = {},
    onNavigateToPlatformAdmin: () -> Unit = {},
    onNavigateToMessages: () -> Unit = {},
    onNavigateToIntelligenceExplorer: () -> Unit = {},
    onNavigateToIntelligencePreferences: () -> Unit = {},
    onNavigateToDataNetworkHub: () -> Unit = {},
    onNavigateToAccountSecurity: () -> Unit = {},
    onNavigateToPrivacyControl: () -> Unit = {},
    onNavigateToSecurityOperations: () -> Unit = {},
    onNavigateToPlatformHealth: () -> Unit = {},
    onNavigateToPerformanceSettings: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Command Center",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Student Profile Identity Card Header
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToProfile() }
                        .testTag("more_profile_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StudentAvatar(
                            name = studentProfile.name,
                            photoUrl = studentProfile.photoUrl,
                            localCacheUri = studentProfile.avatarLocalCacheUri,
                            size = 54.dp,
                            elevation = 2.dp,
                            borderWidth = 1.5.dp,
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                            testTag = "more_profile_avatar"
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                studentProfile.name.ifBlank { "MSC Student" },
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${studentProfile.currentCourse.ifBlank { "Student" }} • Active Student",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${studentProfile.currentCollege.ifBlank { "Maharashtra University" }} • ${studentProfile.district.ifBlank { "Maharashtra" }}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = "View Profile",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Section 1: APPEARANCE & ABOUT MSC (PHASE 20 HIGHLIGHT)
            item {
                MoreSectionHeader("APPEARANCE & ABOUT", "Themes, Personalization & Creator Information")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoreMenuItem(
                        title = "Appearance & Themes",
                        subtitle = "7 custom color themes, Dark/Light modes, dynamic Material You",
                        icon = Icons.Outlined.Palette,
                        badgeText = "NEW",
                        badgeColor = MaterialTheme.colorScheme.primary,
                        onClick = onNavigateToAppearance
                    )
                    MoreMenuItem(
                        title = "About MSC & Creator",
                        subtitle = "MSC — Maharashtra Student Connect, Rohan Salunke, AI Attribution",
                        icon = Icons.Outlined.Info,
                        badgeText = "SHOWCASE",
                        badgeColor = AccentSaffron,
                        onClick = onNavigateToAboutMsc
                    )
                    MoreMenuItem(
                        title = "Notification Preferences",
                        subtitle = "Instant alerts, daily digest, deadline reminders",
                        icon = Icons.Outlined.Notifications,
                        onClick = onNavigateToNotificationPreferences
                    )
                }
            }

            // Section 2: ACADEMIC & CAREER INTELLIGENCE
            item {
                MoreSectionHeader("ACADEMIC & CAREER INTELLIGENCE", "College Hub, Academic History & Skills")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoreMenuItem(
                        title = "My College Hub",
                        subtitle = "Notices, department directory, faculty connect & timetable",
                        icon = Icons.Outlined.AccountBalance,
                        badgeText = "CAMPUS",
                        badgeColor = MaterialTheme.colorScheme.primary,
                        onClick = onNavigateToMyCollege
                    )
                    MoreMenuItem(
                        title = "Academic Journey & Marks",
                        subtitle = "10th, 12th, Semester CGPA, backlog tracker & transcripts",
                        icon = Icons.Outlined.School,
                        badgeText = "ACADEMICS",
                        badgeColor = MaterialTheme.colorScheme.secondary,
                        onClick = onNavigateToAcademicProfile
                    )
                    MoreMenuItem(
                        title = "Skill Directory & Taxonomy",
                        subtitle = "Maharashtra skill registry across 40+ engineering & IT domains",
                        icon = Icons.Outlined.Psychology,
                        onClick = onNavigateToSkills
                    )
                    MoreMenuItem(
                        title = "Deadlines & Tracker",
                        subtitle = "Active scholarships, exam registrations & job applications",
                        icon = Icons.Outlined.Timer,
                        badgeText = "URGENT",
                        badgeColor = Color(0xFFEF4444),
                        onClick = onNavigateToDeadlines
                    )
                }
            }

            // Section 3: AI COPILOT & INTELLIGENCE
            item {
                MoreSectionHeader("INTELLIGENCE & AI COPILOT", "Mitra AI, Market Trends & Career Mapping")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoreMenuItem(
                        title = "Ask Mitra AI Assistant",
                        subtitle = "Grounded multi-provider reasoning with Gemini & NVIDIA",
                        icon = Icons.Outlined.AutoAwesome,
                        badgeText = "MITRA AI",
                        badgeColor = AccentSaffron,
                        onClick = onNavigateToMitraAi
                    )
                    MoreMenuItem(
                        title = "Career Intelligence Explorer",
                        subtitle = "Target role roadmaps, market demand & skill gap analysis",
                        icon = Icons.Outlined.TrendingUp,
                        badgeText = "INTELLIGENCE",
                        badgeColor = MaterialTheme.colorScheme.primary,
                        onClick = onNavigateToIntelligenceExplorer
                    )
                }
            }

            // Section 4: DATA CONNECTORS & TRUST
            item {
                MoreSectionHeader("DATA NETWORK & VERIFICATION", "Real Ingestion Feeds & Trust Assurance")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoreMenuItem(
                        title = "Data Network Hub",
                        subtitle = "Real feeds: MahaDBT, SPPU & Verified Employer connectors",
                        icon = Icons.Outlined.Hub,
                        badgeText = "LIVE FEEDS",
                        badgeColor = EmeraldGreen,
                        onClick = onNavigateToDataNetworkHub
                    )
                    MoreMenuItem(
                        title = "Safety & Verification Center",
                        subtitle = "Zero-tolerance fraud verification, verified badges & guidelines",
                        icon = Icons.Outlined.Shield,
                        badgeText = "VERIFIED",
                        badgeColor = EmeraldGreen,
                        onClick = onNavigateToSafetyCenter
                    )
                }
            }

            // Section 5: PRIVACY & SECURITY
            item {
                MoreSectionHeader("PRIVACY & SECURITY VAULT", "Consent Management & Security Operations")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoreMenuItem(
                        title = "Privacy & Consent Vault",
                        subtitle = "Manage active grants, data export & account deletion",
                        icon = Icons.Outlined.VpnKey,
                        badgeText = "SOVEREIGN",
                        badgeColor = EmeraldGreen,
                        onClick = onNavigateToPrivacyControl
                    )
                    MoreMenuItem(
                        title = "Account Security & Passkeys",
                        subtitle = "Device authorization, active sessions & biometric protection",
                        icon = Icons.Outlined.Lock,
                        onClick = onNavigateToAccountSecurity
                    )
                    MoreMenuItem(
                        title = "SOC Security Operations",
                        subtitle = "Threat matrix, audit logs & incident triage",
                        icon = Icons.Outlined.Security,
                        badgeText = "SOC ADMIN",
                        badgeColor = Color(0xFFE53935),
                        onClick = onNavigateToSecurityOperations
                    )
                }
            }

            // Section 6: PERFORMANCE & OPERATIONS
            item {
                MoreSectionHeader("SCALABILITY & PRODUCTION OPERATIONS", "Performance, Reliability & Data Saver")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoreMenuItem(
                        title = "Data Saver & Performance Mode",
                        subtitle = "Adaptive bandwidth, SQLite cache compaction & network metrics",
                        icon = Icons.Outlined.Speed,
                        badgeText = "DATA SAVER",
                        badgeColor = MaterialTheme.colorScheme.primary,
                        onClick = onNavigateToPerformanceSettings
                    )
                    MoreMenuItem(
                        title = "Platform Operations Vitals",
                        subtitle = "Live vitals, circuit breakers, delta sync & self-healing logs",
                        icon = Icons.Outlined.QueryStats,
                        badgeText = "VITALS",
                        badgeColor = EmeraldGreen,
                        onClick = onNavigateToPlatformHealth
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun MoreSectionHeader(title: String, subtitle: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 0.5.sp
        )
        Text(
            text = subtitle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
    }
}

@Composable
fun MoreMenuItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeText: String? = null,
    badgeColor: Color = AccentSaffron,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = title,
                    tint = badgeColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (badgeText != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(badgeColor.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = badgeText,
                                color = badgeColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    text = subtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
