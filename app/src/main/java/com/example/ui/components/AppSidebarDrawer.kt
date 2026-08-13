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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.StudentProfile
import com.example.services.mode.AppModeManager
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.VerifiedGreen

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
                    .width(310.dp)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                        .testTag("app_sidebar_drawer_content")
                ) {
                    // Header Student Identity Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = studentProfile.name.take(2).uppercase(),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = studentProfile.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "${studentProfile.currentCourse} • ${studentProfile.district}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Profile Strength badge
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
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
                                            text = "Verified Profile",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = VerifiedGreen
                                        )
                                    }
                                }

                                Text(
                                    text = "${studentProfile.category} Category",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mode Switcher Banner (Demo vs Real Mode)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (AppModeManager.isDemoActive()) AccentSaffron.copy(alpha = 0.15f) else PrimaryBlue.copy(alpha = 0.15f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                AppModeManager.toggleDemoRealMode()
                                onCloseDrawer()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (AppModeManager.isDemoActive()) Icons.Outlined.Preview else Icons.Default.VerifiedUser,
                                    contentDescription = "Mode",
                                    tint = if (AppModeManager.isDemoActive()) AccentSaffron else PrimaryBlue
                                )
                                Column {
                                    Text(
                                        text = AppModeManager.currentMode.displayTitle,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (AppModeManager.isDemoActive()) "Tap to switch to Real Mode" else "Tap to switch to Demo Mode",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(Icons.Default.Sync, contentDescription = "Switch", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "PLATFORM NAVIGATION",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Outlined.Home, contentDescription = null) },
                        label = { Text("Home Command Center") },
                        selected = false,
                        onClick = { onNavigateToTab("OVERVIEW"); onCloseDrawer() }
                    )
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null) },
                        label = { Text("For You Feed") },
                        selected = false,
                        onClick = { onNavigateToTab("FOR_YOU"); onCloseDrawer() }
                    )
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Outlined.Explore, contentDescription = null) },
                        label = { Text("Explore Discovery Hub") },
                        selected = false,
                        onClick = { onNavigateToTab("EXPLORE"); onCloseDrawer() }
                    )
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Outlined.WorkOutline, contentDescription = null) },
                        label = { Text("Jobs & Internships") },
                        selected = false,
                        onClick = { onNavigateToTab("OPPORTUNITIES"); onCloseDrawer() }
                    )
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Outlined.School, contentDescription = null) },
                        label = { Text("MahaDBT Scholarships") },
                        selected = false,
                        onClick = { onNavigateToTab("SCHOLARSHIPS"); onCloseDrawer() }
                    )
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Outlined.FolderSpecial, contentDescription = null) },
                        label = { Text("Secure Document Vault") },
                        selected = false,
                        onClick = { onNavigateToTab("MORE"); onCloseDrawer() }
                    )
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Outlined.Notifications, contentDescription = null) },
                        label = { Text("Deadlines & System Alerts") },
                        selected = false,
                        onClick = { onNavigateToTab("DEADLINES"); onCloseDrawer() }
                    )
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Outlined.Tune, contentDescription = null) },
                        label = { Text("Notification Preferences") },
                        selected = false,
                        onClick = { onNavigateToTab("NOTIFICATION_PREFERENCES"); onCloseDrawer() }
                    )

                    Spacer(modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.height(20.dp))

                    // Distinct Mitra AI Button in Sidebar
                    Button(
                        onClick = {
                            onCloseDrawer()
                            onOpenMitraAi()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryBlue,
                            contentColor = Color.White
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
                            Icon(Icons.Default.AutoAwesome, contentDescription = "Mitra AI", tint = AccentSaffron)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ask Mitra AI Assistant", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // System Data Quality Status Footer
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
                            text = "Phase 7 Sync Engine Active • Healthy",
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
