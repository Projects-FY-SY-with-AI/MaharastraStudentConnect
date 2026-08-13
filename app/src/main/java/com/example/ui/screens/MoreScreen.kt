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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.StudentProfile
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
    onNavigateToProfile: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Command Center", fontWeight = FontWeight.Bold, color = TextWhite) },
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
            // Student Profile Identity Card Header
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth().clickable { onNavigateToProfile() }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(SaffronPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = studentProfile.name.take(1),
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(studentProfile.name, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("${studentProfile.currentCourse} • Active Student", color = SaffronPrimary, fontSize = 13.sp)
                            Text("${studentProfile.currentCollege} • ${studentProfile.district}", color = LightGrayText, fontSize = 12.sp)
                        }

                        Icon(Icons.Default.ChevronRight, contentDescription = "View Profile", tint = LightGrayText)
                    }
                }
            }

            // Section 1: ACADEMIC
            item {
                MoreSectionHeader("ACADEMIC", "College, Course & Official Notices")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoreMenuItem(
                        title = "My Feed & College Notices",
                        subtitle = "Official SPPU exam timetables & campus updates",
                        icon = Icons.Outlined.DynamicFeed,
                        badgeText = "2 URGENT",
                        badgeColor = Color(0xFFEF5350),
                        onClick = onNavigateToMyCollege
                    )
                    MoreMenuItem(
                        title = "Academic Journey & Enrolment",
                        subtitle = "Track degree progress, marksheets & certificates",
                        icon = Icons.Outlined.School,
                        badgeText = "SEM 2",
                        badgeColor = PrimaryBlue,
                        onClick = onNavigateToAcademicProfile
                    )
                }
            }

            // Section 2: GROWTH & SKILLS
            item {
                MoreSectionHeader("GROWTH", "Skills, Certifications & Achievements")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoreMenuItem(
                        title = "Skills Explorer & Catalog",
                        subtitle = "Structured taxonomy across Tech, Business & Creative",
                        icon = Icons.Outlined.Psychology,
                        badgeText = "60+ SKILLS",
                        badgeColor = SaffronPrimary,
                        onClick = onNavigateToSkills
                    )
                    MoreMenuItem(
                        title = "Saved Opportunities",
                        subtitle = "Your bookmarked scholarships, jobs & competitions",
                        icon = Icons.Outlined.Bookmark,
                        badgeText = "3 SAVED",
                        badgeColor = EmeraldGreen,
                        onClick = onNavigateToMyCollege
                    )
                }
            }

            // Section 3: TOOLS & PREFERENCES
            item {
                MoreSectionHeader("TOOLS & PREFERENCES", "Search, Deadlines & Personalization")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoreMenuItem(
                        title = "Global Unified Search",
                        subtitle = "Search colleges, courses, scholarships, jobs & skills",
                        icon = Icons.Outlined.Search,
                        badgeText = "NEW",
                        badgeColor = SaffronPrimary,
                        onClick = onNavigateToSearch
                    )
                    MoreMenuItem(
                        title = "Deadline Intelligence Tracker",
                        subtitle = "Timeline view for scholarships & exam forms",
                        icon = Icons.Outlined.CalendarMonth,
                        badgeText = "THIS WEEK",
                        badgeColor = Color(0xFFFFB74D),
                        onClick = onNavigateToDeadlines
                    )
                    MoreMenuItem(
                        title = "Opportunity Preferences",
                        subtitle = "Configure Open to Jobs, Internships, Stipend & Location",
                        icon = Icons.Outlined.WorkOutline,
                        badgeText = "ACTIVE",
                        badgeColor = EmeraldGreen,
                        onClick = onNavigateToOpportunityPreferences
                    )
                    MoreMenuItem(
                        title = "Notification Preferences",
                        subtitle = "Customize alerts for scholarships, deadlines & jobs",
                        icon = Icons.Outlined.NotificationsActive,
                        onClick = onNavigateToNotificationPreferences
                    )
                    MoreMenuItem(
                        title = "Mitra AI Student Assistant",
                        subtitle = "Conversational guidance powered by state database",
                        icon = Icons.Outlined.AutoAwesome,
                        badgeText = "AI",
                        badgeColor = PrimaryBlue,
                        onClick = onNavigateToMitraAi
                    )
                }
            }

            // Section 4: ACCOUNT & PRIVACY
            item {
                MoreSectionHeader("ACCOUNT & DATA", "Privacy, Security & Sources")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoreMenuItem(
                        title = "Data Sources & Verification",
                        subtitle = "MahaDBT, SPPU, QuickHeal, LPF trust status",
                        icon = Icons.Outlined.Verified,
                        onClick = onNavigateToProfile
                    )
                    MoreMenuItem(
                        title = "Student Privacy Controls",
                        subtitle = "Manage category, income & location privacy",
                        icon = Icons.Outlined.Security,
                        onClick = onNavigateToProfile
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
        Text(title, color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text(subtitle, color = LightGrayText, fontSize = 11.sp)
    }
}

@Composable
fun MoreMenuItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeText: String? = null,
    badgeColor: Color = SaffronPrimary,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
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
                Icon(icon, contentDescription = title, tint = badgeColor, modifier = Modifier.size(22.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    if (badgeText != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(badgeColor.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(badgeText, color = badgeColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(subtitle, color = LightGrayText, fontSize = 12.sp)
            }

            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = LightGrayText, modifier = Modifier.size(18.dp))
        }
    }
}
