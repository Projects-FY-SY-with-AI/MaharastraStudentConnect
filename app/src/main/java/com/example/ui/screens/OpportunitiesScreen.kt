package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.*
import com.example.data.repository.TrustedOpportunityRepository
import com.example.ui.components.SourceTransparencyBottomSheet
import com.example.ui.components.UnifiedOpportunityCard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpportunitiesScreen(
    repository: TrustedOpportunityRepository = remember { TrustedOpportunityRepository.getInstance() },
    onNavigateToPreferences: () -> Unit,
    onNavigateToSearch: () -> Unit
) {
    val context = LocalContext.current
    val allOpportunities by repository.allOpportunities.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedTypeFilter by remember { mutableStateOf("All") }
    var selectedTrustFilter by remember { mutableStateOf<OpportunityTrustLevel?>(null) }
    var transparencyOpportunity by remember { mutableStateOf<UnifiedOpportunity?>(null) }

    val filterTypes = listOf("All", "🎯 Internships", "💰 Scholarships", "📚 Earn & Learn", "💼 Jobs")

    val filteredOpportunities = remember(searchQuery, selectedTypeFilter, selectedTrustFilter, allOpportunities) {
        allOpportunities.filter { opp ->
            val matchesQuery = searchQuery.isBlank() ||
                    opp.title.contains(searchQuery, ignoreCase = true) ||
                    opp.source.contains(searchQuery, ignoreCase = true) ||
                    opp.requiredSkills.any { it.contains(searchQuery, ignoreCase = true) }

            val matchesType = when (selectedTypeFilter) {
                "🎯 Internships" -> opp.type == OpportunityType.INTERNSHIP
                "💰 Scholarships" -> opp.type == OpportunityType.SCHOLARSHIP
                "📚 Earn & Learn" -> opp.type == OpportunityType.EARN_AND_LEARN
                "💼 Jobs" -> opp.type == OpportunityType.JOB || opp.type == OpportunityType.PLACEMENT
                else -> true
            }

            val matchesTrust = selectedTrustFilter == null || opp.provenance.trustLevel == selectedTrustFilter

            matchesQuery && matchesType && matchesTrust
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
                        Icon(Icons.Default.VerifiedUser, contentDescription = "Trust & Preferences", tint = EmeraldGreen)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text("Trusted Opportunity Network Active", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Provenance Verified • Zero Scam Fees Policy • District Scope", color = LightGrayText, fontSize = 11.sp)
                    }

                    Icon(Icons.Default.Tune, contentDescription = null, tint = LightGrayText)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search verified jobs, internships, SPPU schemes...", fontSize = 13.sp, color = LightGrayText) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SaffronPrimary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = LightGrayText)
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = DarkBorderColor,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Type Filter Chips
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

            Spacer(modifier = Modifier.height(12.dp))

            // Trust Badges Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    AssistChip(
                        onClick = { selectedTrustFilter = null },
                        label = { Text("All Trust Tiers", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(14.dp)) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (selectedTrustFilter == null) SaffronPrimary.copy(alpha = 0.2f) else DarkSurfaceColor,
                            labelColor = TextWhite
                        )
                    )
                }
                item {
                    AssistChip(
                        onClick = { selectedTrustFilter = OpportunityTrustLevel.DIRECT_VERIFIED },
                        label = { Text("Direct Verified", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.Verified, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(14.dp)) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (selectedTrustFilter == OpportunityTrustLevel.DIRECT_VERIFIED) EmeraldGreen.copy(alpha = 0.2f) else DarkSurfaceColor,
                            labelColor = TextWhite
                        )
                    )
                }
                item {
                    AssistChip(
                        onClick = { selectedTrustFilter = OpportunityTrustLevel.OFFICIAL_SOURCE },
                        label = { Text("Official Govt / Univ", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(14.dp)) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (selectedTrustFilter == OpportunityTrustLevel.OFFICIAL_SOURCE) PrimaryBlue.copy(alpha = 0.2f) else DarkSurfaceColor,
                            labelColor = TextWhite
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("${filteredOpportunities.size} Verified Opportunities Found", color = LightGrayText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredOpportunities) { opp ->
                    UnifiedOpportunityCard(
                        opportunity = opp,
                        onSelectDetail = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(opp.applicationUrl))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                // Ignore
                            }
                        },
                        onSelectWhyRecommended = {
                            transparencyOpportunity = opp
                        },
                        onToggleSave = { /* save toggle */ },
                        onOpenSourceTransparency = {
                            transparencyOpportunity = opp
                        }
                    )
                }
            }
        }
    }

    transparencyOpportunity?.let { opp ->
        SourceTransparencyBottomSheet(
            opportunity = opp,
            onDismissRequest = { transparencyOpportunity = null },
            onReportOpportunity = {
                repository.submitSafetyReport(
                    reporterStudentId = "std_pune_01",
                    targetType = "OPPORTUNITY",
                    targetId = opp.id,
                    targetName = opp.title,
                    reason = "Student reported listing from Transparency Sheet",
                    details = "Reported publisher: ${opp.source}"
                )
                transparencyOpportunity = null
            }
        )
    }
}
