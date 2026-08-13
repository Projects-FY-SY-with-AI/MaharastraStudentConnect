package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.models.College
import com.example.data.models.MockData
import com.example.data.models.Opportunity
import com.example.data.models.Scholarship
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue

data class SearchResult(
    val id: String,
    val category: String, // College, Course, Scholarship, Opportunity, Skill, Career
    val title: String,
    val subtitle: String,
    val badge: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchDialog(
    scholarships: List<Scholarship>,
    colleges: List<College>,
    opportunities: List<Opportunity>,
    onDismiss: () -> Unit,
    onSelectScholarship: (Scholarship) -> Unit,
    onSelectCollege: (College) -> Unit,
    onSelectOpportunity: (Opportunity) -> Unit
) {

    var query by remember { mutableStateOf("") }

    val results = remember(query) {
        if (query.trim().isEmpty()) {
            // Default suggestions
            listOf(
                SearchResult("col_1", "College", "Fergusson College (Autonomous)", "Pune • Autonomous • B.Sc CS", "4.8 ★"),
                SearchResult("col_2", "College", "COEP Technological University", "Pune • Govt Unitary • B.Tech Engg", "4.9 ★"),
                SearchResult("sch_1", "Scholarship", "Rajarshi Chhatrapati Shahu Maharaj EBC Scholarship", "50%-100% Fee Waiver • Govt Scheme", "94% Match"),
                SearchResult("sch_3", "Scholarship", "Dr. Punjabrao Deshmukh Hostel Allowance", "₹30,000/yr Hostel Grant", "91% Match"),
                SearchResult("opp_1", "Opportunity", "Computer Lab & Network Assistant", "Fergusson College • ₹8k-₹11k/mo", "92% Match"),
                SearchResult("opp_2", "Opportunity", "Cybersecurity Operations Junior Intern", "CyberShield Pune • ₹12k-₹16k/mo", "95% Match"),
                SearchResult("crs_1", "Course", "B.Sc. Computer Science", "3 Years • Science Stream", "High Demand"),
                SearchResult("sk_2", "Skill", "Cybersecurity Fundamentals & SOC", "TryHackMe • Security+", "Recommended")
            )
        } else {
            val q = query.lowercase().trim()
            val list = mutableListOf<SearchResult>()

            MockData.collegesList.filter {
                it.name.lowercase().contains(q) || it.district.lowercase().contains(q) || it.facilities.any { f -> f.lowercase().contains(q) }
            }.forEach {
                list.add(SearchResult(it.id, "College", it.name, "${it.district} • ${it.collegeType}", "${it.rating} ★"))
            }

            MockData.scholarshipsList.filter {
                it.name.lowercase().contains(q) || it.provider.lowercase().contains(q) || it.categoryTag.lowercase().contains(q)
            }.forEach {
                list.add(SearchResult(it.id, "Scholarship", it.name, it.provider, "${it.matchPercentage}% Match"))
            }

            MockData.opportunitiesList.filter {
                it.title.lowercase().contains(q) || it.organization.lowercase().contains(q) || it.district.lowercase().contains(q) || it.requiredSkills.any { s -> s.lowercase().contains(q) }
            }.forEach {
                list.add(SearchResult(it.id, "Opportunity", it.title, "${it.organization} • ${it.earnings}", "${it.matchPercentage}% Match"))
            }

            MockData.coursesList.filter {
                it.name.lowercase().contains(q) || it.category.lowercase().contains(q) || it.skillsLearned.any { s -> s.lowercase().contains(q) }
            }.forEach {
                list.add(SearchResult(it.id, "Course", it.name, "${it.durationYears} • ${it.category}", "Course"))
            }

            MockData.skillsList.filter {
                it.title.lowercase().contains(q) || it.category.lowercase().contains(q)
            }.forEach {
                list.add(SearchResult(it.id, "Skill", it.title, "${it.category} • ${it.level}", "Skill"))
            }

            list
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f)
                .clip(RoundedCornerShape(16.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Top Search Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search colleges, courses, scholarships, internships...") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedIndicatorColor = PrimaryBlue,
                            unfocusedIndicatorColor = MaterialTheme.colorScheme.outline
                        ),
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("global_search_input")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close Search")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (query.isEmpty()) "Suggested Opportunities & Institutions" else "Search Results (${results.size})",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (results.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No opportunities or colleges found for '$query'",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(results, key = { it.id + it.category }) { item ->
                            SearchResultCard(item = item, onClick = {
                                when (item.category) {
                                    "Scholarship" -> scholarships.find { it.id == item.id }?.let { onSelectScholarship(it) }
                                    "College" -> colleges.find { it.id == item.id }?.let { onSelectCollege(it) }
                                    "Opportunity" -> opportunities.find { it.id == item.id }?.let { onSelectOpportunity(it) }
                                }
                                onDismiss()
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultCard(item: SearchResult, onClick: () -> Unit) {
    val icon = when (item.category) {
        "College" -> Icons.Outlined.School
        "Scholarship" -> Icons.Outlined.CardMembership
        "Opportunity" -> Icons.Outlined.WorkOutline
        "Course" -> Icons.Outlined.MenuBook
        "Skill" -> Icons.Outlined.Code
        else -> Icons.Outlined.Stars
    }

    val iconColor = when (item.category) {
        "College" -> PrimaryBlue
        "Scholarship" -> AccentSaffron
        "Opportunity" -> MaterialTheme.colorScheme.tertiary
        "Course" -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() },
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = iconColor
                        )
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = iconColor.copy(alpha = 0.2f)
            ) {
                Text(
                    text = item.badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = iconColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
