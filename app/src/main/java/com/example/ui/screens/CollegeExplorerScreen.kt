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
import com.example.data.models.College
import com.example.data.models.MaharashtraLocationService
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue

@Composable
fun CollegeExplorerScreen(
    colleges: List<College>,
    savedCollegeIds: Set<String>,
    onToggleSave: (String) -> Unit,
    onSelectCollege: (College) -> Unit,
    onOpenCompare: (List<College>) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedDistrict by remember { mutableStateOf("All Districts") }
    var selectedType by remember { mutableStateOf("All") }
    var compareList by remember { mutableStateOf<List<College>>(emptyList()) }

    val districtList = remember { listOf("All Districts") + MaharashtraLocationService.districts.map { it.name } }
    val collegeTypes = listOf("All", "Autonomous", "Government", "Private", "Aided")

    val filteredList = remember(searchQuery, selectedDistrict, selectedType, colleges) {
        colleges.filter { c ->
            val matchesSearch = c.name.contains(searchQuery, ignoreCase = true) ||
                    c.location.contains(searchQuery, ignoreCase = true) ||
                    c.affiliation.contains(searchQuery, ignoreCase = true)

            val matchesDistrict = if (selectedDistrict == "All Districts") true else c.district.equals(selectedDistrict, ignoreCase = true)
            val matchesType = if (selectedType == "All") true else c.collegeType.contains(selectedType, ignoreCase = true)

            matchesSearch && matchesDistrict && matchesType
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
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

        Spacer(modifier = Modifier.height(8.dp))

        // Type filter chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(collegeTypes) { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = { selectedType = type },
                    label = { Text(type) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Compare bar banner if any selected
        if (compareList.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PrimaryBlue.copy(alpha = 0.2f),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Comparing ${compareList.size} Colleges",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    )
                    Row {
                        TextButton(onClick = { compareList = emptyList() }) { Text("Clear") }
                        Button(
                            onClick = { onOpenCompare(compareList) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                        ) {
                            Text("Compare Now")
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // College List
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredList, key = { it.id }) { col ->
                CollegeCardItem(
                    college = col,
                    isSaved = savedCollegeIds.contains(col.id),
                    isComparing = compareList.any { it.id == col.id },
                    onToggleSave = { onToggleSave(col.id) },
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

@Composable
private fun CollegeCardItem(
    college: College,
    isSaved: Boolean,
    isComparing: Boolean,
    onToggleSave: () -> Unit,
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

                Row(verticalAlignment = Alignment.CenterVertically) {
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
                    text = "⭐ ${college.rating} / 5.0",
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
