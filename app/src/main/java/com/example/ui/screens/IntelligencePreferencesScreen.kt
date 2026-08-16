package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.StudentIntelligencePreferences
import com.example.data.repository.StudentIntelligenceRepository
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntelligencePreferencesScreen(
    repository: StudentIntelligenceRepository = remember { StudentIntelligenceRepository() },
    onNavigateBack: () -> Unit
) {
    val initialPrefs by repository.preferences.collectAsState()
    var careerInsights by remember { mutableStateOf(initialPrefs.enableCareerInsights) }
    var marketTrends by remember { mutableStateOf(initialPrefs.enableMarketTrends) }
    var districtIntel by remember { mutableStateOf(initialPrefs.enableDistrictIntelligence) }
    var skillRecs by remember { mutableStateOf(initialPrefs.enablePersonalizedSkillRecommendations) }
    var trendAlerts by remember { mutableStateOf(initialPrefs.enableOpportunityTrendAlerts) }
    var anonymousContribution by remember { mutableStateOf(initialPrefs.enableAnonymousAggregateContribution) }

    var showSaveToast by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Intelligence & Privacy", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Personalization & Analytics Controls", color = SaffronPrimary, fontSize = 12.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SophisticatedDarkNavBg)
            )
        },
        containerColor = SophisticatedDarkNavBg,
        modifier = Modifier.testTag("intelligence_preferences_screen")
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Security, contentDescription = null, tint = AccentGreen, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Your personal intelligence stays 100% on your device. Only privacy-suppressed non-identifiable counts contribute to ecosystem analytics.",
                            color = TextWhite,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            item {
                Text("PERSONAL INTELLIGENCE ENGINE", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        IntelligencePreferenceToggle(
                            title = "Personal Career Readiness Scorecard",
                            subtitle = "Compute multi-dimensional readiness across skills, resumes and applications",
                            icon = Icons.Outlined.Assessment,
                            checked = careerInsights,
                            onCheckedChange = { careerInsights = it }
                        )
                        Divider(color = Color.DarkGray.copy(alpha = 0.4f))
                        IntelligencePreferenceToggle(
                            title = "Personalized Skill Gap Recommendations",
                            subtitle = "Suggest high-demand missing skills mapped against target job roles",
                            icon = Icons.Outlined.Psychology,
                            checked = skillRecs,
                            onCheckedChange = { skillRecs = it }
                        )
                        Divider(color = Color.DarkGray.copy(alpha = 0.4f))
                        IntelligencePreferenceToggle(
                            title = "Opportunity Trend Alerts",
                            subtitle = "Notify when verified postings matching your skills surge in your district",
                            icon = Icons.Outlined.NotificationsActive,
                            checked = trendAlerts,
                            onCheckedChange = { trendAlerts = it }
                        )
                    }
                }
            }

            item {
                Text("ECOSYSTEM & DISTRICT TELEMETRY", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        IntelligencePreferenceToggle(
                            title = "District Opportunity Telemetry",
                            subtitle = "Display district-specific internship counts and hiring industry breakdown",
                            icon = Icons.Outlined.LocationOn,
                            checked = districtIntel,
                            onCheckedChange = { districtIntel = it }
                        )
                        Divider(color = Color.DarkGray.copy(alpha = 0.4f))
                        IntelligencePreferenceToggle(
                            title = "Live Market Trends & Timelines",
                            subtitle = "Access 6-month historical hiring trajectories and conservative forecasts",
                            icon = Icons.Outlined.TrendingUp,
                            checked = marketTrends,
                            onCheckedChange = { marketTrends = it }
                        )
                    }
                }
            }

            item {
                Text("ANONYMOUS AGGREGATE CONTRIBUTION", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        IntelligencePreferenceToggle(
                            title = "Contribute Anonymous Aggregates",
                            subtitle = "Contribute generalized degree and skill cluster tags to help colleges adjust curricula. Zero personal identifiers are ever sent.",
                            icon = Icons.Outlined.PieChart,
                            checked = anonymousContribution,
                            onCheckedChange = { anonymousContribution = it }
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val updated = StudentIntelligencePreferences(
                            enableCareerInsights = careerInsights,
                            enableMarketTrends = marketTrends,
                            enableDistrictIntelligence = districtIntel,
                            enablePersonalizedSkillRecommendations = skillRecs,
                            enableOpportunityTrendAlerts = trendAlerts,
                            enableAnonymousAggregateContribution = anonymousContribution
                        )
                        repository.updatePreferences(updated)
                        showSaveToast = true
                        onNavigateBack()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Intelligence Preferences", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun IntelligencePreferenceToggle(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, color = LightGrayText, fontSize = 11.sp, lineHeight = 15.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = SaffronPrimary,
                uncheckedThumbColor = LightGrayText,
                uncheckedTrackColor = DarkSurfaceColor
            )
        )
    }
}
