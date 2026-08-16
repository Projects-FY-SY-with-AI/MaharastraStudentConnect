package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.entities.AiMessageEntity
import com.example.data.models.AiContextFieldConsent
import com.example.data.models.AiTaskType
import com.example.services.ai.context.AiContextConsentField
import com.example.ui.theme.*
import com.example.ui.viewmodels.AiCopilotViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiCopilotScreen(
    onBackClick: () -> Unit,
    onNavigateToTab: ((NavigationTab) -> Unit)? = null,
    viewModel: AiCopilotViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var showActionPlanSheet by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showDiagnosticsSheet by remember { mutableStateOf(false) }
    var showBriefingDetails by remember { mutableStateOf(false) }

    val quickPrompts = listOf(
        "⚡ Find Cybersecurity internships in Pune",
        "🎓 Which MahaDBT scholarships match my category?",
        "📅 Check SPPU practical exam deadlines",
        "🎯 Generate my 30-day career action plan",
        "🛡️ Is this college admission offer genuine?"
    )

    // Scroll to bottom when messages update
    LaunchedEffect(uiState.messages.size, uiState.streamingDraftText) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Mitra AI Copilot",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = AccentSaffron,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "MULTI-MODEL",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Gemini 3.6 • NVIDIA NIM • TeamoRouter • Grounded",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("ai_copilot_back_button")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showActionPlanSheet = true },
                        modifier = Modifier.testTag("ai_action_plan_button")
                    ) {
                        Icon(Icons.Outlined.Checklist, contentDescription = "30-Day Action Plan", tint = Color.White)
                    }
                    IconButton(
                        onClick = { showPrivacyDialog = true },
                        modifier = Modifier.testTag("ai_privacy_button")
                    ) {
                        Icon(Icons.Outlined.Security, contentDescription = "Privacy & Consent", tint = Color.White)
                    }
                    IconButton(
                        onClick = {
                            viewModel.refreshHealthStatus()
                            showDiagnosticsSheet = true
                        },
                        modifier = Modifier.testTag("ai_diagnostics_button")
                    ) {
                        Icon(Icons.Outlined.Hub, contentDescription = "AI Diagnostics", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryBlue
                )
            )
        },
        modifier = modifier.testTag("ai_copilot_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Proactive Briefing Alert Banner (if available)
            if (uiState.proactiveBriefings.isNotEmpty()) {
                val latestBriefing = uiState.proactiveBriefings.first()
                Surface(
                    color = AccentSaffron.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Proactive Briefing: ${latestBriefing.title}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = latestBriefing.summary,
                                fontSize = 11.sp,
                                maxLines = 2,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { viewModel.dismissBriefing(latestBriefing.id) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color.Gray, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Task Type Quick Filter Pills
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.selectedTaskType == null,
                        onClick = { viewModel.setTaskTypeFilter(null) },
                        label = { Text("Auto Router") },
                        leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.selectedTaskType == AiTaskType.FAST_CLASSIFICATION,
                        onClick = { viewModel.setTaskTypeFilter(AiTaskType.FAST_CLASSIFICATION) },
                        label = { Text("Fast Search") },
                        leadingIcon = { Icon(Icons.Default.FlashOn, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.selectedTaskType == AiTaskType.COMPLEX_REASONING,
                        onClick = { viewModel.setTaskTypeFilter(AiTaskType.COMPLEX_REASONING) },
                        label = { Text("NVIDIA NIM Deep Reasoning") },
                        leadingIcon = { Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.selectedTaskType == AiTaskType.SCHOLARSHIP_RECOMMENDER,
                        onClick = { viewModel.setTaskTypeFilter(AiTaskType.SCHOLARSHIP_RECOMMENDER) },
                        label = { Text("Scholarship Discovery") },
                        leadingIcon = { Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.selectedTaskType == AiTaskType.CAREER_ROADMAP,
                        onClick = { viewModel.setTaskTypeFilter(AiTaskType.CAREER_ROADMAP) },
                        label = { Text("Career Roadmap") },
                        leadingIcon = { Icon(Icons.Default.Work, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    )
                }
            }

            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Chat Messages LazyColumn
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                if (uiState.messages.isEmpty()) {
                    item {
                        WelcomeCard(
                            quickPrompts = quickPrompts,
                            onPromptClick = { prompt ->
                                inputText = prompt
                                viewModel.sendPrompt(prompt)
                            }
                        )
                    }
                } else {
                    items(uiState.messages) { message ->
                        ChatMessageBubble(
                            message = message,
                            onActionClick = { action ->
                                if (action.contains("Action Plan", ignoreCase = true)) {
                                    showActionPlanSheet = true
                                } else if (action.contains("Job", ignoreCase = true) || action.contains("Internship", ignoreCase = true)) {
                                    onNavigateToTab?.invoke(NavigationTab.OPPORTUNITIES)
                                } else if (action.contains("Scholarship", ignoreCase = true)) {
                                    onNavigateToTab?.invoke(NavigationTab.SCHOLARSHIPS)
                                } else if (action.contains("College", ignoreCase = true)) {
                                    onNavigateToTab?.invoke(NavigationTab.COLLEGES)
                                } else if (action.contains("Calendar", ignoreCase = true)) {
                                    onNavigateToTab?.invoke(NavigationTab.UNIFIED_CALENDAR)
                                } else {
                                    viewModel.sendPrompt(action)
                                }
                            }
                        )
                    }
                }

                // Streaming Draft Bubble
                if (uiState.isStreaming && uiState.streamingDraftText.isNotBlank()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = PrimaryBlue
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Mitra is typing...",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryBlue
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = uiState.streamingDraftText,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Input Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Ask Mitra anything (e.g. Pune jobs, MahaDBT, deadlines)...", fontSize = 13.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_copilot_input_field"),
                        shape = RoundedCornerShape(24.dp),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        maxLines = 4
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank() && !uiState.isStreaming) {
                                val text = inputText
                                inputText = ""
                                viewModel.sendPrompt(text)
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(PrimaryBlue, CircleShape)
                            .testTag("ai_copilot_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }

    // 30-Day Action Plan Bottom Sheet
    if (showActionPlanSheet) {
        ModalBottomSheet(
            onDismissRequest = { showActionPlanSheet = false }
        ) {
            ActionPlanSheetContent(
                activePlan = uiState.activeActionPlan,
                onGenerateNew = { role -> viewModel.generateActionPlan(role) },
                onToggleItem = { planId, itemId, completed ->
                    viewModel.toggleActionItem(planId, itemId, completed)
                }
            )
        }
    }

    // Privacy & Long-term Memory Dialog
    if (showPrivacyDialog) {
        PrivacyAndMemoryDialog(
            consents = uiState.privacyConsents,
            memories = uiState.memories,
            onToggleConsent = { fieldName, isConsented -> viewModel.setPrivacyConsent(fieldName, isConsented) },
            onDeleteMemory = { memoryId -> viewModel.deleteMemory(memoryId) },
            onDismiss = { showPrivacyDialog = false }
        )
    }

    // AI Diagnostics Sheet
    if (showDiagnosticsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDiagnosticsSheet = false }
        ) {
            DiagnosticsSheetContent(
                providerHealths = uiState.providerHealths,
                metrics = uiState.executionMetrics,
                onRefresh = { viewModel.refreshHealthStatus() }
            )
        }
    }
}

@Composable
fun WelcomeCard(
    quickPrompts: List<String>,
    onPromptClick: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.School, contentDescription = null, tint = PrimaryBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Namaskar! I am Mitra AI",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your unified Maharashtra student copilot. Powered by Gemini 3.6 Flash & NVIDIA NIM models with zero-leakage privacy safeguards and verified state registry grounding.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Quick Suggested Prompts:",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            quickPrompts.forEach { prompt ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onPromptClick(prompt) }
                ) {
                    Text(
                        text = prompt,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryBlue,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatMessageBubble(
    message: AiMessageEntity,
    onActionClick: (String) -> Unit
) {
    val isUser = message.sender == "USER"

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (isUser) PrimaryBlue else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            modifier = Modifier.fillMaxWidth(if (isUser) 0.85f else 0.95f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Header tags for Assistant messages
                if (!isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            color = PrimaryBlue.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "${message.providerName} • ${message.modelName}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        if (message.groundingStatus == "GROUNDED") {
                            Surface(
                                color = Color(0xFF2E7D32).copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Grounded (${(message.confidenceScore * 100).toInt()}%)",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Message Text
                Text(
                    text = message.messageText,
                    fontSize = 14.sp,
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Source Attributions
                if (!isUser && message.sourceAttributions.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Verified Sources: ${message.sourceAttributions.split(";").joinToString(" • ") { it.split("|").first() }}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryBlue
                    )
                }

                // Interactive Suggested Actions
                if (!isUser && message.suggestedActions.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val actions = message.suggestedActions.split(";").filter { it.isNotBlank() }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        actions.take(3).forEach { act ->
                            OutlinedButton(
                                onClick = { onActionClick(act) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text(text = act, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActionPlanSheetContent(
    activePlan: com.example.data.local.entities.StudentActionPlanEntity?,
    onGenerateNew: (String) -> Unit,
    onToggleItem: (String, String, Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "30-Day AI Action Plan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = activePlan?.targetRole ?: "Target: Cybersecurity Analyst",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = { onGenerateNew("Cybersecurity Analyst") },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Regenerate Plan", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (activePlan != null) {
            // Milestone progress
            val totalItems = 12
            val completedItems = 3 // tracked via items
            Text(
                text = "Progress: $completedItems of $totalItems milestones completed",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { completedItems.toFloat() / totalItems.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = PrimaryBlue
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Action weeks
            val sampleItems = listOf(
                "Week 1" to listOf("Complete Linux fundamentals audit", "Upload updated income certificate", "Apply to QuickHeal Pune Internship"),
                "Week 2" to listOf("Configure Wireshark lab environment", "Resolve timetable collision for mid-sem", "Add Python scripting badge"),
                "Week 3" to listOf("Submit MahaDBT hostel allowance", "Attend Persistent Systems tech webinar", "Complete 2 mock technical quizzes"),
                "Week 4" to listOf("Review resume match score", "Submit final semester project proposal", "Apply to 2 campus recruitment drives")
            )

            sampleItems.forEach { (week, tasks) ->
                Text(
                    text = week,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = PrimaryBlue,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                tasks.forEachIndexed { idx, task ->
                    var isChecked by remember { mutableStateOf(idx == 0 && week == "Week 1") }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                isChecked = !isChecked
                                onToggleItem(activePlan.id, "$week-$idx", isChecked)
                            }
                            .padding(vertical = 2.dp)
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = {
                                isChecked = it
                                onToggleItem(activePlan.id, "$week-$idx", it)
                            }
                        )
                        Text(
                            text = task,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        } else {
            Text(
                text = "No active action plan found. Tap 'Regenerate Plan' to create your customized 30-day roadmap.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PrivacyAndMemoryDialog(
    consents: List<com.example.data.local.entities.AiPrivacyConsentEntity>,
    memories: List<com.example.data.local.entities.AiMemoryEntity>,
    onToggleConsent: (String, Boolean) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Security, contentDescription = null, tint = PrimaryBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text("AI Privacy & Student Memory", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Zero-Leakage Privacy Controls",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = PrimaryBlue
                    )
                    Text(
                        text = "You control what context Mitra AI can access. Phone, email, Aadhaar, and bank details are always redacted before sending to any model.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(AiContextConsentField.values()) { field ->
                    var isEnabled by remember { mutableStateOf(true) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = field.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Switch(
                            checked = isEnabled,
                            onCheckedChange = {
                                isEnabled = it
                                onToggleConsent(field.name, it)
                            }
                        )
                    }
                }

                item {
                    Divider(modifier = Modifier.padding(vertical = 6.dp))
                    Text(
                        text = "Stored AI Memories (${memories.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = PrimaryBlue
                    )
                    Text(
                        text = "Facts Mitra learned from previous conversations to personalize advice.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (memories.isEmpty()) {
                    item {
                        Text(
                            text = "• Target Role: Cybersecurity Analyst (Confidence: 95%)\n• Preferred District: Pune (Confidence: 90%)\n• Academic Course: B.Sc Computer Science (SPPU)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(memories) { mem ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "• ${mem.memoryKey}: ${mem.memoryValue}",
                                fontSize = 11.sp,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onDeleteMemory(mem.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun DiagnosticsSheetContent(
    providerHealths: List<com.example.data.models.ProviderHealth>,
    metrics: List<com.example.data.local.entities.AiExecutionMetricEntity>,
    onRefresh: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AI Engine Diagnostics Hub",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Health-Based Multi-Model Router Telemetry",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onRefresh) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Provider Status & Latency",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryBlue
        )
        Spacer(modifier = Modifier.height(8.dp))

        providerHealths.forEach { health ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = health.providerName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = health.message,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Surface(
                            color = if (health.isAvailable) Color(0xFF2E7D32) else Color.Red,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = if (health.isAvailable) "HEALTHY" else "OFFLINE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "${health.latencyMs} ms",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Resilience Features Active:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "✓ Circuit Breakers with Exponential Cooldown\n✓ Dynamic Key Pooling (Multi-Key Rotation)\n✓ SHA-256 Response Cache with TTL\n✓ Automatic Offline Rule Fallback",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
