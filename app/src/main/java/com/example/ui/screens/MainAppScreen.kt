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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.College
import com.example.data.models.Opportunity
import com.example.data.models.Scholarship
import com.example.data.models.StudentProfile
import com.example.data.repository.StudentRepository
import com.example.ui.components.*
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SophisticatedDarkNavBg

enum class NavigationTab(val title: String) {
    OVERVIEW("Home"),
    MY_COLLEGE("My Feed"),
    SCHOLARSHIPS("Scholarships"),
    COLLEGES("Colleges"),
    EARN_LEARN("Earn & Learn"),
    SKILLS("Skills & Career"),
    DEADLINES("Deadlines"),
    PROFILE("Profile")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen() {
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

    var currentTab by remember { mutableStateOf(NavigationTab.OVERVIEW) }
    var isDarkTheme by remember { mutableStateOf(true) }

    // Dialog & Modal States
    var showMitraAiDialog by remember { mutableStateOf(false) }
    var showOnboardingWizard by remember { mutableStateOf(false) }
    var showGlobalSearchDialog by remember { mutableStateOf(false) }
    var showPostOpportunityDialog by remember { mutableStateOf(false) }

    var selectedScholarshipDetail by remember { mutableStateOf<Scholarship?>(null) }
    var selectedCollegeDetail by remember { mutableStateOf<College?>(null) }
    var selectedOpportunityDetail by remember { mutableStateOf<Opportunity?>(null) }
    var compareCollegesList by remember { mutableStateOf<List<College>?>(null) }

    Scaffold(
        topBar = {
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
                onMenuToggle = { showMitraAiDialog = true }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SophisticatedDarkNavBg,
                contentColor = PrimaryBlue,
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("bottom_navigation_bar")
            ) {
                NavigationBarItem(
                    selected = currentTab == NavigationTab.OVERVIEW,
                    onClick = { currentTab = NavigationTab.OVERVIEW },
                    icon = { Icon(if (currentTab == NavigationTab.OVERVIEW) Icons.Default.Home else Icons.Outlined.Home, contentDescription = "Home") },
                    label = { Text("Home", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_home")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.MY_COLLEGE,
                    onClick = { currentTab = NavigationTab.MY_COLLEGE },
                    icon = { Icon(if (currentTab == NavigationTab.MY_COLLEGE) Icons.Default.DynamicFeed else Icons.Outlined.DynamicFeed, contentDescription = "My Feed") },
                    label = { Text("My Feed", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_my_college")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.SCHOLARSHIPS,
                    onClick = { currentTab = NavigationTab.SCHOLARSHIPS },
                    icon = { Icon(if (currentTab == NavigationTab.SCHOLARSHIPS) Icons.Default.School else Icons.Outlined.School, contentDescription = "Scholarships") },
                    label = { Text("Scholarships", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_scholarships")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.COLLEGES,
                    onClick = { currentTab = NavigationTab.COLLEGES },
                    icon = { Icon(if (currentTab == NavigationTab.COLLEGES) Icons.Default.AccountBalance else Icons.Outlined.AccountBalance, contentDescription = "Colleges") },
                    label = { Text("Colleges", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_colleges")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.EARN_LEARN,
                    onClick = { currentTab = NavigationTab.EARN_LEARN },
                    icon = { Icon(if (currentTab == NavigationTab.EARN_LEARN) Icons.Default.Work else Icons.Outlined.Work, contentDescription = "Earn & Learn") },
                    label = { Text("Earn&Learn", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_earn_learn")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.DEADLINES,
                    onClick = { currentTab = NavigationTab.DEADLINES },
                    icon = { Icon(if (currentTab == NavigationTab.DEADLINES) Icons.Default.CalendarMonth else Icons.Outlined.CalendarMonth, contentDescription = "Deadlines") },
                    label = { Text("Deadlines", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_deadlines")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.PROFILE,
                    onClick = { currentTab = NavigationTab.PROFILE },
                    icon = { Icon(if (currentTab == NavigationTab.PROFILE) Icons.Default.Person else Icons.Outlined.Person, contentDescription = "Profile") },
                    label = { Text("Profile", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_profile")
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
