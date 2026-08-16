package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.College
import com.example.data.models.MaharashtraLocationService
import com.example.data.models.ShortlistPriority
import com.example.data.models.StudentProfile
import com.example.services.college.CollegeMatchEngine
import com.example.services.college.CollegeRecommendationEngine
import com.example.ui.components.WhyThisCollegeSheet
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollegeExplorerScreen(
    colleges: List<College>,
    savedCollegeIds: Set<String>,
    studentProfile: StudentProfile = StudentProfile(),
    onToggleSave: (String) -> Unit,
    onSelectCollege: (College) -> Unit,
    onOpenCompare: (List<College>) -> Unit
) {
    var selectedSegment by remember { mutableStateOf(0) }
    val segments = listOf("Explore All", "AI Matches", "My Shortlist (${savedCollegeIds.size})")

    var searchQuery by remember { mutableStateOf("") }
    var selectedDistrict by remember { mutableStateOf("All Districts") }
    var selectedType by remember { mutableStateOf("All") }
    var requireHostel by remember { mutableStateOf(false) }
    var requireMahaDbt by remember { mutableStateOf(false) }
    var compareList by remember { mutableStateOf<List<College>>(emptyList()) }

    var selectedCollegeForWhySheet by remember { mutableStateOf<College?>(null) }

    val matchEngine = remember { CollegeMatchEngine() }
    val recommendationEngine = remember { CollegeRecommendationEngine() }

    val recommendations = remember(colleges, studentProfile) {
        recommendationEngine.getPersonalizedRecommendations(colleges, studentProfile)
    }

    val districtList = remember { listOf("All Districts") + MaharashtraLocationService.districts.map { it.name } }
    val collegeTypes = listOf("All", "Autonomous", "Government", "Private", "Aided")

    val filteredList = remember(searchQuery, selectedDistrict, selectedType, requireHostel, requireMahaDbt, colleges) {
        colleges.filter { c ->
            val matchesSearch = c.name.contains(searchQuery, ignoreCase = true) ||
                    c.location.contains(searchQuery, ignoreCase = true) ||
                    c.affiliation.contains(searchQuery, ignoreCase = true) ||
                    c.district.contains(searchQuery, ignoreCase = true)

            val matchesDistrict = if (selectedDistrict == "All Districts") true else c.district.equals(selectedDistrict, ignoreCase = true)
            val matchesType = if (selectedType == "All") true else c.collegeType.contains(selectedType, ignoreCase = true)
            val matchesHostel = if (!requireHostel) true else c.hostelAvailable
            val matchesMahaDbt = if (!requireMahaDbt) true else c.isScholarshipCompatible

            matchesSearch && matchesDistrict && matchesType && matchesHostel && matchesMahaDbt
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Top Segment Tab Bar
        TabRow(
            selectedTabIndex = selectedSegment,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = PrimaryBlue,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            segments.forEachIndexed { index, title ->
                Tab(
                    selected = selectedSegment == index,
                    onClick = { selectedSegment = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedSegment == index) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                )
            }
        }

        // Compare bar banner if any selected
        if (compareList.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PrimaryBlue.copy(alpha = 0.2f),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Comparing ${compareList.size}/3 Colleges",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    )
                    Row {
                        TextButton(onClick = { compareList = emptyList() }) { Text("Clear") }
                        Button(
                            onClick = { onOpenCompare(compareList) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            modifier = Modifier.testTag("open_compare_btn")
                        ) {
                            Text("Compare Now")
                        }
                    }
                }
            }
        }

        when (selectedSegment) {
            0 -> {
                // EXPLORE ALL TAB
                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search Pune & Maharashtra colleges...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("college_search_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // District filter chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(districtList) { dist ->
                        FilterChip(
                            selected = selectedDistrict == dist,
                            onClick = { selectedDistrict = dist },
                            label = { Text(dist) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryBlue)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Secondary filters (Type, Hostel, MahaDBT)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(collegeTypes) { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = requireHostel,
                            onClick = { requireHostel = !requireHostel },
                            label = { Text("🏠 Hostel Available") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = requireMahaDbt,
                            onClick = { requireMahaDbt = !requireMahaDbt },
                            label = { Text("🎓 MahaDBT Aided") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // College List
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredList, key = { it.id }) { col ->
                        val match = remember(col, studentProfile) { matchEngine.calculateMatch(col, studentProfile) }
                        CollegeCardItem(
                            college = col,
                            matchPercentage = match.matchPercentage,
                            isSaved = savedCollegeIds.contains(col.id),
                            isComparing = compareList.any { it.id == col.id },
                            onToggleSave = { onToggleSave(col.id) },
                            onWhyClick = { selectedCollegeForWhySheet = col },
                            onToggleCompare = {
                                compareList = if (compareList.any { c -> c.id == col.id }) {
                                    compareList.filter { c -> c.id != col.id }
                                } else {
                                    (compareList + col).take(3)
                                }
                            },
                            onClick = { onSelectCollege(col) }
                        )
                    }
                }
            }

            1 -> {
                // AI MATCHES TAB
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AccentSaffron.copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AccentSaffron.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AccentSaffron)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "AI-Matched for ${studentProfile.currentCourse}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = AccentSaffron)
                                    )
                                    Text(
                                        text = "Ranked based on your stream, district (${studentProfile.district}), and quota suitability.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    items(recommendations, key = { it.college.id }) { rec ->
                        CollegeRecommendationCard(
                            recommendation = rec,
                            isSaved = savedCollegeIds.contains(rec.college.id),
                            isComparing = compareList.any { it.id == rec.college.id },
                            onToggleSave = { onToggleSave(rec.college.id) },
                            onWhyClick = { selectedCollegeForWhySheet = rec.college },
                            onToggleCompare = {
                                compareList = if (compareList.any { c -> c.id == rec.college.id }) {
                                    compareList.filter { c -> c.id != rec.college.id }
                                } else {
                                    (compareList + rec.college).take(3)
                                }
                            },
                            onClick = { onSelectCollege(rec.college) }
                        )
                    }
                }
            }

            2 -> {
                // MY SHORTLIST TAB
                val shortlistedColleges = remember(savedCollegeIds, colleges) {
                    colleges.filter { savedCollegeIds.contains(it.id) }
                }

                if (shortlistedColleges.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Outlined.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No colleges shortlisted yet",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Save colleges from Explore or AI Matches to track checklists and admission notices.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "Target & Research List (${shortlistedColleges.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }

                        items(shortlistedColleges, key = { it.id }) { col ->
                            val match = remember(col, studentProfile) { matchEngine.calculateMatch(col, studentProfile) }
                            CollegeCardItem(
                                college = col,
                                matchPercentage = match.matchPercentage,
                                isSaved = true,
                                isComparing = compareList.any { it.id == col.id },
                                onToggleSave = { onToggleSave(col.id) },
                                onWhyClick = { selectedCollegeForWhySheet = col },
                                onToggleCompare = {
                                    compareList = if (compareList.any { c -> c.id == col.id }) {
                                        compareList.filter { c -> c.id != col.id }
                                    } else {
                                        (compareList + col).take(3)
                                    }
                                },
                                onClick = { onSelectCollege(col) }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedCollegeForWhySheet?.let { col ->
        WhyThisCollegeSheet(
            college = col,
            studentProfile = studentProfile,
            onDismiss = { selectedCollegeForWhySheet = null }
        )
    }
}

@Composable
private fun CollegeCardItem(
    college: College,
    matchPercentage: Int,
    isSaved: Boolean,
    isComparing: Boolean,
    onToggleSave: () -> Unit,
    onWhyClick: () -> Unit,
    onToggleCompare: () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PrimaryBlue.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = college.collegeType,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryBlue),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    if (matchPercentage >= 75) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AccentGreen.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "🎯 $matchPercentage% Match",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = AccentGreen),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onWhyClick) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = "Why this college",
                            tint = AccentSaffron
                        )
                    }
                    IconButton(onClick = onToggleCompare) {
                        Icon(
                            imageVector = if (isComparing) Icons.Default.CompareArrows else Icons.Outlined.CompareArrows,
                            contentDescription = "Compare",
                            tint = if (isComparing) AccentSaffron else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onToggleSave) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Save College",
                            tint = if (isSaved) AccentSaffron else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = college.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = "📍 ${college.location} • ${college.district} District",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "⭐ ${college.rating} • Grade ${college.naacGrade} NAAC",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = AccentSaffron)
                )
                Text(
                    text = "Fee: ${college.feeRange}",
                    style = MaterialTheme.typography.labelMedium.copy(color = AccentGreen)
                )
            }
        }
    }
}

@Composable
private fun CollegeRecommendationCard(
    recommendation: com.example.services.college.RecommendedCollegeItem,
    isSaved: Boolean,
    isComparing: Boolean,
    onToggleSave: () -> Unit,
    onWhyClick: () -> Unit,
    onToggleCompare: () -> Unit,
    onClick: () -> Unit
) {
    val col = recommendation.college
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.4f)),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AccentGreen.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "⭐ ${recommendation.matchScore}% Match Score",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = AccentGreen),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onWhyClick) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Why", tint = AccentSaffron)
                    }
                    IconButton(onClick = onToggleCompare) {
                        Icon(
                            imageVector = if (isComparing) Icons.Default.CompareArrows else Icons.Outlined.CompareArrows,
                            contentDescription = "Compare",
                            tint = if (isComparing) AccentSaffron else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onToggleSave) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Save",
                            tint = if (isSaved) AccentSaffron else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = col.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            Text(
                text = "📍 ${col.district} • ${col.affiliation}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "💡 ${recommendation.recommendationReason}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = AccentSaffron),
                    modifier = Modifier.padding(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "NAAC: ${col.naacGrade}",
                    style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Text(
                    text = "Fee: ${col.feeRange}",
                    style = MaterialTheme.typography.labelMedium.copy(color = AccentGreen, fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
