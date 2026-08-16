package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.models.StudentProfile
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue
import kotlinx.coroutines.launch

import com.example.services.ai.AIGatewayService

data class ChatMessage(
    val id: String,
    val sender: String, // "Mitra AI" or "Student"
    val text: String,
    val timestamp: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MitraAssistantDialog(
    profile: StudentProfile,
    onDismiss: () -> Unit
) {
    val aiGateway = remember { AIGatewayService() }
    var isLoading by remember { mutableStateOf(false) }

    var messages by remember {
        mutableStateOf(
            listOf(
                ChatMessage(
                    id = "msg_0",
                    sender = "Mitra AI",
                    text = "Namaste ${profile.name.ifBlank { "Student" }}! 👋 I am Mitra AI, your Maharashtra Student Connect assistant. Powered by Gemini AI. How can I assist you with scholarships, colleges, or career paths today?",
                    timestamp = "Just now"
                )
            )
        )
    }

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val quickQuestions = listOf(
        "Which scholarships am I eligible for?",
        "What colleges are near me in Pune?",
        "What skills should I learn?",
        "Find part-time Earn & Learn opportunities.",
        "What can I do after B.Sc. Computer Science?"
    )

    fun handleSend(questionText: String) {
        if (questionText.trim().isEmpty() || isLoading) return

        val userMsg = ChatMessage(
            id = "user_${System.currentTimeMillis()}",
            sender = "Student",
            text = questionText,
            timestamp = "Just now"
        )

        messages = messages + userMsg
        inputText = ""
        isLoading = true

        coroutineScope.launch {
            listState.animateScrollToItem(messages.size - 1)

            val studentContext = "Student Name: ${profile.name}, Category: ${profile.category}, " +
                    "District: ${profile.district}, Course: ${profile.currentCourse}, " +
                    "College: ${profile.currentCollege}, Income Tier: ${profile.familyIncomeRange}"

            val aiResponse = aiGateway.processQuery(prompt = questionText, studentContext = studentContext)

            val providerModelLabel = if (aiResponse.modelName.isNotBlank()) {
                "Mitra AI (${aiResponse.providerName} • ${aiResponse.modelName})"
            } else {
                "Mitra AI (${aiResponse.providerName})"
            }

            val aiReply = ChatMessage(
                id = "ai_${System.currentTimeMillis()}",
                sender = providerModelLabel,
                text = aiResponse.text,
                timestamp = "Just now"
            )

            messages = messages + aiReply
            isLoading = false
            listState.animateScrollToItem(messages.size - 1)
        }
    }


    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(20.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Top Title Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PrimaryBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = AccentSaffron,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Mitra AI Assistant",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = AccentSaffron.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "MSC AI DEMO",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentSaffron
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Personalized for ${profile.name} (${profile.district}, MH)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close Assistant")
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 10.dp))

                // Chat messages
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        ChatBubble(message = msg)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quick Questions Scrollable Row
                Text(
                    text = "Quick Queries:",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 70.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(quickQuestions) { q ->
                        Surface(
                            onClick = { handleSend(q) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "💡 $q",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Input box
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Ask Mitra AI about scholarships, colleges...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mitra_input_field"),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { handleSend(inputText) },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(PrimaryBlue)
                            .testTag("mitra_send_btn")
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
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val isAi = message.sender.startsWith("Mitra AI") || !message.sender.equals("Student", ignoreCase = true)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isAi) Arrangement.Start else Arrangement.End
    ) {
        if (isAi) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = AccentSaffron,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isAi) 4.dp else 16.dp,
                bottomEnd = if (isAi) 16.dp else 4.dp
            ),
            color = if (isAi) MaterialTheme.colorScheme.surfaceContainerHigh else PrimaryBlue,
            tonalElevation = if (isAi) 3.dp else 1.dp,
            border = if (isAi) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)) else null,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = if (isAi) "Mitra AI" else "You",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isAi) PrimaryBlue else Color.White.copy(alpha = 0.85f)
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                
                FormattedMarkdownText(
                    rawText = message.text,
                    isAi = isAi
                )
            }
        }
    }
}

@Composable
private fun FormattedMarkdownText(rawText: String, isAi: Boolean) {
    val textColor = if (isAi) MaterialTheme.colorScheme.onSurface else Color.White

    // Split text into paragraphs/lines and format cleanly
    val lines = remember(rawText) { rawText.lines() }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        lines.forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
            } else if (trimmed.startsWith("### ") || trimmed.startsWith("## ") || trimmed.startsWith("# ")) {
                val headerText = trimmed.removePrefix("### ").removePrefix("## ").removePrefix("# ").replace("**", "")
                Text(
                    text = headerText,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (isAi) PrimaryBlue else Color.White
                    ),
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            } else if (trimmed.startsWith("* ") || trimmed.startsWith("- ") || trimmed.startsWith("• ")) {
                val bulletContent = trimmed.substring(2).trim().replace("**", "")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "• ",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isAi) PrimaryBlue else Color.White
                        )
                    )
                    Text(
                        text = bulletContent,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = textColor
                        )
                    )
                }
            } else {
                // Regular line with clean bold replacement
                val cleanedText = trimmed.replace("**", "")
                Text(
                    text = cleanedText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = textColor
                    )
                )
            }
        }
    }
}
