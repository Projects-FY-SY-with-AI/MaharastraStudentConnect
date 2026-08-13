package com.example.ui.screens

import androidx.compose.animation.*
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
import com.example.data.models.OpportunityLifecycleState
import com.example.data.models.OpportunityType
import com.example.data.models.UnifiedOpportunity
import com.example.data.models.UnifiedPriorityLevel
import com.example.data.repository.OpportunitySortOption
import com.example.ui.components.*
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue
import com.example.ui.viewmodels.ActionCenterViewModel
import com.example.ui.viewmodels.ForYouViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForYouScreen(
    viewModel: ForYouViewModel = remember { ForYouViewModel() },
    actionCenterViewModel: ActionCenterViewModel = remember { ActionCenterViewModel() },
    onOpenMitraAi: () -> Unit = {}
) {
    val studentContext by viewModel.studentContext.collectAsState()
    val opportunities by viewModel.opportunities.collectAsState()
    val summaryStats by viewModel.summaryStats.collectAsState()
    val briefingText by viewModel.dailyBriefing.collectAsState()

    val selectedTypeFilter by viewModel.selectedTypeFilter.collectAsState()
    val selectedPriorityFilter by viewModel.selectedPriorityFilter.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()
    val onlySaved by viewModel.onlySaved.collectAsState()
    val onlyUrgent by viewModel.onlyUrgent.collectAsState()

    val selectedDetail by viewModel.selectedOpportunityDetail.collectAsState()
    val selectedExplanation by viewModel.selectedExplanation.collectAsState()
    val actionGroup by actionCenterViewModel.groupedActions.collectAsState()

    var showPreferences by remember { mutableStateOf(false) }
    var showActionCenter by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
    ) {
        // Top Greeting Header
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Good Evening, ${studentContext.name} 👋",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Here is what needs your attention today",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = { showPreferences = true },
                        modifier = Modifier.testTag("preferences_btn")
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Preferences", tint = PrimaryBlue)
                    }
                }
            }
        }

        // Intelligence Summary Banner Card (2x2 Grid)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = PrimaryBlue.copy(alpha = 0.12f)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("intelligence_summary_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "STUDENT INTELLIGENCE SUMMARY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = PrimaryBlue
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Metric 1: Urgent
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("🔴 URGENT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                Text("${summaryStats.urgentCount}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text("Needs Action", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        // Metric 2: High Matches
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("🎯 HIGH FIT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentGreen)
                                Text("${summaryStats.highMatchesCount}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text("90%+ Match", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Metric 3: Deadlines This Week
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("⏰ DEADLINES", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentSaffron)
                                Text("${summaryStats.deadlinesThisWeekCount}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text("This Week", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        // Metric 4: New Opportunities
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("✨ TOTAL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                Text("${summaryStats.newCount}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text("In Feed", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Daily Student Briefing Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                border = androidx.compose.foundation.BorderStroke(0.8.dp, PrimaryBlue.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AccentSaffron, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Today's Student Briefing", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        }

                        TextButton(onClick = onOpenMitraAi) {
                            Text("Ask Mitra AI", fontSize = 11.sp, color = PrimaryBlue, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = briefingText,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 18.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Action Center Section Trigger
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showActionCenter = !showActionCenter }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PlaylistAddCheck, contentDescription = null, tint = PrimaryBlue)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Student Action Center", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("Pending tasks, deadlines & profile boosts", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant))
                        }
                    }

                    Icon(if (showActionCenter) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = PrimaryBlue)
                }
            }
        }

        // Expanded Action Center Details
        if (showActionCenter) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("⚡ IMMEDIATE ACTION REQUIRED", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error))
                        Spacer(modifier = Modifier.height(6.dp))

                        actionGroup.immediateActions.forEach { item ->
                            ActionCenterCard(
                                opportunity = item,
                                onSelectDetail = { viewModel.selectOpportunityForDetail(item) },
                                onMarkCompleted = { viewModel.updateOpportunityState(item.id, OpportunityLifecycleState.COMPLETED) }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        if (actionGroup.profileImprovements.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("🎓 RECOMMENDED PROFILE IMPROVEMENTS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryBlue))
                            Spacer(modifier = Modifier.height(6.dp))

                            actionGroup.profileImprovements.forEach { tip ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                ) {
                                    Text(tip, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), modifier = Modifier.padding(10.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Search & Smart Filter Controls
        item {
            Column {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search scholarships, notices, internships...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("feed_search_input"),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Sort and Toggle Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = onlyUrgent,
                            onClick = { viewModel.toggleUrgentOnly() },
                            label = { Text("🔴 Urgent Only", fontSize = 11.sp) }
                        )

                        FilterChip(
                            selected = onlySaved,
                            onClick = { viewModel.toggleSavedOnly() },
                            label = { Text("🔖 Saved Only", fontSize = 11.sp) }
                        )
                    }

                    // Sort Dropdown Button
                    Box {
                        TextButton(onClick = { showSortMenu = true }) {
                            Icon(Icons.Default.Sort, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(getSortLabel(sortOption), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            OpportunitySortOption.values().forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(getSortLabel(option), fontSize = 12.sp) },
                                    onClick = {
                                        viewModel.setSortOption(option)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Type Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("feed_type_filter_chips")
                ) {
                    item {
                        FilterChip(
                            selected = selectedTypeFilter == null,
                            onClick = { viewModel.setTypeFilter(null) },
                            label = { Text("🔥 All Feed (${opportunities.size})", fontSize = 12.sp) }
                        )
                    }

                    items(OpportunityType.values()) { type ->
                        FilterChip(
                            selected = selectedTypeFilter == type,
                            onClick = { viewModel.setTypeFilter(if (selectedTypeFilter == type) null else type) },
                            label = { Text("${getTypeEmoji(type)} ${getTypeLabel(type)}", fontSize = 12.sp) }
                        )
                    }
                }
            }
        }

        // Feed Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selectedTypeFilter != null) "${getTypeLabel(selectedTypeFilter!!)}s For You" else "BEST MATCHES FOR YOU",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "${opportunities.size} Items",
                    style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
        }

        // Empty Feed State
        if (opportunities.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.TaskAlt, contentDescription = null, tint = AccentGreen, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("You're all caught up! 🎉", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("No matching opportunities found for your current filter criteria.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = {
                            viewModel.setTypeFilter(null)
                            viewModel.setSearchQuery("")
                        }) {
                            Text("Reset Filters")
                        }
                    }
                }
            }
        }

        // Unified Opportunities List
        items(opportunities, key = { it.id }) { opp ->
            UnifiedOpportunityCard(
                opportunity = opp,
                onSelectDetail = { viewModel.selectOpportunityForDetail(opp) },
                onSelectWhyRecommended = { viewModel.selectOpportunityForExplanation(opp) },
                onToggleSave = {
                    val newState = if (opp.lifecycleState == OpportunityLifecycleState.SAVED) OpportunityLifecycleState.DISCOVERED else OpportunityLifecycleState.SAVED
                    viewModel.updateOpportunityState(opp.id, newState)
                }
            )
        }
    }

    // Detail Dialog
    selectedDetail?.let { detail ->
        UnifiedOpportunityDetailDialog(
            opportunity = detail,
            onLifecycleChanged = { newState -> viewModel.updateOpportunityState(detail.id, newState) },
            onDismiss = { viewModel.selectOpportunityForDetail(null) }
        )
    }

    // Explanation Bottom Sheet
    selectedExplanation?.let { explanation ->
        WhyRecommendedBottomSheet(
            explanation = explanation,
            onDismiss = { viewModel.dismissExplanation() },
            onOpenPreferences = {
                viewModel.dismissExplanation()
                showPreferences = true
            }
        )
    }

    // Preferences Dialog
    if (showPreferences) {
        RecommendationPreferencesDialog(
            preferenceSignals = studentContext.preferenceSignals,
            onResetPreferences = { viewModel.resetPreferences() },
            onDismiss = { showPreferences = false }
        )
    }
}

fun getSortLabel(option: OpportunitySortOption): String {
    return when (option) {
        OpportunitySortOption.MOST_RELEVANT -> "Most Relevant"
        OpportunitySortOption.MOST_URGENT -> "Most Urgent"
        OpportunitySortOption.CLOSING_SOON -> "Closing Soon"
        OpportunitySortOption.NEWEST -> "Newest First"
        OpportunitySortOption.HIGHEST_MATCH -> "Highest Match %"
    }
}
