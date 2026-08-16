package com.example.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MaharashtraStudentDatabase
import com.example.data.local.entities.*
import com.example.data.models.*
import com.example.data.repository.AiCopilotRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class AiCopilotUiState(
    val currentStudentId: String = "student_atharva_pune",
    val activeConversationId: String? = null,
    val conversations: List<AiConversationEntity> = emptyList(),
    val messages: List<AiMessageEntity> = emptyList(),
    val isStreaming: Boolean = false,
    val streamingDraftText: String = "",
    val error: String? = null,
    val selectedTaskType: AiTaskType? = null,
    val selectedProviderOverride: String? = null,
    val activeActionPlan: StudentActionPlanEntity? = null,
    val proactiveBriefings: List<ProactiveBriefingEntity> = emptyList(),
    val memories: List<AiMemoryEntity> = emptyList(),
    val privacyConsents: List<AiPrivacyConsentEntity> = emptyList(),
    val providerHealths: List<ProviderHealth> = emptyList(),
    val executionMetrics: List<AiExecutionMetricEntity> = emptyList(),
    val auditLogs: List<AiAuditLogEntity> = emptyList()
)

class AiCopilotViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val db = MaharashtraStudentDatabase.getInstance(application)
    val repository = AiCopilotRepository(
        conversationDao = db.aiConversationDao(),
        messageDao = db.aiMessageDao(),
        memoryDao = db.aiMemoryDao(),
        auditDao = db.aiAuditDao(),
        metricsDao = db.aiMetricsDao(),
        healthDao = db.aiProviderHealthDao(),
        briefingDao = db.proactiveBriefingDao(),
        actionPlanDao = db.studentActionPlanDao(),
        consentDao = db.privacyConsentDao()
    )

    private val _uiState = MutableStateFlow(AiCopilotUiState())
    val uiState: StateFlow<AiCopilotUiState> = _uiState.asStateFlow()

    init {
        val studentId = _uiState.value.currentStudentId
        initializeCopilot(studentId)
    }

    private fun initializeCopilot(studentId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            // Load conversations
            repository.getConversationsFlow(studentId).collect { convs ->
                if (convs.isEmpty()) {
                    val defaultId = repository.createConversation(studentId, "Mitra AI Advisor")
                    _uiState.update { it.copy(conversations = convs, activeConversationId = defaultId) }
                    observeMessages(defaultId)
                } else {
                    val activeId = _uiState.value.activeConversationId ?: convs.first().id
                    _uiState.update { it.copy(conversations = convs, activeConversationId = activeId) }
                    observeMessages(activeId)
                }
            }
        }

        // Observe Action Plan
        viewModelScope.launch(Dispatchers.IO) {
            repository.getActiveActionPlanFlow(studentId).collect { plan ->
                _uiState.update { it.copy(activeActionPlan = plan) }
            }
        }

        // Observe Briefings
        viewModelScope.launch(Dispatchers.IO) {
            repository.getBriefingsFlow(studentId).collect { briefings ->
                _uiState.update { it.copy(proactiveBriefings = briefings) }
            }
        }

        // Observe Memories
        viewModelScope.launch(Dispatchers.IO) {
            repository.getMemoriesFlow(studentId).collect { mems ->
                _uiState.update { it.copy(memories = mems) }
            }
        }

        // Observe Consents
        viewModelScope.launch(Dispatchers.IO) {
            repository.getConsentsFlow(studentId).collect { consents ->
                _uiState.update { it.copy(privacyConsents = consents) }
            }
        }

        // Observe Metrics
        viewModelScope.launch(Dispatchers.IO) {
            repository.getRecentMetricsFlow().collect { metrics ->
                _uiState.update { it.copy(executionMetrics = metrics) }
            }
        }

        // Check health
        refreshHealthStatus()
    }

    private fun observeMessages(conversationId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getMessagesFlow(conversationId).collect { msgs ->
                _uiState.update { it.copy(messages = msgs) }
            }
        }
    }

    fun selectConversation(conversationId: String) {
        _uiState.update { it.copy(activeConversationId = conversationId) }
        observeMessages(conversationId)
    }

    fun startNewConversation(title: String = "New Conversation") {
        viewModelScope.launch(Dispatchers.IO) {
            val studentId = _uiState.value.currentStudentId
            val newId = repository.createConversation(studentId, title)
            _uiState.update { it.copy(activeConversationId = newId) }
            observeMessages(newId)
        }
    }

    fun deleteConversation(conversationId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteConversation(conversationId)
        }
    }

    fun sendPrompt(promptText: String) {
        val trimmed = promptText.trim()
        if (trimmed.isBlank()) return

        val state = _uiState.value
        val conversationId = state.activeConversationId ?: return
        val studentId = state.currentStudentId
        val taskType = state.selectedTaskType

        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isStreaming = true, streamingDraftText = "", error = null) }
            try {
                repository.streamMessage(studentId, conversationId, trimmed, taskType).collect { event ->
                    when (event) {
                        is AiStreamEvent.Token -> {
                            _uiState.update { it.copy(streamingDraftText = it.streamingDraftText + event.token) }
                        }
                        is AiStreamEvent.TextChunk -> {
                            _uiState.update { it.copy(streamingDraftText = it.streamingDraftText + event.text) }
                        }
                        is AiStreamEvent.Completed -> {
                            _uiState.update { it.copy(isStreaming = false, streamingDraftText = "") }
                        }
                        is AiStreamEvent.Error -> {
                            _uiState.update { it.copy(isStreaming = false, streamingDraftText = "", error = event.errorMessage) }
                        }
                        is AiStreamEvent.Failed -> {
                            _uiState.update { it.copy(isStreaming = false, streamingDraftText = "", error = event.message) }
                        }
                        is AiStreamEvent.ToolCallStarted -> {
                            // Non-fatal streaming event
                        }
                        is AiStreamEvent.ToolResultReceived -> {
                            // Non-fatal streaming event
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isStreaming = false, streamingDraftText = "", error = e.localizedMessage) }
            }
        }
    }

    fun generateActionPlan(targetRole: String = "Cybersecurity Analyst") {
        viewModelScope.launch(Dispatchers.IO) {
            val studentId = _uiState.value.currentStudentId
            repository.generateActionPlan(studentId, targetRole)
        }
    }

    fun toggleActionItem(planId: String, itemId: String, isCompleted: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleActionItem(planId, itemId, isCompleted)
        }
    }

    fun generateDailyBriefing() {
        viewModelScope.launch(Dispatchers.IO) {
            val studentId = _uiState.value.currentStudentId
            repository.generateDailyBriefing(studentId)
        }
    }

    fun dismissBriefing(briefingId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.dismissBriefing(briefingId)
        }
    }

    fun setPrivacyConsent(fieldName: String, isConsented: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val studentId = _uiState.value.currentStudentId
            repository.setConsent(studentId, fieldName, isConsented)
        }
    }

    fun saveMemory(key: String, value: String, category: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val studentId = _uiState.value.currentStudentId
            repository.saveMemory(studentId, key, value, category)
        }
    }

    fun deleteMemory(memoryId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteMemory(memoryId)
        }
    }

    fun refreshHealthStatus() {
        viewModelScope.launch(Dispatchers.IO) {
            val healthList = repository.checkProviderHealth()
            _uiState.update { it.copy(providerHealths = healthList) }
        }
    }

    fun setTaskTypeFilter(taskType: AiTaskType?) {
        _uiState.update { it.copy(selectedTaskType = taskType) }
    }
}
