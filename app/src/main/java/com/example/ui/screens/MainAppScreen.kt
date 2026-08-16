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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.example.data.models.*
import com.example.data.repository.OrganizationRepository
import com.example.data.repository.StudentRepository
import com.example.services.mode.AccountRoleMode
import com.example.services.mode.AppModeManager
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
    APPLICATION_DETAIL("Application Detail"),
    ORGANIZATIONS("Verified Organizations"),
    ORGANIZATION_WORKSPACE("Organization Workspace"),
    SAFETY_CENTER("Safety Center"),
    PLATFORM_ADMIN("Platform Admin"),
    APPLICATION_MESSAGING("Messages"),
    TRUSTED_OPPORTUNITY_PREFERENCES("Job Preferences"),
    INTELLIGENCE_EXPLORER("Intelligence"),
    INTELLIGENCE_PREFERENCES("Intelligence Preferences"),
    DATA_NETWORK_HUB("Data Network Hub"),
    ACCOUNT_SECURITY("Account Security"),
    PRIVACY_CONTROL("Privacy Control"),
    SECURITY_OPERATIONS("Security Operations"),
    PLATFORM_HEALTH("Platform Operations Center"),
    PERFORMANCE_SETTINGS("Data Saver & Performance"),
    AI_COPILOT("Mitra AI Copilot"),
    APPEARANCE("Appearance & Themes"),
    ABOUT_MSC("About MSC & Creator")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    deepLinkType: String? = null,
    deepLinkId: String? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val authService = remember { com.example.services.auth.DefaultAuthService(context) }
    val authState by authService.authState.collectAsState()

    val networkMonitor = remember { NetworkMonitor(context) }
    val networkState by networkMonitor.networkState.collectAsState()

    val repository = remember { StudentRepository() }
    val orgRepository = remember { OrganizationRepository() }
    val trustedRepository = remember { com.example.data.repository.TrustedOpportunityRepository.getInstance(context) }
    val realWorldIngestionPipeline = remember { com.example.services.ingestion.RealWorldDataIngestionPipeline() }
    val platformSecurityRepository = remember { com.example.services.security.PlatformSecurityRepository() }
    val productionOpsRepository = remember { com.example.services.performance.ProductionOperationsRepository.getInstance(context) }

    var studentProfile by remember { mutableStateOf(repository.getStudentProfile()) }
    var scholarships by remember { mutableStateOf(repository.getScholarships()) }
    var colleges by remember { mutableStateOf(repository.getColleges()) }
    var opportunities by remember { mutableStateOf(repository.getOpportunities()) }
    var skillCourses by remember { mutableStateOf(repository.getSkillCourses()) }

    // Phase 10: Verified Organization Network State
    var organizations by remember { mutableStateOf(orgRepository.getOrganizations()) }
    var activeOrgId by remember { mutableStateOf(AppModeManager.activeOrganizationId ?: "org_cummins_pune") }
    val activeOrganization = remember(organizations, activeOrgId) {
        organizations.find { it.id == activeOrgId } ?: organizations.first()
    }
    var orgApplications by remember { mutableStateOf(orgRepository.getApplications(activeOrgId)) }
    var orgMembers by remember { mutableStateOf(orgRepository.getMembers(activeOrgId)) }
    var orgAuditLogs by remember { mutableStateOf(orgRepository.getAuditLogs(activeOrgId)) }

    // Dialog & Flow States for Phase 10
    var showAccountModeSwitcher by remember { mutableStateOf(false) }
    var showOrgPublisherWizard by remember { mutableStateOf(false) }
    var showOrgApplicationsInbox by remember { mutableStateOf(false) }
    var showOrgTeamManagement by remember { mutableStateOf(false) }
    var showOrgOnboarding by remember { mutableStateOf(false) }
    var selectedOrgProfile by remember { mutableStateOf<Organization?>(null) }
    var opportunityForConsentApply by remember { mutableStateOf<Opportunity?>(null) }
    var opportunityForReport by remember { mutableStateOf<Opportunity?>(null) }

    var savedScholarshipIds by remember { mutableStateOf(setOf<String>()) }
    var savedCollegeIds by remember { mutableStateOf(setOf<String>()) }
    var savedOpportunityIds by remember { mutableStateOf(setOf<String>()) }
    var reminderScholarshipIds by remember { mutableStateOf(setOf<String>()) }

    var currentTab by remember { mutableStateOf(NavigationTab.FOR_YOU) }
    var isDarkTheme by remember { mutableStateOf(true) }

    // Navigation Drawer State
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    // Dialog & Modal States
    var showMitraAiDialog by remember { mutableStateOf(false) }
    var showOnboardingWizard by remember { mutableStateOf(false) }
    var showGlobalSearchDialog by remember { mutableStateOf(false) }
    var showPostOpportunityDialog by remember { mutableStateOf(false) }

    // Phase 8 State & Engines
    var selectedScholarshipDetail by remember { mutableStateOf<Scholarship?>(null) }
    var selectedCollegeDetail by remember { mutableStateOf<College?>(null) }
    var selectedOpportunityDetail by remember { mutableStateOf<Opportunity?>(null) }
    var compareCollegesList by remember { mutableStateOf<List<College>?>(null) }

    var studentJourneys by remember { mutableStateOf<List<com.example.data.models.StudentApplicationJourney>>(emptyList()) }
    var selectedJourney by remember { mutableStateOf<com.example.data.models.StudentApplicationJourney?>(null) }
    var studentSkills by remember { mutableStateOf<List<com.example.data.models.StudentSkillItem>>(emptyList()) }

    var careerProfile by remember {
        mutableStateOf(
            com.example.data.models.StudentCareerProfile(
                studentId = studentProfile.studentId,
                careerGoals = emptyList(),
                targetRoles = emptyList(),
                targetIndustries = emptyList(),
                preferredLocations = listOf("Maharashtra")
            )
        )
    }

    var studentResumes by remember { mutableStateOf<List<com.example.data.models.ResumeProfile>>(emptyList()) }
    var calendarEvents by remember { mutableStateOf<List<com.example.data.models.StudentCalendarEvent>>(emptyList()) }
    var applicationNotesMap by remember { mutableStateOf<Map<String, List<com.example.data.models.ApplicationNote>>>(emptyMap()) }

    // Sync profile with authenticated user when auth state changes
    LaunchedEffect(authState) {
        val auth = authState
        if (auth is AuthState.Authenticated) {
            val user = auth.user
            platformSecurityRepository.sessionManager.initializeSessionForUser(user.id)
            if (studentProfile.name.isBlank() || studentProfile.email.isBlank()) {
                val updated = studentProfile.copy(
                    studentId = user.id,
                    name = user.fullName,
                    email = user.email
                )
                studentProfile = updated
                repository.updateProfile(updated)
            }
            val isProfileIncomplete = studentProfile.name.isBlank() || 
                studentProfile.name.contains("@") || 
                studentProfile.name.startsWith("guest.", ignoreCase = true) ||
                auth.accountState == UserAccountState.AUTHENTICATED_NEW_USER
            if (isProfileIncomplete) {
                showOnboardingWizard = true
            }
        }
    }

    if (authState !is AuthState.Authenticated) {
        AuthScreen(
            authService = authService,
            onAuthSuccess = { authUser ->
                platformSecurityRepository.sessionManager.initializeSessionForUser(authUser.id)
                val updated = studentProfile.copy(
                    studentId = authUser.id,
                    name = authUser.fullName,
                    email = authUser.email
                )
                studentProfile = updated
                repository.updateProfile(updated)
                val needsMandatorySetup = authUser.accountState == UserAccountState.AUTHENTICATED_NEW_USER || 
                    authUser.fullName.isBlank() || 
                    authUser.fullName.contains("@")
                if (needsMandatorySetup) {
                    showOnboardingWizard = true
                }
            }
        )
        return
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
                        title = if (AppModeManager.activeAccountMode == AccountRoleMode.ORGANIZATION) "MSC Publisher" else "MSC",
                        locationDistrict = studentProfile.district,
                        locationTaluka = studentProfile.taluka,
                        unreadCount = 3,
                        isDarkTheme = isDarkTheme,
                        onSearchClick = { showGlobalSearchDialog = true },
                        onLocationClick = { showOnboardingWizard = true },
                        onNotificationClick = { currentTab = NavigationTab.DEADLINES },
                        onThemeToggle = { isDarkTheme = !isDarkTheme },
                        onProfileClick = { currentTab = NavigationTab.PROFILE },
                        onRoleSwitchClick = { showAccountModeSwitcher = true },
                        onMenuToggle = {
                            coroutineScope.launch { drawerState.open() }
                        }
                    )
                    OfflineBanner(networkState = networkState)
                }
            },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("bottom_navigation_bar")
            ) {
                NavigationBarItem(
                    selected = currentTab == NavigationTab.FOR_YOU,
                    onClick = { currentTab = NavigationTab.FOR_YOU },
                    icon = { Icon(if (currentTab == NavigationTab.FOR_YOU) Icons.Default.AutoAwesome else Icons.Outlined.AutoAwesome, contentDescription = "For You") },
                    label = { Text("Home", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_for_you")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.EXPLORE,
                    onClick = { currentTab = NavigationTab.EXPLORE },
                    icon = { Icon(if (currentTab == NavigationTab.EXPLORE) Icons.Default.Explore else Icons.Outlined.Explore, contentDescription = "Discover") },
                    label = { Text("Discover", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_explore")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.OPPORTUNITIES,
                    onClick = { currentTab = NavigationTab.OPPORTUNITIES },
                    icon = { Icon(if (currentTab == NavigationTab.OPPORTUNITIES) Icons.Default.Work else Icons.Outlined.Work, contentDescription = "Opportunities") },
                    label = { Text("Opportunities", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_opportunities")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.MY_JOURNEY,
                    onClick = { currentTab = NavigationTab.MY_JOURNEY },
                    icon = { Icon(if (currentTab == NavigationTab.MY_JOURNEY) Icons.Default.Map else Icons.Outlined.Map, contentDescription = "Journey") },
                    label = { Text("Journey", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_my_journey")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.MORE,
                    onClick = { currentTab = NavigationTab.MORE },
                    icon = { Icon(if (currentTab == NavigationTab.MORE) Icons.Default.Menu else Icons.Outlined.Menu, contentDescription = "More") },
                    label = { Text("More", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_more")
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showMitraAiDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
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
                    onNavigateToOpportunityPreferences = { currentTab = NavigationTab.TRUSTED_OPPORTUNITY_PREFERENCES },
                    onNavigateToNotificationPreferences = { currentTab = NavigationTab.NOTIFICATION_PREFERENCES },
                    onNavigateToMitraAi = { currentTab = NavigationTab.AI_COPILOT },
                    onNavigateToProfile = { currentTab = NavigationTab.PROFILE },
                    onNavigateToAppearance = { currentTab = NavigationTab.APPEARANCE },
                    onNavigateToAboutMsc = { currentTab = NavigationTab.ABOUT_MSC },
                    onNavigateToOrganizations = { currentTab = NavigationTab.ORGANIZATIONS },
                    onSwitchToOrganizationWorkspace = {
                        AppModeManager.switchAccountRole(AccountRoleMode.ORGANIZATION, activeOrgId)
                        currentTab = NavigationTab.ORGANIZATION_WORKSPACE
                    },
                    onRegisterOrganization = { showOrgOnboarding = true },
                    onNavigateToSafetyCenter = { currentTab = NavigationTab.SAFETY_CENTER },
                    onNavigateToPlatformAdmin = { currentTab = NavigationTab.PLATFORM_ADMIN },
                    onNavigateToMessages = { currentTab = NavigationTab.APPLICATION_MESSAGING },
                    onNavigateToIntelligenceExplorer = { currentTab = NavigationTab.INTELLIGENCE_EXPLORER },
                    onNavigateToIntelligencePreferences = { currentTab = NavigationTab.INTELLIGENCE_PREFERENCES },
                    onNavigateToDataNetworkHub = { currentTab = NavigationTab.DATA_NETWORK_HUB },
                    onNavigateToAccountSecurity = { currentTab = NavigationTab.ACCOUNT_SECURITY },
                    onNavigateToPrivacyControl = { currentTab = NavigationTab.PRIVACY_CONTROL },
                    onNavigateToSecurityOperations = { currentTab = NavigationTab.SECURITY_OPERATIONS },
                    onNavigateToPlatformHealth = { currentTab = NavigationTab.PLATFORM_HEALTH },
                    onNavigateToPerformanceSettings = { currentTab = NavigationTab.PERFORMANCE_SETTINGS }
                )

                NavigationTab.APPEARANCE -> AppearanceScreen(
                    onNavigateBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.ABOUT_MSC -> AboutMscScreen(
                    onNavigateBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.PLATFORM_HEALTH -> PlatformHealthDashboardScreen(
                    operationsRepository = productionOpsRepository,
                    onNavigateBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.PERFORMANCE_SETTINGS -> PerformanceSettingsScreen(
                    operationsRepository = productionOpsRepository,
                    onNavigateBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.ACCOUNT_SECURITY -> AccountSecurityScreen(
                    securityRepository = platformSecurityRepository,
                    onNavigateBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.AI_COPILOT -> AiCopilotScreen(
                    onBackClick = { currentTab = NavigationTab.MORE },
                    onNavigateToTab = { tab -> currentTab = tab }
                )

                NavigationTab.PRIVACY_CONTROL -> PrivacyControlCenterScreen(
                    studentProfile = studentProfile,
                    securityRepository = platformSecurityRepository,
                    onNavigateBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.SECURITY_OPERATIONS -> SecurityOperationsCenterScreen(
                    securityRepository = platformSecurityRepository,
                    onNavigateBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.DATA_NETWORK_HUB -> DataNetworkHubScreen(
                    ingestionPipeline = realWorldIngestionPipeline,
                    onNavigateBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.INTELLIGENCE_EXPLORER -> MaharashtraIntelligenceExplorerScreen(
                    onNavigateBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.INTELLIGENCE_PREFERENCES -> IntelligencePreferencesScreen(
                    onNavigateBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.SAFETY_CENTER -> SafetyCenterScreen(
                    repository = trustedRepository,
                    onNavigateBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.PLATFORM_ADMIN -> PlatformAdminDashboardScreen(
                    repository = trustedRepository,
                    onNavigateBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.APPLICATION_MESSAGING -> ApplicationMessagingScreen(
                    repository = trustedRepository,
                    onNavigateBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.TRUSTED_OPPORTUNITY_PREFERENCES -> OpportunityPreferencesScreen(
                    onSavePreferences = { /* saved */ },
                    onNavigateBack = { currentTab = NavigationTab.MORE }
                )

                NavigationTab.ORGANIZATIONS -> OrganizationExplorerScreen(
                    organizations = organizations,
                    onSelectOrganization = { selectedOrgProfile = it },
                    onBack = { currentTab = NavigationTab.EXPLORE }
                )

                NavigationTab.ORGANIZATION_WORKSPACE -> OrganizationDashboardScreen(
                    organization = activeOrganization,
                    publishedOpportunities = opportunities.filter { it.source == activeOrganization.organizationName || it.source == activeOrganization.id },
                    drafts = orgRepository.getDrafts(activeOrgId),
                    applications = orgApplications,
                    teamMembers = orgMembers,
                    auditLogs = orgAuditLogs,
                    onOpenPublisherWizard = { showOrgPublisherWizard = true },
                    onOpenApplicationsInbox = { showOrgApplicationsInbox = true },
                    onOpenTeamManagement = { showOrgTeamManagement = true },
                    onSwitchToStudentMode = {
                        AppModeManager.switchAccountRole(AccountRoleMode.STUDENT)
                        currentTab = NavigationTab.FOR_YOU
                    }
                )

                NavigationTab.UNIFIED_SEARCH -> UnifiedSearchScreen(
                    onDismiss = { currentTab = NavigationTab.OVERVIEW },
                    onOpenDataNetworkHub = { currentTab = NavigationTab.DATA_NETWORK_HUB },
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
                    studentProfile = studentProfile,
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
                    onUpdateProfile = { updated ->
                        studentProfile = updated
                        repository.updateProfile(updated)
                    },
                    onSignOut = {
                        coroutineScope.launch {
                            authService.signOut()
                        }
                    },
                    onDeleteAccount = {
                        coroutineScope.launch {
                            authService.deleteAccount(studentProfile.studentId)
                            studentProfile = com.example.data.models.StudentProfile()
                            repository.updateProfile(studentProfile)
                        }
                    }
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
        val isMandatory = studentProfile.name.isBlank() || 
            studentProfile.name.contains("@") || 
            studentProfile.name.startsWith("guest.", ignoreCase = true) ||
            (authState is AuthState.Authenticated && (authState as AuthState.Authenticated).accountState == UserAccountState.AUTHENTICATED_NEW_USER)
        OnboardingWizardDialog(
            initialProfile = studentProfile,
            isMandatory = isMandatory,
            onDismiss = { showOnboardingWizard = false },
            onCompleteOnboarding = { updated ->
                studentProfile = updated
                repository.updateProfile(updated)
                platformSecurityRepository.sessionManager.initializeSessionForUser(updated.studentId)
                coroutineScope.launch {
                    authService.completeOnboarding()
                }
                showOnboardingWizard = false
            }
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
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { selectedCollegeDetail = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                CollegeDetailScreen(
                    college = col,
                    studentProfile = studentProfile,
                    isSaved = savedCollegeIds.contains(col.id),
                    onToggleSave = { id ->
                        savedCollegeIds = if (savedCollegeIds.contains(id)) savedCollegeIds - id else savedCollegeIds + id
                    },
                    onBackClick = { selectedCollegeDetail = null }
                )
            }
        }
    }

    selectedOpportunityDetail?.let { opp ->
        OpportunityDetailDialog(
            opportunity = opp,
            isSaved = savedOpportunityIds.contains(opp.id),
            onToggleSave = { id ->
                savedOpportunityIds = if (savedOpportunityIds.contains(id)) savedOpportunityIds - id else savedOpportunityIds + id
            },
            onDismiss = { selectedOpportunityDetail = null },
            onApplyConsent = { oppToApply ->
                selectedOpportunityDetail = null
                opportunityForConsentApply = oppToApply
            },
            onReport = { oppToReport ->
                selectedOpportunityDetail = null
                opportunityForReport = oppToReport
            }
        )
    }

    compareCollegesList?.let { cols ->
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { compareCollegesList = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                CollegeComparisonScreen(
                    colleges = cols,
                    onBackClick = { compareCollegesList = null },
                    onSelectCollege = { selectedCollegeDetail = it },
                    onRemoveCollege = { colToRemove ->
                        val updated = cols.filter { it.id != colToRemove.id }
                        compareCollegesList = if (updated.isEmpty()) null else updated
                    }
                )
            }
        }
    }

    // Phase 10 Dialogs & Sheets
    if (showAccountModeSwitcher) {
        AccountModeSwitcherDialog(
            organizations = organizations,
            activeOrganizationId = activeOrgId,
            onSelectRole = { role, orgId ->
                AppModeManager.switchAccountRole(role, orgId)
                if (orgId != null) activeOrgId = orgId
                if (role == AccountRoleMode.ORGANIZATION) {
                    currentTab = NavigationTab.ORGANIZATION_WORKSPACE
                }
                showAccountModeSwitcher = false
            },
            onRegisterNewOrganization = {
                showAccountModeSwitcher = false
                showOrgOnboarding = true
            },
            onDismiss = { showAccountModeSwitcher = false }
        )
    }

    if (showOrgPublisherWizard) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showOrgPublisherWizard = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                OrganizationOpportunityPublisherScreen(
                    organization = activeOrganization,
                    onPublishOpportunity = { newOpp ->
                        opportunities = listOf(newOpp) + opportunities
                        orgRepository.addAuditLog(activeOrgId, "OPPORTUNITY_PUBLISHED", "Published opportunity: ${newOpp.title}", "recruiter@org.in")
                        orgAuditLogs = orgRepository.getAuditLogs(activeOrgId)
                        showOrgPublisherWizard = false
                    },
                    onSaveDraft = { draft ->
                        orgRepository.saveDraft(draft)
                        showOrgPublisherWizard = false
                    },
                    onBack = { showOrgPublisherWizard = false }
                )
            }
        }
    }

    if (showOrgApplicationsInbox) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showOrgApplicationsInbox = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                OrganizationApplicationInboxScreen(
                    organization = activeOrganization,
                    applications = orgApplications,
                    onUpdateStatus = { appId, newStatus ->
                        orgRepository.updateApplicationStatus(appId, newStatus)
                        orgApplications = orgRepository.getApplications(activeOrgId)
                    },
                    onBack = { showOrgApplicationsInbox = false }
                )
            }
        }
    }

    if (showOrgTeamManagement) {
        TeamManagementDialog(
            organization = activeOrganization,
            teamMembers = orgMembers,
            onInviteMember = { email, name, role ->
                orgRepository.inviteMember(activeOrgId, email, name, role)
                orgMembers = orgRepository.getMembers(activeOrgId)
            },
            onRemoveMember = { memberId ->
                orgRepository.removeMember(memberId)
                orgMembers = orgRepository.getMembers(activeOrgId)
            },
            onDismiss = { showOrgTeamManagement = false }
        )
    }

    if (showOrgOnboarding) {
        OrganizationOnboardingDialog(
            onRegisterOrganization = { newOrg ->
                orgRepository.registerOrganization(newOrg)
                organizations = orgRepository.getOrganizations()
                activeOrgId = newOrg.id
                AppModeManager.switchAccountRole(AccountRoleMode.ORGANIZATION, newOrg.id)
                currentTab = NavigationTab.ORGANIZATION_WORKSPACE
            },
            onDismiss = { showOrgOnboarding = false }
        )
    }

    selectedOrgProfile?.let { org ->
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { selectedOrgProfile = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                OrganizationProfileScreen(
                    organization = org,
                    publishedOpportunities = opportunities.filter { it.source == org.organizationName || it.source == org.id },
                    onSelectOpportunity = { opp ->
                        selectedOrgProfile = null
                        selectedOpportunityDetail = opp
                    },
                    onReportOrganization = {
                        val dummyOpp = Opportunity(
                            id = org.id,
                            title = org.organizationName,
                            category = "Organization Profile",
                            source = org.organizationName,
                            earnings = "N/A",
                            timeCommitment = "N/A",
                            location = org.city
                        )
                        opportunityForReport = dummyOpp
                    },
                    onBack = { selectedOrgProfile = null }
                )
            }
        }
    }

    opportunityForConsentApply?.let { opp ->
        ApplicationConsentDialog(
            opportunity = opp,
            studentProfile = studentProfile,
            onConfirmApplication = { consent ->
                // Add to student application journey
                val newJourney = com.example.data.models.StudentApplicationJourney(
                    id = consent.applicationId,
                    studentId = studentProfile.studentId,
                    opportunityId = opp.id,
                    opportunityTitle = opp.title,
                    opportunityType = com.example.data.models.JourneyCategory.INTERNSHIP,
                    organizationName = opp.source ?: "Verified Publisher",
                    status = com.example.data.models.ApplicationJourneyStatus.SUBMITTED,
                    deadline = "In Review",
                    completionPercentage = 100
                )
                studentJourneys = listOf(newJourney) + studentJourneys

                // Record in organization applications
                val newApp = com.example.data.models.OrganizationApplicationItem(
                    id = consent.applicationId,
                    opportunityId = opp.id,
                    opportunityTitle = opp.title,
                    organizationId = opp.source ?: activeOrgId,
                    studentId = studentProfile.studentId,
                    applicantName = if (consent.consentedName) studentProfile.name else "Anonymous Candidate",
                    applicantEmail = if (consent.consentedEmail) studentProfile.email else "protected@student.in",
                    applicantPhone = if (consent.consentedPhone) studentProfile.mobile else null,
                    educationSummary = if (consent.consentedEducationSummary) "${studentProfile.currentCourse} • ${studentProfile.currentCollege}" else "Student, Maharashtra",
                    studentDistrict = studentProfile.district,
                    resumeTitle = if (consent.consentedResume) "Primary Profile Resume" else null,
                    resumeSummary = if (consent.consentedResume) studentProfile.bio else null,
                    sharedVaultDocumentNames = consent.consentedVaultDocumentIds,
                    status = com.example.data.models.ApplicationJourneyStatus.SUBMITTED,
                    matchPercentage = 88
                )
                orgRepository.submitApplication(newApp)
                orgApplications = orgRepository.getApplications(activeOrgId)
                opportunityForConsentApply = null
            },
            onDismiss = { opportunityForConsentApply = null }
        )
    }

    opportunityForReport?.let { opp ->
        ReportOpportunityDialog(
            opportunity = opp,
            onSubmitReport = { report ->
                orgRepository.submitContentReport(report)
            },
            onDismiss = { opportunityForReport = null }
        )
    }
    }
}
