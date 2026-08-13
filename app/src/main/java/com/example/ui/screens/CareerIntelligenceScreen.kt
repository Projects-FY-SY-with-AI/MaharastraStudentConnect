package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.*
import com.example.services.career.*
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareerIntelligenceScreen(
    careerProfile: StudentCareerProfile,
    studentSkills: List<StudentSkillItem>,
    onAddSkill: (String, String, String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Skill Taxonomy, 1: Gap Analysis, 2: Roadmap, 3: Learning

    val skillGapAnalyzer = remember { SkillGapAnalyzer() }
    val roadmapEngine = remember { CareerRoadmapEngine() }
    val learningEngine = remember { LearningRecommendationEngine() }

    val primaryRole = careerProfile.targetRoles.firstOrNull() ?: "Cybersecurity Analyst"
    val gapResult = remember(primaryRole, studentSkills) {
        skillGapAnalyzer.analyzeSkillGaps(primaryRole, studentSkills)
    }
    val roadmapSteps = remember(careerProfile, studentSkills) {
        roadmapEngine.generateRoadmap(careerProfile, studentSkills)
    }
    val learningRecs = remember(careerProfile, studentSkills, gapResult) {
        learningEngine.generateRecommendations(careerProfile, studentSkills, gapResult.recommendedSkillGaps)
    }

    var searchQuery by remember { mutableStateOf("") }
    val searchResults = remember(searchQuery) { ExpandedSkillTaxonomyCatalog.searchSkills(searchQuery) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Career Intelligence System", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .testTag("career_intelligence_screen")
        ) {
            ScrollableTabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Skill Taxonomy", fontWeight = FontWeight.Bold) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Skill Gap Analysis", fontWeight = FontWeight.Bold) })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Career Roadmap", fontWeight = FontWeight.Bold) })
                Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Learning Recs", fontWeight = FontWeight.Bold) })
            }

            when (selectedTab) {
                0 -> {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search skills (e.g., Linux, AWS, SQL)...") },
                            leadingIcon = { Icon(Icons.Default.Search, null) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "My Verified Skills (${studentSkills.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(items = searchResults) { node ->
                                Card(
                                    shape = RoundedCornerShape(8.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(node.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("${node.category} • ${node.subCategory}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Button(
                                            onClick = { onAddSkill(node.name, node.category, node.subCategory) },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                        ) {
                                            Text("+ Add", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            Text("Target Role: $primaryRole", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryBlue)
                        }
                        item {
                            Text("Your Strengths:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        items(items = gapResult.studentStrengths) { strength ->
                            Surface(shape = RoundedCornerShape(8.dp), color = PrimaryBlue.copy(alpha = 0.15f), modifier = Modifier.fillMaxWidth()) {
                                Text("✓ $strength", modifier = Modifier.padding(10.dp), fontWeight = FontWeight.SemiBold, color = PrimaryBlue)
                            }
                        }
                        item {
                            Text("Recommended Improvement Gaps:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        items(items = gapResult.recommendedSkillGaps) { gap ->
                            Surface(shape = RoundedCornerShape(8.dp), color = AccentSaffron.copy(alpha = 0.15f), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("⚠ $gap", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(gapResult.rationaleMap[gap] ?: "", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
                2 -> {
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(items = roadmapSteps, key = { it.stepNumber }) { step ->
                            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("STEP ${step.stepNumber}: ${step.title}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PrimaryBlue)
                                    Text(step.subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Skills to build: ${step.skillsToBuild.joinToString(", ")}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
                3 -> {
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(items = learningRecs, key = { it.id }) { rec ->
                            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(rec.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("${rec.provider} • ${rec.estimatedHours}", fontSize = 12.sp, color = PrimaryBlue)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("WHY THIS IS RECOMMENDED:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentSaffron)
                                    Text(rec.recommendationRationale, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
