package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.NotificationFrequency
import com.example.data.models.StudentNotificationPreferences
import com.example.ui.components.NotificationPermissionCard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationPreferencesScreen(
    onBack: () -> Unit
) {
    var preferences by remember { mutableStateOf(StudentNotificationPreferences()) }

    var masterEnabled by remember { mutableStateOf(preferences.masterNotificationsEnabled) }
    var selectedFrequency by remember { mutableStateOf(preferences.frequency) }
    var quietHours by remember { mutableStateOf(preferences.quietHoursEnabled) }

    var schMatches by remember { mutableStateOf(preferences.scholarshipSettings.scholarshipMatches) }
    var schDeadlines by remember { mutableStateOf(preferences.scholarshipSettings.deadlineReminders) }
    var jobMatches by remember { mutableStateOf(preferences.jobSettings.newJobMatches) }
    var collegeNotices by remember { mutableStateOf(preferences.collegeSettings.collegeOfficialNotices) }
    var examNotices by remember { mutableStateOf(preferences.collegeSettings.examTimeTableNotices) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notification Preferences", fontWeight = FontWeight.Bold, color = TextWhite) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                },
                actions = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Save, contentDescription = "Save", tint = SaffronPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SophisticatedDarkNavBg)
            )
        },
        containerColor = SophisticatedDarkNavBg,
        modifier = Modifier.testTag("notification_preferences_screen")
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                NotificationPermissionCard()
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        PreferenceToggleRow("Allow Student Notifications", "Enable real-time push alerts and briefings", masterEnabled) { masterEnabled = it }
                    }
                }
            }

            if (masterEnabled) {
                item {
                    Text("🔔 NOTIFICATION FREQUENCY", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            NotificationFrequency.values().forEach { freq ->
                                val label = when (freq) {
                                    NotificationFrequency.IMMEDIATE -> "⚡ Immediate (Real-time updates)"
                                    NotificationFrequency.DAILY_SUMMARY -> "📅 Daily Evening Briefing (08:00 PM)"
                                    NotificationFrequency.WEEKLY_SUMMARY -> "📆 Weekly Digest (Sunday Morning)"
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedFrequency == freq,
                                        onClick = { selectedFrequency = freq },
                                        colors = RadioButtonDefaults.colors(selectedColor = SaffronPrimary)
                                    )
                                    Text(label, color = TextWhite, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }

                item {
                    Text("🎓 CATEGORY NOTIFICATION TOGGLES", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            PreferenceToggleRow("Scholarship Match Alerts", "Notify when a new scheme matches 80%+", schMatches) { schMatches = it }
                            Divider(color = DarkBorderColor, modifier = Modifier.padding(vertical = 8.dp))
                            PreferenceToggleRow("Scholarship Deadline Warnings", "3-day & 1-day reminders before closing", schDeadlines) { schDeadlines = it }
                            Divider(color = DarkBorderColor, modifier = Modifier.padding(vertical = 8.dp))
                            PreferenceToggleRow("New Job & Internship Matches", "Notify on verified company listings", jobMatches) { jobMatches = it }
                            Divider(color = DarkBorderColor, modifier = Modifier.padding(vertical = 8.dp))
                            PreferenceToggleRow("College & University Notices", "SPPU & department announcements", collegeNotices) { collegeNotices = it }
                            Divider(color = DarkBorderColor, modifier = Modifier.padding(vertical = 8.dp))
                            PreferenceToggleRow("Exam Timetable & Seat Allotment", "Urgent exam notices", examNotices) { examNotices = it }
                        }
                    }
                }

                item {
                    Text("🌙 QUIET HOURS", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            PreferenceToggleRow("Enable Quiet Hours (10:00 PM - 07:00 AM)", "Mute non-urgent alerts overnight", quietHours) { quietHours = it }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Save Notification Settings", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = TextMutedDark, fontSize = 12.sp, lineHeight = 16.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = SaffronPrimary,
                uncheckedThumbColor = TextMutedDark,
                uncheckedTrackColor = DarkBorderColor
            )
        )
    }
}
