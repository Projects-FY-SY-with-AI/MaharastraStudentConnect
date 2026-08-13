package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.StudentOpportunityPreferences
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpportunityPreferencesScreen(
    onBack: () -> Unit
) {
    var preferences by remember { mutableStateOf(StudentOpportunityPreferences()) }

    var openJobs by remember { mutableStateOf(preferences.openToJobs) }
    var openInternships by remember { mutableStateOf(preferences.openToInternships) }
    var openPartTime by remember { mutableStateOf(preferences.openToPartTimeWork) }
    var openEarnLearn by remember { mutableStateOf(preferences.openToEarnAndLearn) }
    var openRemote by remember { mutableStateOf(preferences.openToRemoteOpportunities) }
    var openLocal by remember { mutableStateOf(preferences.openToLocalOpportunities) }
    var openSkillPrograms by remember { mutableStateOf(preferences.openToSkillPrograms) }
    var openCompetitions by remember { mutableStateOf(preferences.openToCompetitions) }

    var preferredScope by remember { mutableStateOf(preferences.jobPreferences.preferredLocationScope) }
    var minStipend by remember { mutableStateOf(preferences.jobPreferences.minimumStipendMonthly.toFloat()) }
    var availability by remember { mutableStateOf(preferences.jobPreferences.availabilityStatus) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Opportunity Preferences", fontWeight = FontWeight.Bold, color = TextWhite) },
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
        modifier = Modifier.testTag("opportunity_preferences_screen")
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("🌟 OPEN TO OPPORTUNITIES TOGGLES", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        PreferenceToggleRow("Open to Full-Time Jobs", "Receive match alerts for full-time graduate jobs", openJobs) { openJobs = it }
                        Divider(color = DarkBorderColor, modifier = Modifier.padding(vertical = 8.dp))
                        PreferenceToggleRow("Open to Internships", "Receive internship listings matched to your course", openInternships) { openInternships = it }
                        Divider(color = DarkBorderColor, modifier = Modifier.padding(vertical = 8.dp))
                        PreferenceToggleRow("Open to Part-Time Work", "Short weekly shift & tutoring opportunities", openPartTime) { openPartTime = it }
                        Divider(color = DarkBorderColor, modifier = Modifier.padding(vertical = 8.dp))
                        PreferenceToggleRow("Open to Earn & Learn", "College department & lab support roles", openEarnLearn) { openEarnLearn = it }
                        Divider(color = DarkBorderColor, modifier = Modifier.padding(vertical = 8.dp))
                        PreferenceToggleRow("Open to Remote Work", "Virtual & work-from-home student positions", openRemote) { openRemote = it }
                        Divider(color = DarkBorderColor, modifier = Modifier.padding(vertical = 8.dp))
                        PreferenceToggleRow("Open to Local Opportunities", "Opportunities within your district", openLocal) { openLocal = it }
                        Divider(color = DarkBorderColor, modifier = Modifier.padding(vertical = 8.dp))
                        PreferenceToggleRow("Open to Skill Bootcamps", "Free certifications & technical workshops", openSkillPrograms) { openSkillPrograms = it }
                        Divider(color = DarkBorderColor, modifier = Modifier.padding(vertical = 8.dp))
                        PreferenceToggleRow("Open to Competitions & Hackathons", "State hackathons & student challenges", openCompetitions) { openCompetitions = it }
                    }
                }
            }

            item {
                Text("📍 LOCATION & WORK MODE PREFERENCES", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Preferred Location Scope", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(6.dp))

                        val scopes = listOf("My current district", "Maharashtra", "India", "Remote only")
                        scopes.forEach { scope ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = preferredScope == scope,
                                    onClick = { preferredScope = scope },
                                    colors = RadioButtonDefaults.colors(selectedColor = SaffronPrimary)
                                )
                                Text(scope, color = TextWhite, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            item {
                Text("💰 EXPECTED MONTHLY STIPEND", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Minimum Monthly Stipend: ₹${minStipend.toInt()}", color = EmeraldGreen, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Slider(
                            value = minStipend,
                            onValueChange = { minStipend = it },
                            valueRange = 0f..25000f,
                            steps = 25,
                            colors = SliderDefaults.colors(thumbColor = SaffronPrimary, activeTrackColor = SaffronPrimary)
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = androidx.compose.ui.graphics.Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Save Opportunity Preferences", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun PreferenceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, color = LightGrayText, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = SaffronPrimary, checkedTrackColor = SaffronPrimary.copy(alpha = 0.3f))
        )
    }
}
