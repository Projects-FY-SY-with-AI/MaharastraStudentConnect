package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.*
import com.example.data.repository.StudentRepository
import com.example.data.repository.UnifiedSearchRepository
import com.example.ui.components.FreshnessPill
import com.example.ui.components.ProvenanceTrustBadge
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedSearchScreen(
    onDismiss: () -> Unit,
    onSelectResult: (UnifiedSearchResult) -> Unit,
    onOpenDataNetworkHub: () -> Unit = {}
) {
    val searchRepository = remember { UnifiedSearchRepository() }
    val studentProfile = remember { StudentRepository().getStudentProfile() }
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf<SearchResultType?>(null) }
    var searchResults by remember { mutableStateOf<List<UnifiedSearchResult>>(emptyList()) }
    val recentSearches by searchRepository.recentSearches.collectAsState()
    val trendingSearches = remember { searchRepository.getTrendingSearches() }

    var selectedProvenanceResult by remember { mutableStateOf<UnifiedSearchResult?>(null) }

    fun triggerSearch(q: String) {
        searchQuery = q
        searchResults = searchRepository.performSearch(q, studentProfile, selectedFilter)
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("unified_search_screen"),
        color = SophisticatedDarkNavBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header Search Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { q ->
                        searchQuery = q
                        searchResults = searchRepository.performSearch(q, studentProfile, selectedFilter)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_input_field"),
                    placeholder = { Text("Search colleges, scholarships, jobs, earn & learn...", color = LightGrayText, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = SaffronPrimary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                searchQuery = ""
                                searchResults = emptyList()
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = LightGrayText)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronPrimary,
                        unfocusedBorderColor = DarkBorderColor,
                        focusedContainerColor = DarkSurfaceColor,
                        unfocusedContainerColor = DarkSurfaceColor,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onOpenDataNetworkHub,
                    modifier = Modifier.testTag("open_data_hub_btn")
                ) {
                    Icon(Icons.Default.Hub, contentDescription = "Data Network", tint = SaffronPrimary)
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_search_btn")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextWhite)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Category Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = {
                            selectedFilter = null
                            if (searchQuery.isNotEmpty()) triggerSearch(searchQuery)
                        },
                        label = { Text("All", color = if (selectedFilter == null) Color.Black else TextWhite) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronPrimary
                        )
                    )
                }
                items(SearchResultType.values()) { type ->
                    val label = when (type) {
                        SearchResultType.COLLEGE -> "🏫 Colleges"
                        SearchResultType.COURSE -> "🎓 Courses"
                        SearchResultType.GOVERNMENT_SCHOLARSHIP -> "🏛️ Govt Schemes"
                        SearchResultType.PRIVATE_SCHOLARSHIP -> "🌸 Private Trusts"
                        SearchResultType.JOB -> "💼 Jobs & Campus"
                        SearchResultType.INTERNSHIP -> "🎯 Internships"
                        SearchResultType.SKILL -> "⚡ Skills"
                        SearchResultType.NOTICES -> "📢 Exam Notices"
                    }
                    FilterChip(
                        selected = selectedFilter == type,
                        onClick = {
                            selectedFilter = if (selectedFilter == type) null else type
                            if (searchQuery.isNotEmpty()) triggerSearch(searchQuery)
                        },
                        label = { Text(label, fontSize = 12.sp, color = if (selectedFilter == type) Color.Black else TextWhite) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Content Body
            if (searchQuery.isEmpty()) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (recentSearches.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Recent Searches", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                TextButton(onClick = { searchRepository.clearRecentSearches() }) {
                                    Text("Clear All", color = LightGrayText, fontSize = 12.sp)
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                recentSearches.forEach { q ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(DarkSurfaceColor)
                                            .clickable { triggerSearch(q) }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.History, contentDescription = null, tint = LightGrayText, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(q, color = TextWhite, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text("🔥 Trending Student Searches", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            trendingSearches.forEach { q ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(DarkSurfaceColor)
                                        .clickable { triggerSearch(q) }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("🔥", fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(q, color = TextWhite, fontWeight = FontWeight.Medium, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                    Icon(Icons.Default.NorthEast, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            } else if (searchResults.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.SearchOff, contentDescription = null, tint = LightGrayText, modifier = Modifier.size(56.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No exact matches found for '$searchQuery'", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Try searching for 'cybersecurity', 'B.Sc CS', 'MahaDBT', 'Earn & Learn', or 'SPPU exam'", color = LightGrayText, fontSize = 13.sp)

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Suggested Searches:", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    listOf("Cybersecurity Internships Pune", "B.Sc Computer Science", "MahaDBT EBC Grant", "Karmaveer Bhaurao Patil Earn & Learn").forEach { suggestion ->
                        SuggestionChip(
                            onClick = { triggerSearch(suggestion) },
                            label = { Text(suggestion, color = TextWhite) },
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${searchResults.size} Verified Results Found", color = LightGrayText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Ranked by Trust & Fit", color = EmeraldGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(searchResults) { result ->
                        EnhancedSearchResultCard(
                            result = result,
                            onClick = { onSelectResult(result) },
                            onShowProvenance = { selectedProvenanceResult = result },
                            onOpenDirectUrl = {
                                if (result.sourceUrl.isNotBlank()) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(result.sourceUrl))
                                        context.startActivity(intent)
                                    } catch (_: Exception) {}
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Phase 13 Provenance Bottom Sheet
    selectedProvenanceResult?.let { result ->
        ProvenanceDetailsDialog(
            result = result,
            onDismiss = { selectedProvenanceResult = null }
        )
    }
}

@Composable
fun EnhancedSearchResultCard(
    result: UnifiedSearchResult,
    onClick: () -> Unit,
    onShowProvenance: () -> Unit,
    onOpenDirectUrl: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("search_result_item_${result.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SaffronPrimary.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = result.resultType.name.replace("_", " "),
                            color = SaffronPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    FreshnessPill(freshness = result.freshness)
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(EmeraldGreen.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("${result.matchPercentage}% FIT", color = EmeraldGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(result.title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(result.subtitle, color = LightGrayText, fontSize = 12.sp)

            Spacer(modifier = Modifier.height(6.dp))
            Text(result.description, color = TextWhite.copy(alpha = 0.8f), fontSize = 12.sp, maxLines = 2)

            Spacer(modifier = Modifier.height(10.dp))

            ProvenanceTrustBadge(
                verificationStatus = result.verificationStatus,
                sourceName = result.sourceName
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(result.primaryAttribute, color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = onShowProvenance,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(14.dp), tint = LightGrayText)
                        Spacer(Modifier.width(4.dp))
                        Text("Provenance", fontSize = 11.sp, color = LightGrayText)
                    }

                    Button(
                        onClick = onOpenDirectUrl,
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Text("Apply / View", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun ProvenanceDetailsDialog(
    result: UnifiedSearchResult,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = EmeraldGreen)
                Text("Source Provenance & Trust Details", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(result.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Divider()

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Ingestion Source:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(result.sourceName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Official URL:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(result.sourceUrl.take(25) + "...", fontSize = 12.sp, color = PrimaryBlue)
                }

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Verification Status:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(result.verificationStatus.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldGreen)
                }

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Data Freshness:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(result.freshness.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                        Text(
                            "Zero Application Fee Guarantee: Verified direct listing. No mediator or processing fees allowed.",
                            fontSize = 11.sp,
                            color = Color(0xFF1B5E20)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", fontWeight = FontWeight.Bold)
            }
        }
    )
}

