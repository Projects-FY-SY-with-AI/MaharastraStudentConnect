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
import com.example.data.models.ResumeOpportunityMatcher
import com.example.data.models.ResumeProfile
import com.example.data.models.StudentProfile
import com.example.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeBuilderScreen(
    resumes: List<ResumeProfile>,
    studentProfile: StudentProfile,
    onSaveResume: (ResumeProfile) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedResume by remember { mutableStateOf(resumes.firstOrNull() ?: ResumeProfile(
        studentId = studentProfile.studentId,
        fullName = studentProfile.name,
        email = studentProfile.email,
        phone = studentProfile.mobile,
        location = "${studentProfile.district}, Maharashtra",
        careerObjective = "Seeking a challenging entry-level opportunity in Software Development or Cybersecurity.",
        educationSummary = "${studentProfile.currentCourse} (${studentProfile.currentCollege})",
        selectedSkills = listOf("Linux Administration", "Python", "SQL"),
        projectsText = "1. Student Portal Android App - Kotlin & Jetpack Compose\n2. Network Traffic Analyzer - Python Scapy",
        certificationsText = "NPTEL Certificate in Computer Networks",
        experienceText = "Academic Projects & College Technical Club Coordinator"
    )) }

    val matcher = remember { ResumeOpportunityMatcher() }
    val targetingResult = remember(selectedResume) {
        matcher.matchResumeToOpportunity(selectedResume, "Junior Cybersecurity Analyst", "Linux, Python, SQL, Networking")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resume Builder & Targeting", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onSaveResume(selectedResume) }) {
                        Icon(Icons.Default.Save, contentDescription = "Save Resume", tint = PrimaryBlue)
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
                .testTag("resume_builder_screen")
        ) {
            // Resume Selector & Title
            item {
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Resume Profile Title", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        OutlinedTextField(
                            value = selectedResume.title,
                            onValueChange = { selectedResume = selectedResume.copy(title = it) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            }

            // Targeting Matcher Result Card
            item {
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = PrimaryBlue.copy(alpha = 0.15f))) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Resume Target Match", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PrimaryBlue)
                            Text("${targetingResult.matchPercentage}% Match", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = PrimaryBlue)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Target: ${targetingResult.opportunityTitle}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Strengths: ${targetingResult.relevantStrengths.joinToString(", ")}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Sections
            item {
                Text("Full Name & Contact", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedTextField(
                    value = selectedResume.fullName,
                    onValueChange = { selectedResume = selectedResume.copy(fullName = it) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text("Career Objective", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedTextField(
                    value = selectedResume.careerObjective,
                    onValueChange = { selectedResume = selectedResume.copy(careerObjective = it) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }

            item {
                Text("Academic Projects", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedTextField(
                    value = selectedResume.projectsText,
                    onValueChange = { selectedResume = selectedResume.copy(projectsText = it) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }

            item {
                Button(
                    onClick = { onSaveResume(selectedResume) },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Save Resume Profile", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
