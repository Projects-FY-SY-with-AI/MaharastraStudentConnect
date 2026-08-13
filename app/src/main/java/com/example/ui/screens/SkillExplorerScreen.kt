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
import com.example.data.models.SkillLevel
import com.example.data.models.SkillTaxonomyNode
import com.example.data.repository.SkillCatalogRepository
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillExplorerScreen(
    onBack: () -> Unit
) {
    val skillRepository = remember { SkillCatalogRepository() }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val studentSkills by skillRepository.studentSkills.collectAsState()
    val categories = remember { skillRepository.getCategories() }
    val filteredSkills = remember(searchQuery, selectedCategory) {
        skillRepository.searchSkills(searchQuery, selectedCategory)
    }

    var selectedSkillForAdd by remember { mutableStateOf<SkillTaxonomyNode?>(null) }
    var selectedSkillLevel by remember { mutableStateOf(SkillLevel.INTERMEDIATE) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Skill Taxonomy Explorer", fontWeight = FontWeight.Bold, color = TextWhite) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SophisticatedDarkNavBg)
            )
        },
        containerColor = SophisticatedDarkNavBg,
        modifier = Modifier.testTag("skill_explorer_screen")
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Search Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search skills (e.g. Python, Network Security, Figma)", color = LightGrayText, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = SaffronPrimary) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronPrimary,
                    unfocusedBorderColor = DarkBorderColor,
                    focusedContainerColor = DarkSurfaceColor,
                    unfocusedContainerColor = DarkSurfaceColor,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Category Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

            // My Current Skills Summary
            Text("🎓 YOUR ADDED SKILLS (${studentSkills.size})", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(studentSkills) { entry ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(entry.node.name, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("${entry.level.name} • ${entry.monthsOfExperience}m exp", color = SaffronPrimary, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = { skillRepository.removeSkill(entry.node.id) },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Remove", tint = LightGrayText)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("💡 SKILL TAXONOMY CATALOG (${filteredSkills.size})", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredSkills) { node ->
                    val isAlreadyAdded = studentSkills.any { it.node.id == node.id }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SaffronPrimary.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text("${node.category} • ${node.subCategory}", color = SaffronPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }

                                Text(node.DemandLevel, color = EmeraldGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(node.name, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(node.description, color = LightGrayText, fontSize = 12.sp, maxLines = 2)

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Popular in: ${node.popularInCourses.joinToString(", ")}", color = LightGrayText, fontSize = 11.sp)

                                if (isAlreadyAdded) {
                                    Text("✓ Added", color = EmeraldGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                } else {
                                    Button(
                                        onClick = { selectedSkillForAdd = node },
                                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = Color.Black),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text("+ Add Skill", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Skill Dialog
        selectedSkillForAdd?.let { node ->
            AlertDialog(
                onDismissRequest = { selectedSkillForAdd = null },
                title = { Text("Add Skill: ${node.name}", color = TextWhite, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Select your current proficiency level:", color = LightGrayText, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        SkillLevel.values().forEach { level ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { selectedSkillLevel = level }.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedSkillLevel == level,
                                    onClick = { selectedSkillLevel = level },
                                    colors = RadioButtonDefaults.colors(selectedColor = SaffronPrimary)
                                )
                                Text(level.name, color = TextWhite, fontSize = 13.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            skillRepository.addOrUpdateSkill(node, selectedSkillLevel, 6)
                            selectedSkillForAdd = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = Color.Black)
                    ) {
                        Text("Confirm Add", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedSkillForAdd = null }) {
                        Text("Cancel", color = LightGrayText)
                    }
                },
                containerColor = DarkSurfaceColor
            )
        }
    }
}
