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
import com.example.data.repository.CollegeRepository
import com.example.data.repository.PrivateScholarshipRepository
import com.example.data.repository.ScholarshipRepository
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    onNavigateToSearch: () -> Unit,
    onSelectScholarship: (Scholarship) -> Unit,
    onSelectCollege: (College) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }

    val scholarshipRepo = remember { ScholarshipRepository() }
    val collegeRepo = remember { CollegeRepository() }
    val pvtScholarshipRepo = remember { PrivateScholarshipRepository() }

    val scholarships by scholarshipRepo.scholarships.collectAsState()
    val colleges by collegeRepo.colleges.collectAsState()
    val pvtScholarships = remember { pvtScholarshipRepo.getPrivateScholarships() }

    val categories = listOf("All", "🏫 Colleges", "🎓 Courses", "🏛️ Govt Schemes", "🌸 Private Trusts", "⚡ Skills")

    Surface(
        modifier = Modifier.fillMaxSize().testTag("explore_screen"),
        color = SophisticatedDarkNavBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header Search Banner
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToSearch() }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = SaffronPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Search colleges, courses, scholarships, skills...", color = LightGrayText, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SaffronPrimary)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Search", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Category Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronPrimary,
                            selectedLabelColor = Color.Black
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Section: Private & NGO Scholarship Trusts
                if (selectedCategory == "All" || selectedCategory == "🌸 Private Trusts") {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🌸 Private & NGO Scholarship Trusts", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Verified Grants", color = SaffronPrimary, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            pvtScholarships.forEach { pvt ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(pvt.organizationName, color = SaffronPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text("OFFICIAL TRUST", color = EmeraldGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(pvt.title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(pvt.description, color = LightGrayText, fontSize = 12.sp, maxLines = 2)

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(pvt.estimatedBenefit, color = EmeraldGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("Closes: ${pvt.applicationDeadline}", color = LightGrayText, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Section: Top Verified Colleges
                if (selectedCategory == "All" || selectedCategory == "🏫 Colleges") {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🏫 Accredited Colleges in Maharashtra", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("NAAC Graded", color = SaffronPrimary, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            colleges.take(3).forEach { col ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                                    modifier = Modifier.fillMaxWidth().clickable { onSelectCollege(col) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(PrimaryBlue.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.AccountBalance, contentDescription = null, tint = PrimaryBlue)
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(col.name, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text("${col.affiliation} • ${col.district}", color = LightGrayText, fontSize = 12.sp)
                                            Text("${col.collegeType} • Rating ${col.rating}★", color = SaffronPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Section: Government Scholarships
                if (selectedCategory == "All" || selectedCategory == "🏛️ Govt Schemes") {
                    item {
                        Text("🏛️ Official State Government Schemes", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            scholarships.take(2).forEach { sch ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                                    modifier = Modifier.fillMaxWidth().clickable { onSelectScholarship(sch) }
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(sch.provider, color = SaffronPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(sch.name, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(sch.estimatedBenefit, color = EmeraldGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            Text("Deadline: ${sch.deadline}", color = LightGrayText, fontSize = 11.sp)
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
