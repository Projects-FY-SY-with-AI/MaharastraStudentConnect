package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.*
import com.example.services.organization.AggregateMatchAudience
import com.example.services.organization.OrganizationIntelligenceEngine
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganizationOpportunityPublisherScreen(
    organization: Organization,
    onBack: () -> Unit = {},
    onPublishOpportunity: (Opportunity) -> Unit = {},
    onSaveDraft: (Opportunity) -> Unit = {},
    onOpportunityPublished: (Opportunity) -> Unit = onPublishOpportunity
) {
    val intelligenceEngine = remember { OrganizationIntelligenceEngine() }

    var currentStep by remember { mutableIntStateOf(1) }
    val totalSteps = 8

    // Wizard Form State
    var selectedType by remember { mutableStateOf(OpportunityType.INTERNSHIP) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var district by remember { mutableStateOf(organization.district) }
    var workMode by remember { mutableStateOf("Hybrid") } // On-site, Hybrid, Remote
    var earningsOrStipend by remember { mutableStateOf("₹10,000 - ₹15,000 / month") }
    var deadlineDate by remember { mutableStateOf("2026-09-15") }
    var applicationUrl by remember { mutableStateOf("https://${organization.officialWebsite.removePrefix("https://")}/apply") }

    // Dynamic Requirements list
    var requirements by remember {
        mutableStateOf(
            listOf(
                OpportunityRequirementItem(
                    typeTag = RequirementTypeTag.COURSE_ELIGIBILITY,
                    title = "Enrolled in B.Sc. CS / B.Tech / BCA",
                    mandatoryLevel = RequirementMandatoryLevel.REQUIRED
                ),
                OpportunityRequirementItem(
                    typeTag = RequirementTypeTag.SPECIFIC_SKILL,
                    title = "Python or Java Fundamentals",
                    mandatoryLevel = RequirementMandatoryLevel.REQUIRED
                ),
                OpportunityRequirementItem(
                    typeTag = RequirementTypeTag.RESUME_REQUIRED,
                    title = "Updated Student Resume",
                    mandatoryLevel = RequirementMandatoryLevel.REQUIRED
                )
            )
        )
    }

    var newRequirementTitle by remember { mutableStateOf("") }
    var newRequirementType by remember { mutableStateOf(RequirementTypeTag.SPECIFIC_SKILL) }

    // Aggregate Match Calculation
    val aggregatePreview = remember(selectedType, district, workMode, requirements) {
        intelligenceEngine.calculateAggregateMatchPreview(
            opportunityType = selectedType,
            selectedDistrict = district,
            requiredSkills = requirements.filter { it.typeTag == RequirementTypeTag.SPECIFIC_SKILL }.map { it.title },
            eligibleCourses = requirements.filter { it.typeTag == RequirementTypeTag.COURSE_ELIGIBILITY }.map { it.title },
            workMode = workMode
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Opportunity Publisher",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Step $currentStep of $totalSteps: ${getStepTitle(currentStep)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (currentStep > 1) currentStep-- else onBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 1) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Previous")
                        }
                    } else {
                        OutlinedButton(
                            onClick = onBack,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Cancel")
                        }
                    }

                    if (currentStep < totalSteps) {
                        Button(
                            onClick = { currentStep++ },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("wizard_next_step_btn")
                        ) {
                            Text("Next Step")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    } else {
                        Button(
                            onClick = {
                                val newOpp = Opportunity(
                                    id = "opp_pub_${System.currentTimeMillis()}",
                                    title = title.ifBlank { "Software & Systems Intern" },
                                    category = selectedType.name.lowercase().replace("_", " ").replaceFirstChar { it.uppercase() },
                                    location = "$district ($workMode)",
                                    earnings = earningsOrStipend,
                                    timeCommitment = "20 hrs / week",
                                    applicantCount = 0,
                                    isVerified = true,
                                    description = description.ifBlank { "High-impact opportunity published by ${organization.organizationName} with verified mentor guidance." },
                                    postedTime = "Just now",
                                    source = organization.organizationName,
                                    isOfficialGovt = organization.organizationType == OrganizationType.GOVERNMENT_BODY,
                                    isTrustGrant = organization.organizationType == OrganizationType.SCHOLARSHIP_FOUNDATION,
                                    tags = listOf(selectedType.name, district, workMode)
                                )
                                onOpportunityPublished(newOpp)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("wizard_publish_btn")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Publish Opportunity", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // Step Progress Indicator
            LinearProgressIndicator(
                progress = { currentStep.toFloat() / totalSteps.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = PrimaryBlue,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (currentStep) {
                    1 -> {
                        // Step 1: Select Opportunity Type
                        item {
                            Text(
                                text = "Select Opportunity Type",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Choose the type of listing you want to publish for Maharashtra students",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            val types: List<Pair<OpportunityType, String>> = listOf(
                                OpportunityType.INTERNSHIP to "Paid / Summer / Semester Internship",
                                OpportunityType.JOB to "Full-time Entry Level / Graduate Role",
                                OpportunityType.EARN_AND_LEARN to "Campus Part-time Student Work Scheme",
                                OpportunityType.SCHOLARSHIP to "Trust Grant / Financial Assistance",
                                OpportunityType.COLLEGE_NOTICE to "Official College / University Notice",
                                OpportunityType.EVENT to "Hackathon, Seminar or Workshop",
                                OpportunityType.SKILL_PROGRAM to "Vocational Skill / Training Program"
                            )

                            types.forEach { (type, desc) ->
                                val isSelected = selectedType == type
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) PrimaryBlue.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                                    border = androidx.compose.foundation.BorderStroke(
                                        if (isSelected) 1.5.dp else 1.dp,
                                        if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clickable { selectedType = type }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { selectedType = type }
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = type.displayName,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Text(
                                                text = desc,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // Step 2: Basic Info
                        item {
                            Text(
                                text = "Basic Information",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Opportunity Title") },
                                placeholder = { Text("e.g. Junior Python & Cloud Intern") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wizard_input_title"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("Role Description & Scope") },
                                placeholder = { Text("Describe the day-to-day responsibilities, learning outcomes, and mentorship support...") },
                                minLines = 4,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = district,
                                    onValueChange = { district = it },
                                    label = { Text("District / City") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                OutlinedTextField(
                                    value = workMode,
                                    onValueChange = { workMode = it },
                                    label = { Text("Work Mode") },
                                    placeholder = { Text("On-site / Hybrid / Remote") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    }

                    3 -> {
                        // Step 3: Dynamic Requirements Builder
                        item {
                            Text(
                                text = "Eligibility & Dynamic Requirements Builder",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Define criteria required for students to match and apply",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Current Requirements List
                            requirements.forEachIndexed { index, req ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = PrimaryBlue.copy(alpha = 0.15f)
                                                ) {
                                                    Text(
                                                        text = req.typeTag.label,
                                                        color = PrimaryBlue,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = req.mandatoryLevel.label,
                                                    fontSize = 10.sp,
                                                    color = if (req.mandatoryLevel == RequirementMandatoryLevel.REQUIRED) Color(0xFFC62828) else Color(0xFF2E7D32),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = req.title,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                            )
                                        }

                                        IconButton(onClick = {
                                            requirements = requirements.filterIndexed { i, _ -> i != index }
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Add New Requirement Inline Card
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "+ Add Requirement",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    OutlinedTextField(
                                        value = newRequirementTitle,
                                        onValueChange = { newRequirementTitle = it },
                                        placeholder = { Text("e.g. Minimum 60% in 12th / Diploma or Linux basics") },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Button(
                                        onClick = {
                                            if (newRequirementTitle.isNotBlank()) {
                                                requirements = requirements + OpportunityRequirementItem(
                                                    typeTag = newRequirementType,
                                                    title = newRequirementTitle.trim(),
                                                    mandatoryLevel = RequirementMandatoryLevel.REQUIRED
                                                )
                                                newRequirementTitle = ""
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Text("Add Item", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    4 -> {
                        // Step 4: Documents & Application Steps
                        item {
                            Text(
                                text = "Application Steps & External URL",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = applicationUrl,
                                onValueChange = { applicationUrl = it },
                                label = { Text("Official Application / Form Link") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Required Document Vault Certificates:",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            listOf("MahaDBT Domicile Certificate", "College Bonafide Certificate", "Marksheet (Latest Semester)", "Income Certificate").forEach { doc ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AccentGreen, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = doc, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    5 -> {
                        // Step 5: Important Dates
                        item {
                            Text(
                                text = "Schedule & Important Dates",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = deadlineDate,
                                onValueChange = { deadlineDate = it },
                                label = { Text("Application Deadline (YYYY-MM-DD)") },
                                placeholder = { Text("2026-09-30") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    6 -> {
                        // Step 6: Benefits & Financials
                        item {
                            Text(
                                text = "Benefits, Stipend & Perks",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = earningsOrStipend,
                                onValueChange = { earningsOrStipend = it },
                                label = { Text("Stipend / Financial Grant / Salary") },
                                placeholder = { Text("e.g. ₹12,000 / month + Free Bus Pass") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    7 -> {
                        // Step 7: Privacy-Safe Aggregate Student Match Preview
                        item {
                            Text(
                                text = "Privacy-Safe Aggregate Match Preview",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Estimated student audience matching your criteria across Maharashtra",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = PrimaryBlue.copy(alpha = 0.08f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "ESTIMATED AUDIENCE REACH",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                                        color = PrimaryBlue
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("In $district District", style = MaterialTheme.typography.bodySmall)
                                            Text(
                                                "~${aggregatePreview.estimatedDistrictMatches} students",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                            )
                                        }

                                        Column {
                                            Text("Across Maharashtra", style = MaterialTheme.typography.bodySmall)
                                            Text(
                                                "~${aggregatePreview.estimatedStatewideMatches} students",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AccentGreen)
                                            )
                                        }

                                        Column {
                                            Text("Remote Eligible", style = MaterialTheme.typography.bodySmall)
                                            Text(
                                                "~${aggregatePreview.estimatedRemoteEligible} students",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AccentSaffron)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider()
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = "Top Matching Student Disciplines:",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    aggregatePreview.topMatchingCourseSample.forEach { course ->
                                        Text(
                                            text = "• $course",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surface
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Outlined.Lock, contentDescription = null, tint = AccentGreen, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = aggregatePreview.privacyComplianceStatement,
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    8 -> {
                        // Step 8: Final Review & Confirmation
                        item {
                            Text(
                                text = "Final Review & Publication",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = PrimaryBlue.copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                text = selectedType.name,
                                                color = PrimaryBlue,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = AccentGreen.copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                text = "VERIFIED PUBLISHER",
                                                color = AccentGreen,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = title.ifBlank { "Junior Python & Cloud Intern" },
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "${organization.organizationName} • $district ($workMode)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Compensation / Grant: $earningsOrStipend",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = AccentGreen)
                                    )
                                    Text(
                                        text = "Deadline: $deadlineDate",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = description.ifBlank { "Hands-on project work with mentor guidance." },
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

private fun getStepTitle(step: Int): String {
    return when (step) {
        1 -> "Opportunity Type"
        2 -> "Basic Information"
        3 -> "Eligibility & Requirements"
        4 -> "Application & Documents"
        5 -> "Dates & Schedule"
        6 -> "Benefits & Financials"
        7 -> "Student Match Preview"
        8 -> "Review & Publish"
        else -> "Publisher Wizard"
    }
}
