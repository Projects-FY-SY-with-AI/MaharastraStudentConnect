package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MaharashtraStudentDatabase
import com.example.data.local.entities.CollegeResearchChecklistEntity
import com.example.data.local.entities.CollegeStudentNoteEntity
import com.example.data.models.*
import com.example.services.college.AdmissionIntelligenceEngine
import com.example.services.college.CollegeMatchEngine
import com.example.services.college.EducationCatalogRepository
import com.example.ui.components.WhyThisCollegeSheet
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CollegeDetailScreen(
    college: College,
    studentProfile: StudentProfile,
    isSaved: Boolean,
    onToggleSave: (String) -> Unit,
    onBackClick: () -> Unit,
    onAddToJourney: ((College, String) -> Unit)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val db = remember { MaharashtraStudentDatabase.getInstance(context) }
    val matchEngine = remember { CollegeMatchEngine() }
    val admissionEngine = remember { AdmissionIntelligenceEngine() }

    val matchResult = remember(college, studentProfile) {
        matchEngine.calculateMatch(college, studentProfile)
    }

    val offeredCourses = remember(college) {
        EducationCatalogRepository.academicCourses.filter { college.courseIds.contains(it.id) }
    }

    val admissionNotices = remember(college) {
        admissionEngine.getNoticesForCollege(college.id)
    }

    val admissionReadiness = remember(college, studentProfile) {
        admissionEngine.evaluateAdmissionReadiness(college, studentProfile)
    }

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Overview", "Academics", "Admissions", "Fees & NAAC", "My Research")

    var showWhySheet by remember { mutableStateOf(false) }
    var showShortlistDialog by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }

    // Research Checklist State
    var checklistCourses by remember { mutableStateOf(false) }
    var checklistEligibility by remember { mutableStateOf(false) }
    var checklistFees by remember { mutableStateOf(false) }
    var checklistAdmissionDates by remember { mutableStateOf(false) }
    var checklistHostel by remember { mutableStateOf(false) }
    var checklistVisitedWebsite by remember { mutableStateOf(false) }

    var studentNotes by remember { mutableStateOf<List<CollegeStudentNote>>(emptyList()) }
    var newNoteText by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(ShortlistPriority.TARGET) }

    // Load initial checklist and notes from Room DB
    LaunchedEffect(college.id, studentProfile.studentId) {
        withContext(Dispatchers.IO) {
            val savedChecklist = db.collegeResearchChecklistDao().getChecklist(studentProfile.studentId, college.id)
            if (savedChecklist != null) {
                withContext(Dispatchers.Main) {
                    checklistCourses = savedChecklist.checkedCourses
                    checklistEligibility = savedChecklist.checkedEligibility
                    checklistFees = savedChecklist.checkedFees
                    checklistAdmissionDates = savedChecklist.checkedAdmissionDates
                    checklistHostel = savedChecklist.checkedHostel
                    checklistVisitedWebsite = savedChecklist.visitedOfficialWebsite
                }
            }

            db.collegeNoteDao().getNotesForCollege(studentProfile.studentId, college.id).collect { noteEntities ->
                val notes = if (noteEntities.isNotEmpty()) {
                    noteEntities.map { entity ->
                        CollegeStudentNote(
                            id = entity.id,
                            collegeId = entity.collegeId,
                            studentId = entity.studentId,
                            content = entity.content,
                            createdAt = entity.createdAt,
                            isPrivate = entity.isPrivate
                        )
                    }
                } else {
                    EducationCatalogRepository.defaultStudentNotes.filter { it.collegeId == college.id }
                }
                withContext(Dispatchers.Main) {
                    studentNotes = notes
                }
            }
        }
    }

    fun persistChecklist() {
        coroutineScope.launch(Dispatchers.IO) {
            db.collegeResearchChecklistDao().saveChecklist(
                CollegeResearchChecklistEntity(
                    collegeId = college.id,
                    studentId = studentProfile.studentId,
                    checkedCourses = checklistCourses,
                    checkedEligibility = checklistEligibility,
                    checkedFees = checklistFees,
                    checkedAdmissionDates = checklistAdmissionDates,
                    checkedHostel = checklistHostel,
                    visitedOfficialWebsite = checklistVisitedWebsite,
                    addedToShortlist = isSaved,
                    privateNotes = "",
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = college.shortName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${college.district}, Maharashtra",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showShortlistDialog = true }) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Shortlist College",
                            tint = if (isSaved) AccentSaffron else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(college.officialWebsite))
                                context.startActivity(intent)
                            } catch (_: Exception) {}
                        }
                    ) {
                        Icon(Icons.Default.Public, contentDescription = "Official Website")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header Match & Status Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = PrimaryBlue.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = college.collegeType,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryBlue),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            if (college.isAutonomous) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = AccentSaffron.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "Autonomous",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = AccentSaffron),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AccentGreen.copy(alpha = 0.15f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.Verified, contentDescription = "Verified", tint = AccentGreen, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "NAAC ${college.naacGrade}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = AccentGreen)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = college.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Affiliated to ${college.affiliation}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Match % Callout
                    Surface(
                        onClick = { showWhySheet = true },
                        shape = RoundedCornerShape(12.dp),
                        color = PrimaryBlue.copy(alpha = 0.1f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "🎯 ${matchResult.matchPercentage}% Match for You",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                )
                            }
                            Text(
                                text = "Why This College? >",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryBlue)
                            )
                        }
                    }
                }
            }

            // Scrollable Tab Row
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }

            // Tab Content
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedTab) {
                    0 -> { // Overview
                        item {
                            Text("About the Institution", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = college.description.ifEmpty { "Premier higher education institute in ${college.district} offering multidisciplinary degrees." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        item {
                            Text("Key Highlights & Metrics", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HighlightMetricCard(title = "Established", value = "${college.establishmentYear}", modifier = Modifier.weight(1f))
                                HighlightMetricCard(title = "Students", value = "${college.studentCapacity}", modifier = Modifier.weight(1f))
                                HighlightMetricCard(title = "Hostel", value = if (college.hostelAvailable) "Available" else "Nearby PGs", modifier = Modifier.weight(1f))
                            }
                        }

                        item {
                            Text("Campus Facilities", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                college.facilities.forEach { facility ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = "✓ $facility",
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Contact & Official Details", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("📍 ${college.location}, ${college.district} - ${college.pincode}", style = MaterialTheme.typography.bodySmall)
                                    Text("📞 ${college.officialContact}", style = MaterialTheme.typography.bodySmall)
                                    Text("✉️ ${college.officialEmail}", style = MaterialTheme.typography.bodySmall)
                                    Text("🌐 ${college.officialWebsite}", style = MaterialTheme.typography.bodySmall, color = PrimaryBlue)
                                }
                            }
                        }
                    }

                    1 -> { // Academics & Courses
                        item {
                            Text("Offered Academic Courses (${offeredCourses.size})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text("Verified curricula aligned with NEP 2020 and Maharashtra Universities Act.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        items(offeredCourses) { crs ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = crs.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = PrimaryBlue.copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                text = crs.degreeType,
                                                style = MaterialTheme.typography.labelSmall.copy(color = PrimaryBlue),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Department: ${crs.department}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Duration: ${crs.duration} • Level: ${crs.level.displayName}", style = MaterialTheme.typography.bodySmall)
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text("Eligibility: ${crs.eligibilitySummary}", style = MaterialTheme.typography.bodySmall)
                                            Text("Career Paths: ${crs.careerProspects.joinToString(", ")}", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> { // Admissions & CAP Rounds
                        item {
                            Text("Official Admission Intelligence", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text("Track centralized and institutional admission rounds with official dates.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        // Readiness summary
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (admissionReadiness.isEligible) AccentGreen.copy(alpha = 0.15f) else AccentSaffron.copy(alpha = 0.15f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "Your Admission Readiness: ${admissionReadiness.readinessPercentage}%",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = if (admissionReadiness.isEligible) AccentGreen else AccentSaffron)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    admissionReadiness.verifiedCriteria.forEach { crit ->
                                        Text("✓ $crit", style = MaterialTheme.typography.bodySmall)
                                    }
                                    admissionReadiness.pendingRequirements.forEach { req ->
                                        Text("⚠ $req", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }

                        items(admissionNotices) { adm ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = AccentSaffron.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = adm.capRoundStage,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = AccentSaffron),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Text(
                                            text = "Deadline: ${adm.deadlineDate}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFFE53935))
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(adm.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text("Entrance Requirement: ${adm.entranceRequirement}", style = MaterialTheme.typography.bodySmall)
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text("Required Documents:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                    adm.requiredDocuments.forEach { doc ->
                                        Text("• $doc", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = {
                                            try {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(adm.officialApplicationLink))
                                                context.startActivity(intent)
                                            } catch (_: Exception) {}
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Apply on Official Portal")
                                    }
                                }
                            }
                        }
                    }

                    3 -> { // Fees & NAAC Accreditation
                        item {
                            Text("Verified Fees & Government Concessions", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Estimated General Annual Fee Range", style = MaterialTheme.typography.labelMedium)
                                    Text(
                                        text = college.feeRange,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = AccentGreen)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("MahaDBT Concessions: 100% tuition reimbursement for SC/ST, 50% for OBC/EBC/EWS under Rajarshi Chhatrapati Shahu Maharaj scheme.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        item {
                            Text("Official Accreditation & Approvals", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("NAAC Grade", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                        Text("Grade ${college.naacGrade} (Verified)", style = MaterialTheme.typography.bodyMedium.copy(color = AccentGreen, fontWeight = FontWeight.Bold))
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("NBA Accreditation", style = MaterialTheme.typography.bodyMedium)
                                        Text(if (college.nbaAccredited) "Accredited ✓" else "Not Applicable", style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Regulatory Approval", style = MaterialTheme.typography.bodyMedium)
                                        Text(college.approvalAuthority, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }

                    4 -> { // My Research & Private Notes
                        item {
                            Text("College Research Checklist", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text("Track your personal research and preparation before applying.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    ChecklistRow("Checked academic courses and electives", checklistCourses) { checklistCourses = it }
                                    ChecklistRow("Checked eligibility and 12th cutoff rules", checklistEligibility) { checklistEligibility = it }
                                    ChecklistRow("Checked fee structure & MahaDBT concessions", checklistFees) { checklistFees = it }
                                    ChecklistRow("Checked admission dates & CAP rounds", checklistAdmissionDates) { checklistAdmissionDates = it }
                                    ChecklistRow("Checked hostel and accommodation options", checklistHostel) { checklistHostel = it }
                                    ChecklistRow("Visited official website / contacted college", checklistVisitedWebsite) { checklistVisitedWebsite = it }
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("My Private Notes", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                TextButton(onClick = { showAddNoteDialog = true }) {
                                    Text("+ Add Note")
                                }
                            }
                        }

                        if (studentNotes.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "No private notes added yet. Add reminders for campus visits, faculty interactions, or admission queries.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        } else {
                            items(studentNotes) { note ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(note.content, style = MaterialTheme.typography.bodyMedium)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Private • Just now", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                // Data Provenance Footer
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Data Provenance & Source Transparency", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Source: ${college.provenance.sourceName}", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp))
                            Text("Verification: ${college.verificationStatus} • Confidence: ${college.provenance.confidence}", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp))
                            Text("Last Verified: ${college.lastVerifiedAt}", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    // Why This College Sheet
    if (showWhySheet) {
        WhyThisCollegeSheet(
            college = college,
            matchResult = matchResult,
            onDismiss = { showWhySheet = false }
        )
    }

    // Shortlist Dialog with Priority Selection
    if (showShortlistDialog) {
        AlertDialog(
            onDismissRequest = { showShortlistDialog = false },
            title = { Text("Add to College Shortlist") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select shortlist category for ${college.shortName}:")
                    ShortlistPriority.values().forEach { priority ->
                        Surface(
                            onClick = { selectedPriority = priority },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedPriority == priority) PrimaryBlue.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (selectedPriority == priority) androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue) else null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(priority.displayName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                if (selectedPriority == priority) {
                                    Icon(Icons.Default.Check, contentDescription = "Selected", tint = PrimaryBlue)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onToggleSave(college.id)
                        showShortlistDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Save to Shortlist")
                }
            },
            dismissButton = {
                TextButton(onClick = { showShortlistDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Add Note Dialog
    if (showAddNoteDialog) {
        AlertDialog(
            onDismissRequest = { showAddNoteDialog = false },
            title = { Text("Add Private Note") },
            text = {
                OutlinedTextField(
                    value = newNoteText,
                    onValueChange = { newNoteText = it },
                    placeholder = { Text("e.g. Inquire about B.Sc CS hostel seats on Monday") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newNoteText.trim().isNotEmpty()) {
                            val note = CollegeStudentNote(
                                collegeId = college.id,
                                studentId = studentProfile.studentId,
                                content = newNoteText.trim()
                            )
                            studentNotes = listOf(note) + studentNotes
                            newNoteText = ""
                        }
                        showAddNoteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Add Note")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddNoteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun HighlightMetricCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
private fun ChecklistRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = PrimaryBlue)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
    }
}
