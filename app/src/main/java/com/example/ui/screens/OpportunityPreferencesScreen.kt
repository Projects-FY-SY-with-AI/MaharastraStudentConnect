package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.models.StudentOpportunityPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpportunityPreferencesScreen(
    initialPreferences: StudentOpportunityPreferences = StudentOpportunityPreferences(),
    onSavePreferences: (StudentOpportunityPreferences) -> Unit = {},
    onNavigateBack: () -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val handleBack = onBack ?: onNavigateBack
    var preferences by remember { mutableStateOf(initialPreferences) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Opportunity & Job Preferences", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = handleBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            onSavePreferences(preferences)
                            handleBack()
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            Text("Discovery Toggles", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PreferenceSwitchRow("Open to Full-Time Jobs", "Show entry-level graduate jobs", preferences.openToJobs) {
                        preferences = preferences.copy(openToJobs = it)
                    }
                    HorizontalDivider()
                    PreferenceSwitchRow("Open to Internships", "Show paid summer and semester internships", preferences.openToInternships) {
                        preferences = preferences.copy(openToInternships = it)
                    }
                    HorizontalDivider()
                    PreferenceSwitchRow("Earn & Learn Schemes", "Show SPPU / College campus student assistance", preferences.openToEarnAndLearn) {
                        preferences = preferences.copy(openToEarnAndLearn = it)
                    }
                    HorizontalDivider()
                    PreferenceSwitchRow("Part-Time Work", "Show weekend and flexible part-time jobs", preferences.openToPartTimeWork) {
                        preferences = preferences.copy(openToPartTimeWork = it)
                    }
                    HorizontalDivider()
                    PreferenceSwitchRow("Remote Opportunities", "Include remote and virtual internships", preferences.openToRemoteOpportunities) {
                        preferences = preferences.copy(openToRemoteOpportunities = it)
                    }
                }
            }

            Text("Trust & Quality Filters", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PreferenceSwitchRow("Verified Sources Only", "Strictly show Direct Verified, Official Government & University sources", preferences.preferVerifiedSourcesOnly) {
                        preferences = preferences.copy(preferVerifiedSourcesOnly = it)
                    }
                    HorizontalDivider()
                    PreferenceSwitchRow("Private & NGO Scholarships", "Include vetted private foundation grants (e.g. Lila Poonawalla, Tata)", preferences.showPrivateNgoScholarships) {
                        preferences = preferences.copy(showPrivateNgoScholarships = it)
                    }
                    HorizontalDivider()
                    PreferenceSwitchRow("Opportunities Outside My District", "Show statewide positions in Pune, Mumbai, Nagpur", preferences.showOpportunitiesOutsideDistrict) {
                        preferences = preferences.copy(showOpportunitiesOutsideDistrict = it)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PreferenceSwitchRow(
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
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
            Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
