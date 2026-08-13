package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import kotlinx.coroutines.launch
import com.example.data.models.College
import com.example.data.models.Opportunity
import com.example.data.models.Scholarship
import com.example.data.models.SearchResultType
import com.example.data.models.StudentProfile
import com.example.data.repository.StudentRepository
import com.example.services.network.NetworkMonitor
import com.example.services.network.NetworkState
import com.example.ui.components.*
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SophisticatedDarkNavBg

enum class NavigationTab(val title: String) {
    OVERVIEW("Home"),
    FOR_YOU("For You"),
    EXPLORE("Explore"),
    MY_JOURNEY("My Journey"),
    OPPORTUNITIES("Opportunities"),
    MORE("More"),
    // Secondary destinations accessible via More or shortcuts
    MY_COLLEGE("My Feed"),
    SCHOLARSHIPS("Scholarships"),
    COLLEGES("Colleges"),
    EARN_LEARN("Earn & Learn"),
    SKILLS("Skills"),
    DEADLINES("Deadlines"),
    PROFILE("Profile"),
    UNIFIED_SEARCH("Search"),
    OPPORTUNITY_PREFERENCES("Opportunity Preferences"),
    NOTIFICATION_PREFERENCES("Notification Preferences"),
    SKILL_EXPLORER("Skill Explorer"),
    CAREER_INTELLIGENCE("Career Intelligence"),
    UNIFIED_CALENDAR("Calendar"),
    RESUME_BUILDER("Resume Builder"),
    MY_PROGRESS("Progress"),
    APPLICATION_DETAIL("Application Detail")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    deepLinkType: String? = null,
    deepLinkId: String? = null
) {
    val context = LocalContext.current
    val networkMonitor = remember { NetworkMonitor(context) }
    val networkState by networkMonitor.networkState.collectAsState()

    val repository = remember { StudentRepository() }

    var studentProfile by remember { mutableStateOf(repository.getStudentProfile()) }
    var scholarships by remember { mutableStateOf(repository.getScholarships()) }
    var colleges by remember { mutableStateOf(repository.getColleges()) }
    var opportunities by remember { mutableStateOf(repository.getOpportunities()) }
    var skillCourses by remember { mutableStateOf(repository.getSkillCourses()) }

    var savedScholarshipIds by remember { mutableStateOf(setOf("sch_1", "sch_2")) }
    var savedCollegeIds by remember { mutableStateOf(setOf("col_1")) }
    var savedOpportunityIds by remember { mutableStateOf(setOf("opp_1")) }
    var reminderScholarshipIds by remember { mutableStateOf(setOf("sch_1")) }

    var currentTab by remember { mutableStateOf(NavigationTab.FOR_YOU) }
    var isDarkTheme by remember { mutableStateOf(true) }

    // Phase 8 State & Engines
    var selectedScholarshipDetail by remember { mutableStateOf<Scholarship?>(null) }
    var selectedCollegeDetail by remember { mutableStateOf<College?>(null) }
    var selectedOpportunityDetail by remember { mutableStateOf<Opportunity?>(null) }
    var compareCollegesList by remember { mutableStateOf<List<College>?>(null) }

    var studentJourneys by remember {
        mutableStateOf(
            listOf(
                com.example.data.models.StudentApplicationJourney(
                    id = "j_1",
                    studentId = studentProfile.studentId,
                    opportunityId = "sch_1",
                    opportunityTitle = "Rajarshi Chhatrapati Shahu Maharaj Merit Scholarship",
                    opportunityType = com.example.data.models.JourneyCategory.SCHOLARSHIP,
                    organizationName = "Higher & Technical Education Dept, GoM",
                    status = com.example.data.models.ApplicationJourneyStatus.PREPARING,
                    deadline = "25 Aug 2026",
                    isActionRequired = true,
                    completionPercentage = 75,
                    notes = "Reference No: MH-SCH-2026-8812. Income certificate uploaded."
                ),
                com.example.data.models.StudentApplicationJourney(
                    id = "j_2",
                    studentId = studentProfile.studentId,
                    opportunityId = "opp_1",
                    opportunityTitle = "Junior Cybersecurity Analyst Internship",
                    opportunityType = com.example.data.models.JourneyCategory.INTERNSHIP,
                    organizationName = "CyberShield India (Pune District)",
                    status = com.example.data.models.ApplicationJourneyStatus.INTERVIEW,
                    deadline = "30 Aug 2026",
                    isActionRequired = true,
                    completionPercentage = 85,
                    nextActionDate = "28 Aug 2026"
                ),
                com.example.data.models.StudentApplicationJourney(
                    id = "j_3",
                    studentId = studentProfile.studentId,
                    opportunityId = "opp_2",
                    opportunityTitle = "State Digital Agri-Tech Project Assistant",
                    opportunityType = com.example.data.models.JourneyCategory.JOB,
                    organizationName = "Dept of Rural Development, Maharashtra",
                    status = com.example.data.models.ApplicationJourneyStatus.SUBMITTED,
                    deadline = "15 Sep 2026",
                    isActionRequired = false,
                    completionPercentage = 100,
                    resultDate = "01 Oct 2026"
                )
            )
        )
    }

    var selectedJourney by remember { mutableStateOf<com.example.data.models.StudentApplicationJourney?>(null) }

    var studentSkills by remember {
        mutableStateOf(
            listOf(
                com.example.data.models.StudentSkillItem(
                    studentId = studentProfile.studentId,
                    skillName = "Linux Administration",
                    category = "Technology",
                    domain = "Cybersecurity",
                    proficiency = com.example.data.models.SkillProficiencyLevel.INTERMEDIATE
                ),
                com.example.data.models.StudentSkillItem(
                    studentId = studentProfile.studentId,
                    skillName = "Python Programming",
                    category = "Technology",
                    domain = "Software Development",
                    proficiency = com.example.data.models.SkillProficiencyLevel.ADVANCED
                ),
                com.example.data.models.StudentSkillItem(
                    studentId = studentProfile.studentId,
                    skillName = "SQL & Database Design",
                    category = "Technology",
                    domain = "Data Science & AI",
                    proficiency = com.example.data.models.SkillProficiencyLevel.INTERMEDIATE
                )
            )
        )
    }

    var careerProfile by remember {
        mutableStateOf(
            com.example.data.models.StudentCareerProfile(
                studentId = studentProfile.studentId,
                careerGoals = listOf("Cybersecurity Analyst", "Cloud Computing"),
                targetRoles = listOf("Junior Security Analyst", "Linux System Administrator"),
                targetIndustries = listOf("IT Services", "Government Tech"),
                preferredLocations = listOf("Pune", "Mumbai", "Remote")
            )
        )
    }

    var studentResumes by remember {
        mutableStateOf(
            listOf(
                com.example.data.models.ResumeProfile(
                    studentId = studentProfile.studentId,
                    title = "Cybersecurity Targeted Resume",
                    fullName = studentProfile.name,
                    email = studentProfile.email,
                    phone = studentProfile.mobile,
                    location = "${studentProfile.district}, Maharashtra",
                    careerObjective = "Targeting an entry-level position in Cybersecurity and Network Defense.",
                    educationSummary = "${studentProfile.currentCourse} (${studentProfile.currentCollege})",
                    selectedSkills = listOf("Linux Administration", "Python Programming", "Network Security"),
                    projectsText = "1. Student Portal Android App - Kotlin & Jetpack Compose\n2. Network Traffic Analyzer - Python Scapy",
                    certificationsText = "NPTEL Certificate in Computer Networks",
                    experienceText = "Academic Projects & College Technical Club Coordinator"
                )
            )
        )
    }

    var calendarEvents by remember {
        mutableStateOf(
            listOf(
                com.example.data.models.StudentCalendarEvent(
                    studentId = studentProfile.studentId,
                    title = "Rajarshi Shahu Maharaj Scholarship Due",
                    category = com.example.data.models.CalendarEventType.SCHOLARSHIP,
                    dateIso = "2026-08-25",
                    isUrgent = true
                ),
                com.example.data.models.StudentCalendarEvent(
                    studentId = studentProfile.studentId,
                    title = "CyberShield Technical Interview",
                    category = com.example.data.models.CalendarEventType.INTERVIEW,
                    dateIso = "2026-08-28",
                    isUrgent = true
                ),
                com.example.data.models.StudentCalendarEvent(
                    studentId = studentProfile.studentId,
                    title = "SPPU Mid-Semester Practical Exam",
                    category = com.example.data.models.CalendarEventType.EXAM,
                    dateIso = "2026-08-28",
                    isUrgent = true,
                    isConflict = true,
                    conflictNotes = "Collision with CyberShield Interview on 2026-08-28!"
                )
            )
        )
    }

    var applicationNotesMap by remember {
        mutableStateOf(
            mapOf(
                "j_1" to listOf(
                    com.example.data.models.ApplicationNote(
                        applicationId = "j_1",
                        studentId = studentProfile.studentId,
                        content = "MahAadhaar portal verification code generated: #MH8812."
                    )
                )
            )
        )
    }

    // Deep link handling
    LaunchedEffect(deepLinkType, deepLinkId) {
        if (!deepLinkType.isNullOrEmpty()) {
            when (deepLinkType.uppercase()) {
                "SCHOLARSHIP", "SCHOLARSHIP_MATCH" -> {
                    currentTab = NavigationTab.SCHOLARSHIPS
                    scholarships.find { it.id == deepLinkId }?.let { selectedScholarshipDetail = it }
                }
                "NOTICE", "COLLEGE_NOTICE" -> currentTab = NavigationTab.MY_COLLEGE
                "JOB", "OPPORTUNITY" -> currentTab = NavigationTab.OPPORTUNITIES
                "DEADLINE" -> currentTab = NavigationTab.DEADLINES
                else -> currentTab = NavigationTab.DEADLINES
            }
        }
    }

    // Navigation Drawer State
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    // Dialog & Modal States
    var showMitraAiDialog by remember { mutableStateOf(false) }
    var showOnboardingWizard by remember { mutableStateOf(false) }
    var showGlobalSearchDialog by remember { mutableStateOf(false) }
    var showPostOpportunityDialog by remember { mutableStateOf(false) }

    AppSidebarDrawer(
        studentProfile = studentProfile,
        drawerState = drawerState,
        onCloseDrawer = {
            coroutineScope.launch { drawerState.close() }
        },
        onNavigateToTab = { tabName ->
            try {
                currentTab = NavigationTab.valueOf(tabName)
            } catch (e: Exception) {
                currentTab = NavigationTab.OVERVIEW
            }
        },
        onOpenMitraAi = { showMitraAiDialog = true }
    ) {
        Scaffold(
            topBar = {
                Column {
                    HeaderBar(
                        title = "MSC",
                        locationDistrict = studentProfile.district,
                        locationTaluka = studentProfile.taluka,
                        unreadCount = 3,
                        isDarkTheme = isDarkTheme,
                        onSearchClick = { showGlobalSearchDialog = true },
                        onLocationClick = { showOnboardingWizard = true },
                        onNotificationClick = { currentTab = NavigationTab.DEADLINES },
                        onThemeToggle = { isDarkTheme = !isDarkTheme },
                        onProfileClick = { currentTab = NavigationTab.PROFILE },
                        onMenuToggle = {
                            coroutineScope.launch { drawerState.open() }
                        }
                    )
                    OfflineBanner(networkState = networkState)
                }
            },
        bottomBar = {
            NavigationBar(
                containerColor = SophisticatedDarkNavBg,
                contentColor = PrimaryBlue,
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("bottom_navigation_bar")
            ) {
                NavigationBarItem(
                    selected = currentTab == NavigationTab.FOR_YOU,
                    onClick = { currentTab = NavigationTab.FOR_YOU },
                    icon = { Icon(if (currentTab == NavigationTab.FOR_YOU) Icons.Default.AutoAwesome else Icons.Outlined.AutoAwesome, contentDescription = "For You") },
                    label = { Text("For You", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_for_you")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.EXPLORE,
                    onClick = { currentTab = NavigationTab.EXPLORE },
                    icon = { Icon(if (currentTab == NavigationTab.EXPLORE) Icons.Default.Explore else Icons.Outlined.Explore, contentDescription = "Explore") },
                    label = { Text("Explore", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_explore")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.MY_JOURNEY,
                    onClick = { currentTab = NavigationTab.MY_JOURNEY },
                    icon = { Icon(if (currentTab == NavigationTab.MY_JOURNEY) Icons.Default.Map else Icons.Outlined.Map, contentDescription = "My Journey") },
                    label = { Text("My Journey", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_my_journey")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.OPPORTUNITIES,
                    onClick = { currentTab = NavigationTab.OPPORTUNITIES },
                    icon = { Icon(if (currentTab == NavigationTab.OPPORTUNITIES) Icons.Default.Work else Icons.Outlined.Work, contentDescription = "Opportunities") },
                    label = { Text("Opportunities", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_opportunities")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.MORE,
                    onClick = { currentTab = NavigationTab.MORE },
                    icon = { Icon(if (currentTab == NavigationTab.MORE) Icons.Default.Menu else Icons.Outlined.Menu, contentDescription = "More") },
                    label = { Text("More", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_more")
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showMitraAiDialog = true },
                containerColor = PrimaryBlue,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("mitra_fab_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "Mitra AI", tint = AccentSaffron)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Mitra AI", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (currentTab) {
                NavigationTab.OVERVIEW -> OverviewScreen(
                    profile = studentProfile,
                    scholarships = scholarships,
                    opportunities = opportunities,
                    savedCount = savedScholarshipIds.size + savedCollegeIds.size + savedOpportunityIds.size,
                    onNavigateToScholarships = { currentTab = NavigationTab.SCHOLARSHIPS },
                    onNavigateToColleges = { currentTab = NavigationTab.COLLEGES },
                    onNavigateToEarnLearn = { currentTab = NavigationTab.EARN_LEARN },
                    onNavigateToSkills = { currentTab = NavigationTab.SKILLS },
                    onNavigateToDeadlines = { currentTab = NavigationTab.DEADLINES },
                    onNavigateToProfile = { currentTab = NavigationTab.PROFILE },
                    onNavigateToMyCollege = { currentTab = NavigationTab.MY_COLLEGE },
                    onOpenMitraAi = { showMitraAiDialog = true },
                    onSelectScholarship = { selectedScholarshipDetail = it },
                    onSelectOpportunity = { selectedOpportunityDetail = it }
                )

                NavigationTab.FOR_YOU -> ForYouScreen(
                    onOpenMitraAi = { showMitraAiDialog = true }
                )

                NavigationTab.EXPLORE -> ExploreScreen(
                    onNavigateToSearch = { currentTab = NavigationTab.UNIFIED_SEARCH },
                    onSelectScholarship = { selectedScholarshipDetail = it },
                    onSelectCollege = { selectedCollegeDetail = it }
                )

                NavigationTab.OPPORTUNITIES -> OpportunitiesScreen(
                    onNavigateToPreferences = { currentTab = NavigationTab.OPPORTUNITY_PREFERENCES },
                    onNavigateToSearch = { currentTab = NavigationTab.UNIFIED_SEARCH }
                )

                NavigationTab.MORE -> MoreScreen(
                    studentProfile = studentProfile,
                    onNavigateToMyCollege = { currentTab = NavigationTab.MY_COLLEGE },
                    onNavigateToAcademicProfile = { currentTab = NavigationTab.PROFILE },
                    onNavigateToSkills = { currentTab = NavigationTab.SKILL_EXPLORER },
                    onNavigateToDeadlines = { currentTab = NavigationTab.DEADLINES },
                    onNavigateToSearch = { currentTab = NavigationTab.UNIFIED_SEARCH },
                    onNavigateToOpportunityPreferences = { currentTab = NavigationTab.OPPORTUNITY_PREFERENCES },
                    onNavigateToNotificationPreferences = { currentTab = NavigationTab.NOTIFICATION_PREFERENCES },
                    onNavigateToMitraAi = { showMitraAiDialog = true },
                    onNavigateToProfile = { currentTab = NavigationTab.PROFILE }
                )

                NavigationTab.UNIFIED_SEARCH -> UnifiedSearchScreen(
                    onDismiss = { currentTab = NavigationTab.OVERVIEW },
                    onSelectResult = { res ->
                        when (res.resultType) {
                            SearchResultType.GOVERNMENT_SCHOLARSHIP -> {
                                scholarships.find { it.id == res.id }?.let { selectedScholarshipDetail = it }
                            }
                            SearchResultType.COLLEGE -> {
                                colleges.find { it.id == res.id }?.let { selectedCollegeDetail = it }
                            }
                            else -> {}
                        }
                    }
                )

                NavigationTab.OPPORTUNITY_PREFERENCES -> OpportunityPreferencesScreen(
                    onBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.NOTIFICATION_PREFERENCES -> NotificationPreferencesScreen(
                    onBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.SKILL_EXPLORER -> SkillExplorerScreen(
                    onBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.MY_COLLEGE -> MyCollegeIntelligenceScreen(
                    onOpenMitraAi = { showMitraAiDialog = true }
                )

                NavigationTab.SCHOLARSHIPS -> ScholarshipScreen(
                    scholarships = scholarships,
                    savedScholarshipIds = savedScholarshipIds,
                    reminderScholarshipIds = reminderScholarshipIds,
                    onToggleSave = { id ->
                        savedScholarshipIds = if (savedScholarshipIds.contains(id)) savedScholarshipIds - id else savedScholarshipIds + id
                    },
                    onToggleReminder = { id ->
                        reminderScholarshipIds = if (reminderScholarshipIds.contains(id)) reminderScholarshipIds - id else reminderScholarshipIds + id
                    },
                    onSelectScholarship = { selectedScholarshipDetail = it }
                )

                NavigationTab.COLLEGES -> CollegeExplorerScreen(
                    colleges = colleges,
                    savedCollegeIds = savedCollegeIds,
                    onToggleSave = { id ->
                        savedCollegeIds = if (savedCollegeIds.contains(id)) savedCollegeIds - id else savedCollegeIds + id
                    },
                    onSelectCollege = { selectedCollegeDetail = it },
                    onOpenCompare = { compareCollegesList = it }
                )

                NavigationTab.EARN_LEARN -> EarnLearnScreen(
                    opportunities = opportunities,
                    savedOpportunityIds = savedOpportunityIds,
                    onToggleSave = { id ->
                        savedOpportunityIds = if (savedOpportunityIds.contains(id)) savedOpportunityIds - id else savedOpportunityIds + id
                    },
                    onSelectOpportunity = { selectedOpportunityDetail = it },
                    onOpenPostDialog = { showPostOpportunityDialog = true }
                )

                NavigationTab.SKILLS -> SkillCareerScreen(
                    profile = studentProfile,
                    skillCourses = skillCourses,
                    onOpenMitraAi = { showMitraAiDialog = true }
                )

                NavigationTab.DEADLINES -> DeadlinesScreen(
                    scholarships = scholarships,
                    reminderScholarshipIds = reminderScholarshipIds,
                    onToggleReminder = { id ->
                        reminderScholarshipIds = if (reminderScholarshipIds.contains(id)) reminderScholarshipIds - id else reminderScholarshipIds + id
                    },
                    onSelectScholarship = { selectedScholarshipDetail = it }
                )

                NavigationTab.MY_JOURNEY -> MyJourneyScreen(
                    journeys = studentJourneys,
                    onSelectJourney = { journey ->
                        selectedJourney = journey
                        currentTab = NavigationTab.APPLICATION_DETAIL
                    },
                    onOpenCalendarClick = { currentTab = NavigationTab.UNIFIED_CALENDAR },
                    onOpenCareerClick = { currentTab = NavigationTab.CAREER_INTELLIGENCE },
                    onOpenResumeClick = { currentTab = NavigationTab.RESUME_BUILDER },
                    onOpenProgressClick = { currentTab = NavigationTab.MY_PROGRESS }
                )

                NavigationTab.APPLICATION_DETAIL -> {
                    selectedJourney?.let { journey ->
                        ApplicationDetailJourneyScreen(
                            journey = journey,
                            profile = studentProfile,
                            userDocuments = emptyList<com.example.data.models.StudentDocument>(),
                            notes = applicationNotesMap[journey.id] ?: emptyList(),
                            onBackClick = { currentTab = NavigationTab.MY_JOURNEY },
                            onStatusChange = { newStatus ->
                                studentJourneys = studentJourneys.map {
                                    if (it.id == journey.id) it.copy(status = newStatus, updatedAt = System.currentTimeMillis()) else it
                                }
                                selectedJourney = selectedJourney?.copy(status = newStatus)
                            },
                            onAddNote = { noteContent ->
                                val newNote = com.example.data.models.ApplicationNote(
                                    applicationId = journey.id,
                                    studentId = studentProfile.studentId,
                                    content = noteContent
                                )
                                val currentNotes = applicationNotesMap[journey.id] ?: emptyList()
                                applicationNotesMap = applicationNotesMap + (journey.id to (currentNotes + newNote))
                            },
                            onOpenDocumentVault = { currentTab = NavigationTab.PROFILE }
                        )
                    } ?: run {
                        currentTab = NavigationTab.MY_JOURNEY
                    }
                }

                NavigationTab.UNIFIED_CALENDAR -> UnifiedCalendarScreen(
                    events = calendarEvents,
                    onBackClick = { currentTab = NavigationTab.MY_JOURNEY }
                )

                NavigationTab.CAREER_INTELLIGENCE -> CareerIntelligenceScreen(
                    careerProfile = careerProfile,
                    studentSkills = studentSkills,
                    onAddSkill = { skillName, cat, dom ->
                        val newItem = com.example.data.models.StudentSkillItem(
                            studentId = studentProfile.studentId,
                            skillName = skillName,
                            category = cat,
                            domain = dom
                        )
                        studentSkills = studentSkills + newItem
                    },
                    onBackClick = { currentTab = NavigationTab.MY_JOURNEY }
                )

                NavigationTab.RESUME_BUILDER -> ResumeBuilderScreen(
                    resumes = studentResumes,
                    studentProfile = studentProfile,
                    onSaveResume = { updatedResume ->
                        studentResumes = listOf(updatedResume)
                    },
                    onBackClick = { currentTab = NavigationTab.MY_JOURNEY }
                )

                NavigationTab.MY_PROGRESS -> MyProgressScreen(
                    studentProfile = studentProfile,
                    careerProfile = careerProfile,
                    studentSkills = studentSkills,
                    journeys = studentJourneys,
                    resumes = studentResumes,
                    onBackClick = { currentTab = NavigationTab.MY_JOURNEY }
                )

                NavigationTab.PROFILE -> ProfileJourneyScreen(
                    profile = studentProfile,
                    onOpenOnboarding = { showOnboardingWizard = true },
                    onUpdateProfile = { updated -> studentProfile = updated }
                )
            }
        }
    }

    // Modal Dialogs
    if (showMitraAiDialog) {
        MitraAssistantDialog(
            profile = studentProfile,
            onDismiss = { showMitraAiDialog = false }
        )
    }

    if (showOnboardingWizard) {
        OnboardingWizardDialog(
            initialProfile = studentProfile,
            onDismiss = { showOnboardingWizard = false },
            onCompleteOnboarding = { updated -> studentProfile = updated }
        )
    }

    if (showGlobalSearchDialog) {
        GlobalSearchDialog(
            scholarships = scholarships,
            colleges = colleges,
            opportunities = opportunities,
            onDismiss = { showGlobalSearchDialog = false },
            onSelectScholarship = {
                showGlobalSearchDialog = false
                selectedScholarshipDetail = it
            },
            onSelectCollege = {
                showGlobalSearchDialog = false
                selectedCollegeDetail = it
            },
            onSelectOpportunity = {
                showGlobalSearchDialog = false
                selectedOpportunityDetail = it
            }
        )
    }

    if (showPostOpportunityDialog) {
        PostOpportunityDialog(
            onDismiss = { showPostOpportunityDialog = false },
            onPost = { newOpp -> opportunities = listOf(newOpp) + opportunities }
        )
    }

    selectedScholarshipDetail?.let { sch ->
        ScholarshipDetailDialog(
            scholarship = sch,
            isSaved = savedScholarshipIds.contains(sch.id),
            isReminded = reminderScholarshipIds.contains(sch.id),
            onToggleSave = { id ->
                savedScholarshipIds = if (savedScholarshipIds.contains(id)) savedScholarshipIds - id else savedScholarshipIds + id
            },
            onToggleReminder = { id ->
                reminderScholarshipIds = if (reminderScholarshipIds.contains(id)) reminderScholarshipIds - id else reminderScholarshipIds + id
            },
            onDismiss = { selectedScholarshipDetail = null }
        )
    }

    selectedCollegeDetail?.let { col ->
        CollegeDetailDialog(
            college = col,
            isSaved = savedCollegeIds.contains(col.id),
            onToggleSave = { id ->
                savedCollegeIds = if (savedCollegeIds.contains(id)) savedCollegeIds - id else savedCollegeIds + id
            },
            onDismiss = { selectedCollegeDetail = null }
        )
    }

    selectedOpportunityDetail?.let { opp ->
        OpportunityDetailDialog(
            opportunity = opp,
            isSaved = savedOpportunityIds.contains(opp.id),
            onToggleSave = { id ->
                savedOpportunityIds = if (savedOpportunityIds.contains(id)) savedOpportunityIds - id else savedOpportunityIds + id
            },
            onDismiss = { selectedOpportunityDetail = null }
        )
    }

    compareCollegesList?.let { cols ->
        CollegeCompareDialog(
            colleges = cols,
            onDismiss = { compareCollegesList = null }
        )
    }
    }
}
