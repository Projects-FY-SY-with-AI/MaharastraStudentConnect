package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.data.models.JobDiscoveryService
import com.example.data.models.RealWorldJob
import com.example.data.models.StudentOpportunityPreferences
import com.example.data.repository.StudentRepository
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpportunitiesScreen(
    onNavigateToPreferences: () -> Unit,
    onNavigateToSearch: () -> Unit
) {
    var selectedTypeFilter by remember { mutableStateOf("All") }

    val studentProfile = remember { StudentRepository().getStudentProfile() }
    val jobService = remember { JobDiscoveryService() }
    val preferences = remember { StudentOpportunityPreferences() }

    val jobs = remember { jobService.getJobs(preferences, studentProfile.district) }

    val filterTypes = listOf("All", "🎯 Internships", "💻 Part-Time", "📚 Earn & Learn", "🏠 Remote Work")

    val filteredJobs = remember(selectedTypeFilter) {
        when (selectedTypeFilter) {
            "🎯 Internships" -> jobs.filter { it.jobType == "Internship" }
            "💻 Part-Time" -> jobs.filter { it.jobType == "Part-time" }
            "📚 Earn & Learn" -> jobs.filter { it.jobType == "Earn & Learn" }
            "🏠 Remote Work" -> jobs.filter { it.workMode == "Remote" }
            else -> jobs
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize().testTag("opportunities_screen"),
        color = SophisticatedDarkNavBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Top Preference Status Bar
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToPreferences() }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(EmeraldGreen.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Preferences", tint = EmeraldGreen)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text("Open to Opportunities Settings", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Scope: ${preferences.jobPreferences.preferredLocationScope} • Min Stipend: ₹${preferences.jobPreferences.minimumStipendMonthly}/Mo", color = LightGrayText, fontSize = 11.sp)
                    }

                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = LightGrayText)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filterTypes) { type ->
                    FilterChip(
                        selected = selectedTypeFilter == type,
                        onClick = { selectedTypeFilter = type },
                        label = { Text(type, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronPrimary,
                            selectedLabelColor = Color.Black
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("${filteredJobs.size} Actionable Real-World Opportunities", color = LightGrayText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredJobs) { job ->
                    RealWorldJobCard(job = job)
                }
            }
        }
    }
}

@Composable
fun RealWorldJobCard(job: RealWorldJob) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SaffronPrimary.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(job.jobType.uppercase(), color = SaffronPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(job.workMode, color = LightGrayText, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }

                Text("VERIFIED SOURCE", color = EmeraldGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(job.title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(job.organization, color = SaffronPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)

            Spacer(modifier = Modifier.height(6.dp))
            Text(job.description, color = TextWhite.copy(alpha = 0.8f), fontSize = 12.sp)

            Spacer(modifier = Modifier.height(8.dp))

            // Required Skills
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(job.requiredSkills) { skill ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(DarkBorderColor)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(skill, color = TextWhite, fontSize = 10.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(job.stipendOrSalary, color = EmeraldGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                Button(
                    onClick = { /* Apply action */ },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text("Apply Direct", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
