package com.example.data.repository

import com.example.data.local.daos.*
import com.example.data.local.entities.*
import com.example.data.models.*
import com.example.services.ai.AIGatewayService
import com.example.services.ai.context.StudentAiContextEngine
import com.example.services.ai.context.StudentAiMemoryManager
import com.example.services.ai.engines.*
import com.example.services.ai.tools.MitraToolRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.util.UUID

class AiCopilotRepository(
    private val conversationDao: AiConversationDao,
    private val messageDao: AiMessageDao,
    private val memoryDao: AiMemoryDao,
    private val auditDao: AiAuditDao,
    private val metricsDao: AiMetricsDao,
    private val healthDao: AiProviderHealthDao,
    private val briefingDao: ProactiveBriefingDao,
    private val actionPlanDao: StudentActionPlanDao,
    private val consentDao: PrivacyConsentDao,
    val gatewayService: AIGatewayService = AIGatewayService(auditDao = auditDao, metricsDao = metricsDao),
    val contextEngine: StudentAiContextEngine = StudentAiContextEngine(consentDao = consentDao, memoryDao = memoryDao),
    val memoryManager: StudentAiMemoryManager = StudentAiMemoryManager(memoryDao = memoryDao),
    val proactiveEngine: ProactiveStudentIntelligenceEngine = ProactiveStudentIntelligenceEngine(briefingDao = briefingDao),
    val actionPlanner: AiStudentActionPlanner = AiStudentActionPlanner(actionPlanDao = actionPlanDao),
    val scholarshipEngine: AiScholarshipDiscoveryEngine = AiScholarshipDiscoveryEngine(),
    val careerMatcher: AiCareerOpportunityMatcher = AiCareerOpportunityMatcher(),
    val searchInterpreter: NaturalLanguageSearchInterpreter = NaturalLanguageSearchInterpreter(),
    val toolRegistry: MitraToolRegistry = MitraToolRegistry()
) {

    // Conversations
    fun getConversationsFlow(studentId: String): Flow<List<AiConversationEntity>> =
        conversationDao.getConversations(studentId)

    fun getMessagesFlow(conversationId: String): Flow<List<AiMessageEntity>> =
        messageDao.getMessagesForConversation(conversationId)

    suspend fun createConversation(studentId: String, title: String = "New Mitra Chat", taskType: String = "STUDENT_CONVERSATION"): String = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        val entity = AiConversationEntity(
            id = id,
            studentId = studentId,
            title = title,
            taskType = taskType
        )
        conversationDao.insertConversation(entity)
        id
    }

    suspend fun deleteConversation(conversationId: String) = withContext(Dispatchers.IO) {
        messageDao.deleteMessagesForConversation(conversationId)
        conversationDao.deleteConversationById(conversationId)
    }

    // Message Sending & Streaming
    suspend fun sendMessage(
        studentId: String,
        conversationId: String,
        prompt: String,
        forceTaskType: AiTaskType? = null
    ): AiResponse = withContext(Dispatchers.IO) {
        // 1. Save User Message
        val userMsg = AiMessageEntity(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            sender = "USER",
            messageText = prompt,
            groundingStatus = "UNVERIFIED"
        )
        messageDao.insertMessage(userMsg)

        // 2. Execute AI Request
        val response = gatewayService.execute(
            studentId = studentId,
            prompt = prompt,
            contextEngine = contextEngine,
            forceTaskType = forceTaskType
        )

        // 3. Save AI Assistant Message
        val assistantMsg = AiMessageEntity(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            sender = "ASSISTANT",
            messageText = response.text,
            providerName = response.providerName,
            modelName = response.modelName,
            isFallback = response.isFallback,
            isCached = response.isCached,
            confidenceScore = response.confidenceScore,
            groundingStatus = response.groundingStatus.name,
            sourceAttributions = response.sources.joinToString(";") { "${it.sourceTitle}|${it.sourceUrl}|${it.verificationStatus}" },
            suggestedActions = response.suggestedActions.joinToString(";")
        )
        messageDao.insertMessage(assistantMsg)

        // Update Conversation timestamp and title if first message
        conversationDao.updateConversationTimestamp(conversationId, System.currentTimeMillis())

        return@withContext response
    }

    suspend fun streamMessage(
        studentId: String,
        conversationId: String,
        prompt: String,
        forceTaskType: AiTaskType? = null
    ): Flow<AiStreamEvent> = flow {
        // 1. Save User Message
        val userMsg = AiMessageEntity(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            sender = "USER",
            messageText = prompt,
            groundingStatus = "UNVERIFIED"
        )
        messageDao.insertMessage(userMsg)

        var completeText = StringBuilder()
        var lastCompletedResponse: AiResponse? = null

        gatewayService.streamExecute(
            studentId = studentId,
            prompt = prompt,
            contextEngine = contextEngine,
            forceTaskType = forceTaskType
        ).collect { event ->
            when (event) {
                is AiStreamEvent.Token -> {
                    completeText.append(event.token)
                    emit(event)
                }
                is AiStreamEvent.TextChunk -> {
                    completeText.append(event.text)
                    emit(event)
                }
                is AiStreamEvent.Completed -> {
                    lastCompletedResponse = event.fullResponse
                    emit(event)
                }
                is AiStreamEvent.Error -> {
                    emit(event)
                }
                is AiStreamEvent.Failed -> {
                    emit(event)
                }
                is AiStreamEvent.ToolCallStarted -> {
                    emit(event)
                }
                is AiStreamEvent.ToolResultReceived -> {
                    emit(event)
                }
            }
        }

        // Save AI Message
        val resp = lastCompletedResponse ?: AiResponse(
            text = completeText.toString(),
            providerName = "Streamed AI",
            groundingStatus = AiGroundingConfidence.VERIFIED_FACT
        )

        val assistantMsg = AiMessageEntity(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            sender = "ASSISTANT",
            messageText = resp.text,
            providerName = resp.providerName,
            modelName = resp.modelName,
            isFallback = resp.isFallback,
            isCached = resp.isCached,
            confidenceScore = resp.confidenceScore,
            groundingStatus = resp.groundingStatus.name,
            sourceAttributions = resp.sources.joinToString(";") { "${it.sourceTitle}|${it.sourceUrl}|${it.verificationStatus}" },
            suggestedActions = resp.suggestedActions.joinToString(";")
        )
        messageDao.insertMessage(assistantMsg)
        conversationDao.updateConversationTimestamp(conversationId, System.currentTimeMillis())
    }.flowOn(Dispatchers.IO)

    // Memory Management
    fun getMemoriesFlow(studentId: String): Flow<List<AiMemoryEntity>> =
        memoryDao.getMemories(studentId)

    suspend fun saveMemory(studentId: String, key: String, value: String, category: String, confidence: Float = 0.9f) {
        memoryManager.remember(studentId, key, value, category, confidence)
    }

    suspend fun deleteMemory(memoryId: String) = withContext(Dispatchers.IO) {
        memoryDao.deleteMemory(memoryId)
    }

    // Action Plans
    fun getActiveActionPlanFlow(studentId: String): Flow<StudentActionPlanEntity?> =
        actionPlanDao.getActivePlan(studentId)

    suspend fun generateActionPlan(studentId: String, targetRole: String): StudentActionPlan = withContext(Dispatchers.IO) {
        actionPlanner.generate30DayPlan(studentId, targetRole)
    }

    suspend fun toggleActionItem(planId: String, itemId: String, isCompleted: Boolean) = withContext(Dispatchers.IO) {
        actionPlanner.toggleItemCompletion(planId, itemId, isCompleted)
    }

    // Proactive Briefings
    fun getBriefingsFlow(studentId: String): Flow<List<ProactiveBriefingEntity>> =
        briefingDao.getRecentBriefings(studentId)

    suspend fun generateDailyBriefing(studentId: String): ProactiveBriefing = withContext(Dispatchers.IO) {
        proactiveEngine.generateDailyBriefing(studentId)
    }

    suspend fun markBriefingRead(briefingId: String) = withContext(Dispatchers.IO) {
        briefingDao.markRead(briefingId)
    }

    suspend fun dismissBriefing(briefingId: String) = withContext(Dispatchers.IO) {
        briefingDao.dismissBriefing(briefingId)
    }

    // Privacy Consents
    fun getConsentsFlow(studentId: String): Flow<List<AiPrivacyConsentEntity>> =
        consentDao.getConsents(studentId)

    suspend fun setConsent(studentId: String, fieldName: String, isConsented: Boolean) = withContext(Dispatchers.IO) {
        consentDao.setConsent(
            AiPrivacyConsentEntity(
                studentId = studentId,
                fieldName = fieldName,
                isConsented = isConsented,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    // Diagnostics & Metrics
    fun getRecentMetricsFlow(): Flow<List<AiExecutionMetricEntity>> =
        metricsDao.getRecentMetrics()

    fun getAuditLogsFlow(studentId: String): Flow<List<AiAuditLogEntity>> =
        auditDao.getLogsForStudent(studentId)

    suspend fun checkProviderHealth(): List<ProviderHealth> = withContext(Dispatchers.IO) {
        val healthList = gatewayService.getHealthReport()
        for (h in healthList) {
            healthDao.insertHealth(
                AiProviderHealthEntity(
                    providerName = h.providerName,
                    isHealthy = h.isAvailable,
                    latencyMs = h.latencyMs,
                    circuitState = gatewayService.circuitBreaker.getState(h.providerName).name,
                    lastCheckedAt = System.currentTimeMillis(),
                    message = h.message
                )
            )
        }
        healthList
    }
}
