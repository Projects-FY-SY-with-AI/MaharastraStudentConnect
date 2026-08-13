package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.models.MaharashtraLocationService
import com.example.data.models.Qualification
import com.example.data.models.StudentProfile
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingWizardDialog(
    initialProfile: StudentProfile,
    onDismiss: () -> Unit,
    onCompleteOnboarding: (StudentProfile) -> Unit
) {
    var step by remember { mutableIntStateOf(1) } // 1: Basic, 2: Location, 3: Education

    // Step 1 state
    var name by remember { mutableStateOf(initialProfile.name) }
    var ageText by remember { mutableStateOf(initialProfile.age.toString()) }
    var gender by remember { mutableStateOf(initialProfile.gender) }
    var mobile by remember { mutableStateOf(initialProfile.mobile) }
    var email by remember { mutableStateOf(initialProfile.email) }
    var language by remember { mutableStateOf(initialProfile.preferredLanguage) }

    // Step 2 state
    var district by remember { mutableStateOf(initialProfile.district) }
    var talukas = remember(district) { MaharashtraLocationService.getTalukasForDistrict(district).map { it.name } }
    var taluka by remember(district) { mutableStateOf(talukas.firstOrNull() ?: "Haveli") }
    var category by remember { mutableStateOf(initialProfile.category) }
    var incomeRange by remember { mutableStateOf(initialProfile.familyIncomeRange) }

    // Step 3 state
    var currentCollege by remember { mutableStateOf(initialProfile.currentCollege) }
    var currentCourse by remember { mutableStateOf(initialProfile.currentCourse) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(20.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header & Stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Student Onboarding Wizard",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Step $step of 3 • ${if (step == 1) "Basic Information" else if (step == 2) "Location & Eligibility" else "Education Journey"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress Bar
                LinearProgressIndicator(
                    progress = { step / 3f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = PrimaryBlue,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Form Step Content
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (step) {
                        1 -> {
                            item {
                                Text("Personal Information", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Full Name") },
                                    modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input"),
                                    singleLine = true
                                )
                            }
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = ageText,
                                        onValueChange = { ageText = it },
                                        label = { Text("Age") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Gender", style = MaterialTheme.typography.labelSmall)
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            listOf("Male", "Female", "Other").forEach { g ->
                                                FilterChip(
                                                    selected = gender == g,
                                                    onClick = { gender = g },
                                                    label = { Text(g, fontSize = 11.sp) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                OutlinedTextField(
                                    value = mobile,
                                    onValueChange = { mobile = it },
                                    label = { Text("Mobile Number") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    label = { Text("Email Address") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }
                            item {
                                Text("Preferred Language", style = MaterialTheme.typography.labelMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("English", "Marathi (मराठी)", "Hindi (हिंदी)").forEach { lang ->
                                        val cleanLang = lang.split(" ").first()
                                        FilterChip(
                                            selected = language == cleanLang,
                                            onClick = { language = cleanLang },
                                            label = { Text(lang) }
                                        )
                                    }
                                }
                            }
                        }

                        2 -> {
                            item {
                                Text("Location & Category Eligibility", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text("Cascading Maharashtra District & Taluka Selector", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            item {
                                Text("Select District (${MaharashtraLocationService.districts.size} Districts):", style = MaterialTheme.typography.labelMedium)
                                DropdownSelector(
                                    items = MaharashtraLocationService.districts.map { it.name },
                                    selected = district,
                                    onSelect = {
                                        district = it
                                        talukas = MaharashtraLocationService.getTalukasForDistrict(it).map { t -> t.name }
                                        taluka = talukas.firstOrNull() ?: "Central"
                                    }
                                )
                            }
                            item {
                                Text("Select Taluka / Block:", style = MaterialTheme.typography.labelMedium)
                                DropdownSelector(
                                    items = talukas,
                                    selected = taluka,
                                    onSelect = { taluka = it }
                                )
                            }
                            item {
                                Text("Maharashtra Interactive Map Preview:", style = MaterialTheme.typography.labelMedium)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        MaharashtraMapCanvas(selectedDistrict = district)
                                        Surface(
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.padding(8.dp)
                                        ) {
                                            Text(
                                                text = "📍 Highlighted: $district District ($taluka Taluka)",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = AccentSaffron),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                Text("Category & Income Tier (For Scholarship Matching):", style = MaterialTheme.typography.labelMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("General", "EWS", "OBC", "SC", "ST").forEach { cat ->
                                        FilterChip(
                                            selected = category == cat,
                                            onClick = { category = cat },
                                            label = { Text(cat) }
                                        )
                                    }
                                }
                            }
                            item {
                                Text("Annual Family Income Range:", style = MaterialTheme.typography.labelMedium)
                                DropdownSelector(
                                    items = listOf("< ₹1.0 Lakh", "₹1.0 Lakh - ₹2.5 Lakh", "₹2.5 Lakh - ₹8.0 Lakh", "> ₹8.0 Lakh"),
                                    selected = incomeRange,
                                    onSelect = { incomeRange = it }
                                )
                            }
                        }

                        3 -> {
                            item {
                                Text("Education Profile", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            }
                            item {
                                OutlinedTextField(
                                    value = currentCollege,
                                    onValueChange = { currentCollege = it },
                                    label = { Text("Current College / Institution") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = currentCourse,
                                    onValueChange = { currentCourse = it },
                                    label = { Text("Current Course / Program") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }
                            item {
                                Surface(
                                    color = PrimaryBlue.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "🎓 Preloaded Education Timeline:",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("• Class 10 (SSC) - Modern High School, Pune (89.4%)", style = MaterialTheme.typography.bodySmall)
                                        Text("• Class 12 (HSC) - Fergusson Junior College, Pune (82.6%)", style = MaterialTheme.typography.bodySmall)
                                        Text("• Undergraduate - Fergusson College, Pune (B.Sc CS - 8.8 CGPA)", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Navigation Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (step > 1) {
                        OutlinedButton(onClick = { step-- }) {
                            Text("Back")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Button(
                        onClick = {
                            if (step < 3) {
                                step++
                            } else {
                                val updated = initialProfile.copy(
                                    name = name,
                                    age = ageText.toIntOrNull() ?: 21,
                                    gender = gender,
                                    mobile = mobile,
                                    email = email,
                                    preferredLanguage = language,
                                    district = district,
                                    taluka = taluka,
                                    category = category,
                                    familyIncomeRange = incomeRange,
                                    currentCollege = currentCollege,
                                    currentCourse = currentCourse,
                                    profileStrengthScore = 92
                                )
                                onCompleteOnboarding(updated)
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier.testTag("onboarding_next_complete_btn")
                    ) {
                        Text(if (step == 3) "Complete & Generate Profile" else "Next Step →")
                    }
                }
            }
        }
    }
}

@Composable
private fun DropdownSelector(
    items: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedCard(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(selected, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 220.dp)
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item) },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun MaharashtraMapCanvas(selectedDistrict: String) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Background map shape representation of Maharashtra
        drawRect(color = Color(0xFF1E293B))

        // Draw stylized district nodes across Maharashtra geography
        val districtCoords = listOf(
            "Mumbai City" to Offset(width * 0.25f, height * 0.55f),
            "Thane" to Offset(width * 0.30f, height * 0.45f),
            "Pune" to Offset(width * 0.38f, height * 0.62f),
            "Nashik" to Offset(width * 0.36f, height * 0.35f),
            "Chhatrapati Sambhajinagar" to Offset(width * 0.50f, height * 0.42f),
            "Nagpur" to Offset(width * 0.85f, height * 0.25f),
            "Kolhapur" to Offset(width * 0.35f, height * 0.85f),
            "Satara" to Offset(width * 0.36f, height * 0.72f),
            "Solapur" to Offset(width * 0.52f, height * 0.75f),
            "Amravati" to Offset(width * 0.72f, height * 0.28f),
            "Latur" to Offset(width * 0.60f, height * 0.65f)
        )

        // Draw district network lines
        for (i in 0 until districtCoords.size - 1) {
            drawLine(
                color = Color.Gray.copy(alpha = 0.3f),
                start = districtCoords[i].second,
                end = districtCoords[i + 1].second,
                strokeWidth = 2f
            )
        }

        // Draw nodes
        districtCoords.forEach { (dist, offset) ->
            val isSelected = dist.equals(selectedDistrict, ignoreCase = true)
            drawCircle(
                color = if (isSelected) Color(0xFFF97316) else Color(0xFF0284C7),
                radius = if (isSelected) 10f else 5f,
                center = offset
            )
            if (isSelected) {
                drawCircle(
                    color = Color(0xFFFB923C).copy(alpha = 0.4f),
                    radius = 20f,
                    center = offset
                )
            }
        }
    }
}
