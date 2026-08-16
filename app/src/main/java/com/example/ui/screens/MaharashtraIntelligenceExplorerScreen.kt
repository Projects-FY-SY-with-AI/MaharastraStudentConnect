package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.example.ui.components.IntelligenceDataTransparencySheet
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaharashtraIntelligenceExplorerScreen(
    intelligenceRepo: StudentIntelligenceRepository = remember { StudentIntelligenceRepository() },
    opportunityRepo: UnifiedOpportunityRepository = remember { UnifiedOpportunityRepository() },
    onNavigateBack: () -> Unit
) {
    val opportunities by opportunityRepo.unifiedOpportunities.collectAsState()
    val districts = remember { intelligenceRepo.getAllDistricts() }
    var selectedDistrict by remember { mutableStateOf("Pune") }
    var searchQuery by remember { mutableStateOf("") }
    var showTransparencySheet by remember { mutableStateOf(false) }

    val filteredDistricts = remember(searchQuery, districts) {
        if (searchQuery.isBlank()) districts else districts.filter { it.contains(searchQuery, ignoreCase = true) }
    }

    val summary = remember(selectedDistrict, opportunities) {
        intelligenceRepo.getDistrictSummary(selectedDistrict, opportunities)
    }

    val trendingSkills = remember(opportunities) {
        intelligenceRepo.getTrendingSkills(opportunities)
    }

    val historicalTrend = remember(opportunities) {
        intelligenceRepo.getDomainHistoricalTrend("Technology & Cybersecurity", opportunities)
    }

    val forecast = remember(historicalTrend) {
        intelligenceRepo.getDomainForecast("Technology & Cybersecurity", historicalTrend)
    }

    val auditInfo = remember(selectedDistrict, summary) {
        intelligenceRepo.intelligenceEngine.createDataTransparencyInfo(
            "$selectedDistrict District Ecosystem Intelligence",
            summary.activeOpportunitiesCount,
            selectedDistrict
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Maharashtra Intelligence", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Ecosystem Trends & District Telemetry", color = SaffronPrimary, fontSize = 12.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                },
                actions = {
                    IconButton(onClick = { showTransparencySheet = true }) {
                        Icon(Icons.Outlined.VerifiedUser, contentDescription = "Transparency Audit", tint = SaffronPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SophisticatedDarkNavBg)
            )
        },
        containerColor = SophisticatedDarkNavBg,
        modifier = Modifier.testTag("maharashtra_intelligence_explorer_screen")
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // District Selector & Search
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search district (e.g. Pune, Mumbai, Nagpur)...", color = LightGrayText, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SaffronPrimary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = LightGrayText)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedContainerColor = DarkSurfaceColor,
                        unfocusedContainerColor = DarkSurfaceColor,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    singleLine = true
                )
            }

            // District Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(filteredDistricts) { dist ->
                        val isSelected = dist == selectedDistrict
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedDistrict = dist },
                            label = { Text(dist, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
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

            // District Summary Overview Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(selectedDistrict.uppercase(), color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Opportunity Overview", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(PrimaryBlue.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(summary.confidence.label, color = PrimaryBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Text(summary.trendSummary, color = LightGrayText, fontSize = 13.sp)

                        // 4-Stat Metric Grid
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DistrictStatBox("Total Active", "${summary.activeOpportunitiesCount}", PrimaryBlue, Modifier.weight(1f))
                            DistrictStatBox("Internships", "${summary.internshipsCount}", AccentGreen, Modifier.weight(1f))
                            DistrictStatBox("Jobs", "${summary.fullTimeJobsCount}", SaffronPrimary, Modifier.weight(1f))
                            DistrictStatBox("Scholarships", "${summary.activeScholarshipsCount}", Color(0xFFAB47BC), Modifier.weight(1f))
                        }
                    }
                }
            }

            // Top Demanded Skills in District
            item {
                Text("TOP IN-DEMAND SKILLS IN $selectedDistrict", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        summary.topDemandedSkills.forEachIndexed { index, skill ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${index + 1}.", color = LightGrayText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(skill, color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(AccentGreen.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                    Text("HIGH DEMAND", color = AccentGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (index < summary.topDemandedSkills.size - 1) {
                                Divider(color = Color.DarkGray.copy(alpha = 0.4f))
                            }
                        }
                    }
                }
            }

            // Top Hiring Industries
            item {
                Text("KEY HIRING SECTORS", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            items(summary.topHiringIndustries) { ind ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PrimaryBlue.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Domain, contentDescription = null, tint = PrimaryBlue)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ind.industryName, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Top roles: ${ind.topRoleProfiles.joinToString(", ")}", color = LightGrayText, fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${ind.activeListingsCount} listings", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("+${ind.growthPercentage}% growth", color = AccentGreen, fontSize = 10.sp)
                        }
                    }
                }
            }

            // Historical Market Timeline & Conservative Forecast
            item {
                Text("HISTORICAL TIMELINE & FORECAST", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Technology & Cybersecurity Hiring", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("+${historicalTrend.growthRatePercentage}% (6 Months)", color = AccentGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Text(historicalTrend.observationPeriod, color = LightGrayText, fontSize = 11.sp)

                        // Timeline mini bars
                        Row(
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            historicalTrend.dataPoints.forEach { pt ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .width(28.dp)
                                            .height((pt.activeOpportunityCount * 1.5f).dp.coerceIn(12.dp, 40.dp))
                                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                            .background(SaffronPrimary)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(pt.periodLabel.split(" ").first(), color = LightGrayText, fontSize = 9.sp)
                                }
                            }
                        }

                        Divider(color = Color.DarkGray.copy(alpha = 0.5f))

                        // Forecast box
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.AutoGraph, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Conservative Outlook (${forecast.forecastHorizon})", color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Text(forecast.forecastStatement, color = TextWhite, fontSize = 12.sp, lineHeight = 16.sp)
                            Text("Basis: ${forecast.historicalBasis}", color = LightGrayText, fontSize = 11.sp)
                        }
                    }
                }
            }

            // Data Transparency CTA
            item {
                OutlinedButton(
                    onClick = { showTransparencySheet = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SaffronPrimary)
                ) {
                    Icon(Icons.Outlined.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Inspect Data Sources & Privacy Guarantees", fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
fun DistrictStatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(label, color = LightGrayText, fontSize = 10.sp)
        }
    }
}
