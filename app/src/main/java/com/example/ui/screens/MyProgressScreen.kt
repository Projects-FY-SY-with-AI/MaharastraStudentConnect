package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.*
import com.example.services.career.CareerReadinessEngine
import com.example.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyProgressScreen(
    studentProfile: StudentProfile,
    careerProfile: StudentCareerProfile,
    studentSkills: List<StudentSkillItem>,
    journeys: List<StudentApplicationJourney>,
    resumes: List<ResumeProfile>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val readinessEngine = remember { CareerReadinessEngine() }
    val result = remember(studentProfile, careerProfile, studentSkills, journeys, resumes) {
        readinessEngine.calculateCareerReadiness(studentProfile, careerProfile, studentSkills, journeys, resumes)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Personal Progress Dashboard", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .testTag("my_progress_screen")
        ) {
            // Main Readiness Score Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryBlue.copy(alpha = 0.15f))
                ) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Personal Career Readiness Indicator", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("${result.scorePercentage}%", fontWeight = FontWeight.ExtraBold, fontSize = 36.sp, color = PrimaryBlue)
                        Text(result.ratingLabel, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PrimaryBlue)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "This indicator reflects your profile completeness, skill growth, resume readiness, and application tracking activity.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Breakdown
            item {
                Text("Readiness Breakdown", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            item {
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Profile Completeness", fontSize = 13.sp)
                            Text("${result.profileCompletenessScore} / 25", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Skills Taxonomy Growth (${studentSkills.size} skills)", fontSize = 13.sp)
                            Text("${result.skillsScore} / 25", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Resume & Project Portfolios (${resumes.size} resumes)", fontSize = 13.sp)
                            Text("${result.experienceAndProjectScore} / 25", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Application Journey Activity (${journeys.size} tracked)", fontSize = 13.sp)
                            Text("${result.applicationActivityScore} / 25", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            // How to Improve
            item {
                Text("Actionable Steps to Improve", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            items(result.actionableImprovementTips) { tip ->
                Card(shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Default.TrendingUp, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(tip, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}
