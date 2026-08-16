package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.StudentProfile
import com.example.services.mode.AccountRoleMode
import com.example.services.mode.AppMode
import com.example.services.mode.AppModeManager
import com.example.ui.theme.*

@Composable
fun AppSidebarDrawer(
    studentProfile: StudentProfile,
    onNavigateToTab: (String) -> Unit,
    onOpenMitraAi: () -> Unit,
    onCloseDrawer: () -> Unit,
    drawerState: DrawerState,
    content: @Composable () -> Unit
) {
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                drawerTonalElevation = 6.dp,
                modifier = Modifier
                    .width(320.dp)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                        .testTag("app_sidebar_drawer_content")
                ) {
                    // 1. TOP SECTION: Student Identity Card (Click opens Profile)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onNavigateToTab("PROFILE")
                                onCloseDrawer()
                            }
                            .testTag("sidebar_profile_header")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StudentAvatar(
                                    name = studentProfile.name,
                                    photoUrl = studentProfile.photoUrl,
                                    localCacheUri = studentProfile.avatarLocalCacheUri,
                                    size = 48.dp,
                                    elevation = 2.dp,
                                    borderWidth = 1.5.dp,
                                    borderColor = Color.White.copy(alpha = 0.4f),
                                    testTag = "sidebar_profile_avatar"
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = studentProfile.name.ifBlank { "Maharashtra Student" },
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${studentProfile.currentCourse} • ${studentProfile.district}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = studentProfile.currentCollege,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Profile Completion / Verification Indicator
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = VerifiedGreen.copy(alpha = 0.2f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = VerifiedGreen,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${studentProfile.profileStrengthScore}% Complete",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = VerifiedGreen
                                        )
                                    }
                                }

                                Text(
                                    text = "${studentProfile.category} • View Profile",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 2. Showcase / Demo Mode Switcher Banner
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (AppModeManager.isDemoActive()) AccentSaffron.copy(alpha = 0.15f) else PrimaryBlue.copy(alpha = 0.12f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (AppModeManager.isDemoActive()) AccentSaffron.copy(alpha = 0.4f) else PrimaryBlue.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                AppModeManager.toggleDemoRealMode()
                                onCloseDrawer()
                            }
                            .testTag("sidebar_mode_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (AppModeManager.isDemoActive()) Icons.Outlined.Preview else Icons.Default.VerifiedUser,
                                    contentDescription = "Mode",
                                    tint = if (AppModeManager.isDemoActive()) AccentSaffron else PrimaryBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = AppModeManager.currentMode.displayTitle,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (AppModeManager.isDemoActive()) "Sample data active • Tap for Real Mode" else "Real Student Platform • Tap for Demo",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                Icons.Default.SwapHoriz,
                                contentDescription = "Switch",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // SECTION A: PRIMARY
                    SidebarSectionTitle("PRIMARY NAVIGATION")
                    SidebarNavItem(
                        icon = Icons.Outlined.Home,
                        label = "Home Command Center",
                        onClick = { onNavigateToTab("OVERVIEW"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.AutoAwesome,
                        label = "For You Feed",
                        onClick = { onNavigateToTab("FOR_YOU"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.Explore,
                        label = "Explore Discovery",
                        onClick = { onNavigateToTab("EXPLORE"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.Search,
                        label = "Unified Search",
                        onClick = { onNavigateToTab("UNIFIED_SEARCH"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.Map,
                        label = "My Journey & Tracker",
                        onClick = { onNavigateToTab("MY_JOURNEY"); onCloseDrawer() }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // SECTION B: ACADEMIC
                    SidebarSectionTitle("ACADEMIC INTELLIGENCE")
                    SidebarNavItem(
                        icon = Icons.Outlined.AccountBalance,
                        label = "My College & Notices",
                        onClick = { onNavigateToTab("MY_COLLEGE"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.School,
                        label = "MahaDBT Scholarships",
                        onClick = { onNavigateToTab("SCHOLARSHIPS"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.CalendarMonth,
                        label = "Academic Calendar",
                        onClick = { onNavigateToTab("UNIFIED_CALENDAR"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.FolderSpecial,
                        label = "Secure Document Vault",
                        onClick = { onNavigateToTab("PROFILE"); onCloseDrawer() }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // SECTION C: CAREER & SKILLS
                    SidebarSectionTitle("CAREER & SKILLS")
                    SidebarNavItem(
                        icon = Icons.Outlined.WorkOutline,
                        label = "Jobs & Internships",
                        onClick = { onNavigateToTab("OPPORTUNITIES"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.Psychology,
                        label = "Skills & Courses",
                        onClick = { onNavigateToTab("SKILL_EXPLORER"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.TrendingUp,
                        label = "Career Intelligence",
                        onClick = { onNavigateToTab("CAREER_INTELLIGENCE"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.Description,
                        label = "Smart Resume Builder",
                        onClick = { onNavigateToTab("RESUME_BUILDER"); onCloseDrawer() }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // SECTION D: INTELLIGENCE & COPILOT
                    SidebarSectionTitle("INTELLIGENCE & COPILOT")
                    SidebarNavItem(
                        icon = Icons.Outlined.AutoAwesome,
                        label = "Mitra AI Copilot",
                        onClick = { onNavigateToTab("AI_COPILOT"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.Insights,
                        label = "Maharashtra Intelligence Hub",
                        onClick = { onNavigateToTab("INTELLIGENCE_EXPLORER"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.NotificationsActive,
                        label = "Deadlines & Alerts",
                        onClick = { onNavigateToTab("DEADLINES"); onCloseDrawer() }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // SECTION E: TRUST & SAFETY
                    SidebarSectionTitle("TRUST & SAFETY")
                    SidebarNavItem(
                        icon = Icons.Outlined.Shield,
                        label = "Safety & Verification Center",
                        onClick = { onNavigateToTab("SAFETY_CENTER"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.Lock,
                        label = "Privacy & Data Controls",
                        onClick = { onNavigateToTab("PRIVACY_CONTROL"); onCloseDrawer() }
                    )

                    // SECTION F: ADVANCED & ORGANIZATION ROLES (Accessible for Org/Admin or switched roles)
                    if (AppModeManager.activeAccountMode == AccountRoleMode.ORGANIZATION || AppModeManager.isDemoActive()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        SidebarSectionTitle("ORGANIZATION & PUBLISHER")
                        SidebarNavItem(
                            icon = Icons.Outlined.DashboardCustomize,
                            label = "Organization Workspace",
                            onClick = { onNavigateToTab("ORGANIZATION_WORKSPACE"); onCloseDrawer() }
                        )
                        SidebarNavItem(
                            icon = Icons.Outlined.Business,
                            label = "Verified Organizations",
                            onClick = { onNavigateToTab("ORGANIZATIONS"); onCloseDrawer() }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // SECTION G: SETTINGS & OPERATIONS
                    SidebarSectionTitle("SYSTEM & SETTINGS")
                    SidebarNavItem(
                        icon = Icons.Outlined.Palette,
                        label = "Appearance & Themes",
                        onClick = { onNavigateToTab("APPEARANCE"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.Info,
                        label = "About MSC & Creator",
                        onClick = { onNavigateToTab("ABOUT_MSC"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.NetworkCheck,
                        label = "Data Saver & Performance",
                        onClick = { onNavigateToTab("PERFORMANCE_SETTINGS"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.Tune,
                        label = "Notification Preferences",
                        onClick = { onNavigateToTab("NOTIFICATION_PREFERENCES"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.Hub,
                        label = "Data Network & Connectors",
                        onClick = { onNavigateToTab("DATA_NETWORK_HUB"); onCloseDrawer() }
                    )
                    SidebarNavItem(
                        icon = Icons.Outlined.HealthAndSafety,
                        label = "Platform Health Center",
                        onClick = { onNavigateToTab("PLATFORM_HEALTH"); onCloseDrawer() }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Mitra AI Floating Action in Sidebar
                    Button(
                        onClick = {
                            onCloseDrawer()
                            onOpenMitraAi()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sidebar_mitra_ai_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = "Mitra AI",
                                tint = AccentSaffron,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Ask Mitra AI Assistant",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Footer Quality & Versioning
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(VerifiedGreen, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "MSC v2.0 • Phase 20 Production Showcase",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    ) {
        content()
    }
}

@Composable
private fun SidebarSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            fontSize = 10.sp
        ),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun SidebarNavItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
