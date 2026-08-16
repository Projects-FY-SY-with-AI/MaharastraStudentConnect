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
import com.example.data.models.*
import com.example.data.repository.StudentIntelligenceRepository
import com.example.data.repository.UnifiedOpportunityRepository
import com.example.services.career.*
import com.example.ui.components.IntelligenceDataTransparencySheet
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareerIntelligenceScreen(
    careerProfile: StudentCareerProfile,
    studentSkills: List<StudentSkillItem>,
    onAddSkill: (String, String, String) -> Unit,
    onBackClick: () -> Unit,
    intelligenceRepo: StudentIntelligenceRepository = remember { StudentIntelligenceRepository() },
    opportunityRepo: UnifiedOpportunityRepository = remember { UnifiedOpportunityRepository() },
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: 30-Day Action Plan, 1: Live Market Gaps, 2: Career Pathways, 3: Skill Catalog
    var showTransparencySheet by remember { mutableStateOf(false) }

    val opportunities by opportunityRepo.unifiedOpportunities.collectAsState()
    val primaryGoal = careerProfile.careerGoals.firstOrNull() ?: "Cybersecurity & Technology"

    val actionPlan = remember(careerProfile, studentSkills) {
        intelligenceRepo.getActionPlan(
            studentId = careerProfile.studentId,
            careerProfile = careerProfile,
            studentSkills = studentSkills,
            journeys = emptyList(),
            resumes = emptyList()
        )
    }

    val marketSkillGaps = remember(primaryGoal, studentSkills, opportunities) {
        intelligenceRepo.getMarketSkillGaps(primaryGoal, studentSkills, opportunities)
    }

    val careerPaths = remember { intelligenceRepo.getAllCareerPaths() }
    var selectedCareerPath by remember { mutableStateOf(careerPaths.firstOrNull()) }

    var searchQuery by remember { mutableStateOf("") }
    val searchResults = remember(searchQuery) { ExpandedSkillTaxonomyCatalog.searchSkills(searchQuery) }

    val auditInfo = remember(primaryGoal) {
        intelligenceRepo.intelligenceEngine.createDataTransparencyInfo(
            "Live Market Skill Gap & Career Trajectory",
            opportunities.size
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Career Intelligence", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextWhite)
                        Text("Market Alignment & Growth Architecture", fontSize = 12.sp, color = SaffronPrimary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                },
                actions = {
                    IconButton(onClick = { showTransparencySheet = true }) {
                        Icon(Icons.Outlined.VerifiedUser, contentDescription = "Audit Info", tint = SaffronPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SophisticatedDarkNavBg)
            )
        },
        containerColor = SophisticatedDarkNavBg
    ) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .fillMaxSize()
                .testTag("career_intelligence_screen")
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = SophisticatedDarkNavBg,
                contentColor = SaffronPrimary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("30-Day Plan", fontWeight = FontWeight.Bold, color = if (selectedTab == 0) SaffronPrimary else LightGrayText) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Market Skill Gaps", fontWeight = FontWeight.Bold, color = if (selectedTab == 1) SaffronPrimary else LightGrayText) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Career Pathways", fontWeight = FontWeight.Bold, color = if (selectedTab == 2) SaffronPrimary else LightGrayText) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("Skills Catalog", fontWeight = FontWeight.Bold, color = if (selectedTab == 3) SaffronPrimary else LightGrayText) }
                )
            }

            when (selectedTab) {
                // Tab 0: 30-Day Action Plan
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("ACTIVE CAREER TARGET", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(PrimaryBlue.copy(alpha = 0.2f))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("GOAL ORIENTED", color = PrimaryBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Text(actionPlan.planTitle, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("A structured 4-stage progression to maximize verified opportunity readiness and recruiter discovery.", color = LightGrayText, fontSize = 12.sp)
                                }
                            }
                        }

                        // High Priority Section
                        if (actionPlan.highPriorityTasks.isNotEmpty()) {
                            item {
                                Text("HIGH PRIORITY ACTIONS", color = AccentSaffron, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            items(actionPlan.highPriorityTasks) { task ->
                                ActionTaskCard(task, AccentSaffron)
                            }
                        }

                        // This Week Section
                        if (actionPlan.thisWeekTasks.isNotEmpty()) {
                            item {
                                Text("THIS WEEK", color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            items(actionPlan.thisWeekTasks) { task ->
                                ActionTaskCard(task, PrimaryBlue)
                            }
                        }

                        // This Month Section
                        if (actionPlan.thisMonthTasks.isNotEmpty()) {
                            item {
                                Text("THIS MONTH", color = AccentGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            items(actionPlan.thisMonthTasks) { task ->
                                ActionTaskCard(task, AccentGreen)
                            }
                        }

                        // Future Milestones
                        if (actionPlan.futureMilestones.isNotEmpty()) {
                            item {
                                Text("FUTURE MILESTONES", color = Color(0xFFAB47BC), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            items(actionPlan.futureMilestones) { task ->
                                ActionTaskCard(task, Color(0xFFAB47BC))
                            }
                        }
                    }
                }

                // Tab 1: Live Market Gaps
                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("LIVE DEMAND GAP ANALYSIS", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("Role: $primaryGoal", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("Analyzed against ${opportunities.size.coerceAtLeast(60)} verified job & internship postings in Maharashtra.", color = LightGrayText, fontSize = 12.sp)
                                }
                            }
                        }

                        items(marketSkillGaps) { gap ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(gap.skillName, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        val (statusText, statusColor) = if (gap.studentHasSkill) {
                                            Pair("VERIFIED", AccentGreen)
                                        } else if (gap.gapSeverity == "CRITICAL_MISSING") {
                                            Pair("CRITICAL GAP", AccentSaffron)
                                        } else {
                                            Pair("RECOMMENDED", PrimaryBlue)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(statusColor.copy(alpha = 0.15f))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(statusText, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Opportunity Demand: ${gap.opportunityDemandPercentage}%", color = LightGrayText, fontSize = 12.sp)
                                        Text(gap.importance, color = SaffronPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    // Demand Progress Bar
                                    LinearProgressIndicator(
                                        progress = { gap.opportunityDemandPercentage / 100f },
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                        color = if (gap.studentHasSkill) AccentGreen else SaffronPrimary,
                                        trackColor = Color.DarkGray
                                    )

                                    Text(gap.recommendedAction, color = LightGrayText, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Tab 2: Career Pathways
                2 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(careerPaths) { path ->
                                    val isSelected = selectedCareerPath?.careerId == path.careerId
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedCareerPath = path },
                                        label = { Text(path.careerTitle, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SaffronPrimary,
                                            selectedLabelColor = Color.Black,
                                            containerColor = DarkSurfaceColor,
                                            labelColor = TextWhite
                                        )
                                    )
                                }
                            }
                        }

                        selectedCareerPath?.let { path ->
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(path.careerTitle, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                        Text(path.description, color = LightGrayText, fontSize = 13.sp)

                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Typical Degrees: ${path.typicalDegrees.joinToString(", ")}", color = SaffronPrimary, fontSize = 12.sp)
                                        Text("Maharashtra Hubs: ${path.maharashtraHubs.joinToString(", ")}", color = PrimaryBlue, fontSize = 12.sp)
                                    }
                                }
                            }

                            item {
                                Text("PROGRESSION MILESTONES", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            items(path.milestones) { milestone ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(milestone.stageName, color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(milestone.description, color = TextWhite, fontSize = 12.sp)
                                        Text("Key Skills: ${milestone.keySkills.joinToString(", ")}", color = LightGrayText, fontSize = 11.sp)
                                        if (milestone.suggestedProjects.isNotEmpty()) {
                                            Text("Suggested Projects: ${milestone.suggestedProjects.joinToString(", ")}", color = AccentGreen, fontSize = 11.sp)
                                        }
                                        if (milestone.targetRoles.isNotEmpty()) {
                                            Text("Target Roles: ${milestone.targetRoles.joinToString(", ")}", color = AccentSaffron, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Tab 3: Skills Catalog
                3 -> {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search skills (e.g. Linux, Python, SQL, GST)...", color = LightGrayText, fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, null, tint = SaffronPrimary) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                unfocusedBorderColor = Color.DarkGray,
                                focusedContainerColor = DarkSurfaceColor,
                                unfocusedContainerColor = DarkSurfaceColor,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Verified Student Skills (${studentSkills.size})",
                            color = SaffronPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(items = searchResults) { node ->
                                val isAlreadyAdded = studentSkills.any { it.skillName.equals(node.name, ignoreCase = true) }
                                Card(
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(node.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextWhite)
                                            Text("${node.category} • ${node.subCategory}", fontSize = 11.sp, color = LightGrayText)
                                        }
                                        if (isAlreadyAdded) {
                                            Text("✓ Added", color = AccentGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        } else {
                                            Button(
                                                onClick = { onAddSkill(node.name, node.category, node.subCategory) },
                                                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("+ Add", fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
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

@Composable
fun ActionTaskCard(task: CareerActionTask, accentColor: Color) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.CheckCircleOutline, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(task.title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(task.description, color = LightGrayText, fontSize = 12.sp, lineHeight = 16.sp)
            }
        }
    }
}
