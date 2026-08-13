package com.example.ui.screens

import androidx.compose.foundation.background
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
import com.example.data.models.Opportunity
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue

@Composable
fun EarnLearnScreen(
    opportunities: List<Opportunity>,
    savedOpportunityIds: Set<String>,
    onToggleSave: (String) -> Unit,
    onSelectOpportunity: (Opportunity) -> Unit,
    onOpenPostDialog: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = listOf("All", "Campus Earn & Learn", "Part-Time Job", "Tech Internship", "Library Assistant")

    val filteredList = remember(searchQuery, selectedCategory, opportunities) {
        opportunities.filter { opp ->
            val matchesSearch = opp.title.contains(searchQuery, ignoreCase = true) ||
                    opp.organization.contains(searchQuery, ignoreCase = true) ||
                    opp.location.contains(searchQuery, ignoreCase = true)

            val matchesCategory = if (selectedCategory == "All") true else opp.category.contains(selectedCategory, ignoreCase = true)

            matchesSearch && matchesCategory
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Search & Post Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Earn & Learn in Pune...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("earn_learn_search_input"),
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = onOpenPostDialog,
                modifier = Modifier.testTag("post_opp_header_btn")
            ) {
                Icon(Icons.Default.AddCircle, contentDescription = "Post Opportunity", tint = PrimaryBlue, modifier = Modifier.size(36.dp))
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Category Filter Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryBlue)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Opportunity Cards
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredList, key = { it.id }) { opp ->
                OpportunityCardItem(
                    opportunity = opp,
                    isSaved = savedOpportunityIds.contains(opp.id),
                    onToggleSave = { onToggleSave(opp.id) },
                    onClick = { onSelectOpportunity(opp) }
                )
            }
        }
    }
}

@Composable
private fun OpportunityCardItem(
    opportunity: Opportunity,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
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
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AccentGreen.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = opportunity.category,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = AccentGreen),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                IconButton(onClick = onToggleSave) {
                    Icon(
                        imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isSaved) AccentSaffron else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = opportunity.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = "🏢 ${opportunity.organization} • 📍 ${opportunity.location} (${opportunity.distanceKm} km)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Stipend: ${opportunity.earnings}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = AccentSaffron)
                )
                Text(
                    text = opportunity.workType,
                    style = MaterialTheme.typography.labelSmall.copy(color = PrimaryBlue)
                )
            }
        }
    }
}
