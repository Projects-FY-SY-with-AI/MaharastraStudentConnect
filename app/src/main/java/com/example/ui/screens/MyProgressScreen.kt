package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.data.models.*
import com.example.data.repository.StudentIntelligenceRepository
import com.example.ui.components.IntelligenceDataTransparencySheet
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyProgressScreen(
    studentProfile: StudentProfile,
    careerProfile: StudentCareerProfile,
    studentSkills: List<StudentSkillItem>,
    journeys: List<StudentApplicationJourney>,
    resumes: List<ResumeProfile>,
    onBackClick: () -> Unit,
    intelligenceRepo: StudentIntelligenceRepository = remember { StudentIntelligenceRepository() },
    modifier: Modifier = Modifier
) {
    var showTransparencySheet by remember { mutableStateOf(false) }

    val scorecard = remember(studentProfile, careerProfile, studentSkills, journeys, resumes) {
        intelligenceRepo.getStudentScorecard(
            studentProfile = studentProfile,
            careerProfile = careerProfile,
            studentSkills = studentSkills,
            journeys = journeys,
            resumes = resumes
        )
    }

    val auditInfo = remember {
        intelligenceRepo.intelligenceEngine.createDataTransparencyInfo(
            "Personal Student Intelligence Scorecard",
            120
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Readiness Scorecard", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextWhite)
                        Text("Multi-Dimensional Student Intelligence", fontSize = 12.sp, color = SaffronPrimary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                },
                actions = {
                    IconButton(onClick = { showTransparencySheet = true }) {
                        Icon(Icons.Outlined.VerifiedUser, contentDescription = "Audit Details", tint = SaffronPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SophisticatedDarkNavBg)
            )
        },
        containerColor = SophisticatedDarkNavBg
    ) { paddingValues ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = modifier
                .padding(paddingValues)
                .fillMaxSize()
                .testTag("my_progress_screen")
        ) {
            // Main Readiness Scorecard Hero
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("OVERALL CAREER READINESS", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text("${scorecard.overallReadinessScore}%", fontWeight = FontWeight.ExtraBold, fontSize = 42.sp, color = TextWhite)

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(AccentGreen.copy(alpha = 0.2f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(scorecard.overallStatus.label, color = AccentGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Text(
                            text = scorecard.headline,
                            fontSize = 13.sp,
                            color = LightGrayText,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Top Next Actions
            if (scorecard.topNextActions.isNotEmpty()) {
                item {
                    Text("PRIORITY IMPROVEMENT ACTIONS", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                items(scorecard.topNextActions) { action ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.ArrowForward, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(action, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // 7 Dimensions Breakdown
            item {
                Text("EVALUATED DIMENSIONS (7 PILLARS)", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            items(scorecard.dimensions) { dim ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(dim.dimension.label, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("${dim.scorePercentage}%", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }

                        LinearProgressIndicator(
                            progress = { dim.scorePercentage / 100f },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = SaffronPrimary,
                            trackColor = Color.DarkGray
                        )

                        Text(dim.summary, color = TextWhite, fontSize = 12.sp)

                        Text("Why it matters: ${dim.whyItMatters}", color = LightGrayText, fontSize = 11.sp, lineHeight = 15.sp)

                        if (dim.improvementActions.isNotEmpty()) {
                            Text("Action: ${dim.improvementActions.first()}", color = AccentGreen, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }

    if (showTransparencySheet) {
        IntelligenceDataTransparencySheet(
            auditInfo = auditInfo,
            onDismiss = { showTransparencySheet = false }
        )
    }
}
