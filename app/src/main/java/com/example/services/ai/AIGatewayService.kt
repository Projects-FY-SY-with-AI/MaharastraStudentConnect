package com.example.services.ai

import android.util.Log
import com.example.data.local.daos.AiAuditDao
import com.example.data.local.daos.AiMetricsDao
import com.example.data.local.entities.AiAuditLogEntity
import com.example.data.local.entities.AiExecutionMetricEntity
import com.example.data.models.*
import com.example.services.ai.context.AiContextSanitizer
import com.example.services.ai.context.StudentAiContextEngine
import com.example.services.ai.grounding.AiGroundingValidator
import com.example.services.ai.resilience.AiCircuitBreaker
import com.example.services.ai.resilience.AiKeyPoolManager
import com.example.services.ai.resilience.AiQuotaTracker
import com.example.services.ai.resilience.AiResponseCache
import com.example.services.ai.routing.AiProviderRouter
import com.example.services.ai.routing.AiTaskClassifier
import com.example.services.ai.routing.ModelRegistryService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.util.UUID

class AIGatewayService(
    val keyPoolManager: AiKeyPoolManager = AiKeyPoolManager(),
    val circuitBreaker: AiCircuitBreaker = AiCircuitBreaker(),
    val quotaTracker: AiQuotaTracker = AiQuotaTracker(),
    val responseCache: AiResponseCache = AiResponseCache(),
    val modelRegistry: ModelRegistryService = ModelRegistryService(),
    val taskClassifier: AiTaskClassifier = AiTaskClassifier(),
    val contextSanitizer: AiContextSanitizer = AiContextSanitizer(),
    val groundingValidator: AiGroundingValidator = AiGroundingValidator(),
    private val auditDao: AiAuditDao? = null,
    private val metricsDao: AiMetricsDao? = null
) {
    val router: AiProviderRouter = AiProviderRouter(circuitBreaker, modelRegistry)

    val geminiProvider: GeminiProvider = GeminiProvider(keyPoolManager)
    val nvidiaNimProvider: NvidiaNimProviderAdapter = NvidiaNimProviderAdapter(keyPoolManager)
    val teamoRouterProvider: TeamoRouterProviderAdapter = TeamoRouterProviderAdapter(keyPoolManager)
    val openRouterProvider: OpenRouterProviderAdapter = OpenRouterProviderAdapter(keyPoolManager)
    val localMockProvider: LocalMockAIProvider = LocalMockAIProvider()

    private val providerMap: Map<String, AIProvider> = mapOf(
        "GEMINI" to geminiProvider,
        "Gemini AI" to geminiProvider,
        "NVIDIA_NIM" to nvidiaNimProvider,
        "NVIDIA NIM AI" to nvidiaNimProvider,
        "TEAMOROUTER" to teamoRouterProvider,
        "TeamoRouter AI" to teamoRouterProvider,
        "OPENROUTER" to openRouterProvider,
        "OpenRouter AI" to openRouterProvider,
        "LOCAL_RULE_BASED" to localMockProvider,
        "Local Rule-Based AI Engine" to localMockProvider
    )

    private fun getProviderInstance(providerName: String): AIProvider {
        return providerMap[providerName]
            ?: providerMap.entries.find { it.key.contains(providerName, ignoreCase = true) }?.value
            ?: localMockProvider
    }

    suspend fun execute(
        studentId: String,
        prompt: String,
        contextEngine: StudentAiContextEngine? = null,
        forceTaskType: AiTaskType? = null
    ): AiResponse = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        val taskType = forceTaskType ?: taskClassifier.classify(prompt)

        // 1. Check Cache
        val cached = responseCache.get(prompt, taskType)
        if (cached != null) {
            Log.d("AIGatewayService", "Cache hit for task: $taskType")
            return@withContext cached.copy(isCached = true)
        }

        // 2. Prepare Context & Sanitize
        val rawContext = contextEngine?.buildContextString(studentId)
        val sanitizedPrompt = contextSanitizer.sanitize(prompt)
        val sanitizedContext = rawContext?.let { contextSanitizer.sanitize(it) }

        // Audit context usage
        auditDao?.insertLog(
            AiAuditLogEntity(
                studentId = studentId,
                action = "AI_QUERY_EXECUTION",
                taskType = taskType.name,
                providerUsed = "ROUTING",
                modelUsed = "AUTO",
                contextFieldsAccessed = contextEngine?.getConsentedFields(studentId)?.map { it.name }?.joinToString(",") ?: "NONE",
                piiRedacted = sanitizedPrompt.redactedTypes.joinToString(",")
            )
        )

        // 3. Determine Routing Decision
        val routingDecision = router.route(taskType)
        val primaryProvider = getProviderInstance(routingDecision.primaryProvider)
        val fallbackProvider = getProviderInstance(routingDecision.fallbackProvider)

        val request = AiRequest(
            prompt = sanitizedPrompt.sanitizedText,
            studentContext = sanitizedContext?.sanitizedText,
            taskType = taskType
        )

        var finalResponse: AiResponse? = null
        var chosenProvider = primaryProvider.name
        var isFallback = false

        // 4. Execute Multi-Provider Chain (Primary -> Fallbacks -> Guaranteed Offline)
        val providerCandidates = mutableListOf(routingDecision.primaryProvider)
        routingDecision.fallbackChain.forEach { fb ->
            val pName = fb.substringBefore(" ").substringBefore("(").trim()
            if (pName.isNotBlank() && !providerCandidates.contains(pName)) {
                providerCandidates.add(pName)
            }
        }
        if (!providerCandidates.contains("LOCAL_RULE_BASED") && !providerCandidates.contains("LocalFallback")) {
            providerCandidates.add("LOCAL_RULE_BASED")
        }

        for (providerName in providerCandidates) {
            val provider = getProviderInstance(providerName)
            val isPrimary = (providerName == routingDecision.primaryProvider)

            if (circuitBreaker.canExecute(provider.name) && quotaTracker.canConsume(provider.name)) {
                try {
                    quotaTracker.recordRequest(provider.name)
                    val resp = provider.generate(request)
                    circuitBreaker.recordSuccess(provider.name)
                    finalResponse = if (isPrimary) resp else resp.copy(isFallback = true)
                    chosenProvider = provider.name
                    isFallback = !isPrimary
                    break
                } catch (e: Exception) {
                    Log.w("AIGatewayService", "Provider ${provider.name} failed: ${e.message}. Advancing to next fallback...")
                    circuitBreaker.recordFailure(provider.name, e)
                }
            } else {
                Log.d("AIGatewayService", "Skipping provider ${provider.name} (circuit open or quota exhausted)")
            }
        }

        // 6. Guaranteed Local Offline Fallback
        if (finalResponse == null) {
            val resp = localMockProvider.generate(request)
            finalResponse = resp.copy(isFallback = true)
            chosenProvider = localMockProvider.name
            isFallback = true
        }

        // 7. Grounding Validation
        val groundedResponse = groundingValidator.validateAndAnnotate(finalResponse)

        val totalLatency = System.currentTimeMillis() - startTime

        // 8. Cache response if cacheable
        responseCache.put(prompt, taskType, groundedResponse)

        // 9. Record Telemetry Metrics
        metricsDao?.insertMetric(
            AiExecutionMetricEntity(
                requestId = UUID.randomUUID().toString(),
                taskType = taskType.name,
                primaryProvider = routingDecision.primaryProvider,
                actualProvider = chosenProvider,
                modelName = groundedResponse.modelName,
                isFallback = isFallback,
                latencyMs = totalLatency,
                status = "SUCCESS"
            )
        )

        return@withContext groundedResponse
    }

    suspend fun streamExecute(
        studentId: String,
        prompt: String,
        contextEngine: StudentAiContextEngine? = null,
        forceTaskType: AiTaskType? = null
    ): Flow<AiStreamEvent> = flow {
        val taskType = forceTaskType ?: taskClassifier.classify(prompt)
        val routingDecision = router.route(taskType)
        val primaryProvider = getProviderInstance(routingDecision.primaryProvider)
        val fallbackProvider = getProviderInstance(routingDecision.fallbackProvider)

        val rawContext = contextEngine?.buildContextString(studentId)
        val sanitizedPrompt = contextSanitizer.sanitize(prompt)
        val sanitizedContext = rawContext?.let { contextSanitizer.sanitize(it) }

        val request = AiRequest(
            prompt = sanitizedPrompt.sanitizedText,
            studentContext = sanitizedContext?.sanitizedText,
            taskType = taskType
        )

        if (circuitBreaker.canExecute(primaryProvider.name) && quotaTracker.canConsume(primaryProvider.name)) {
            try {
                primaryProvider.stream(request).collect { event ->
                    emit(event)
                }
                return@flow
            } catch (e: Exception) {
                Log.w("AIGatewayService", "Primary stream failed: ${e.message}")
                circuitBreaker.recordFailure(primaryProvider.name, e)
            }
        }

        // Stream fallback
        try {
            fallbackProvider.stream(request).collect { event ->
                emit(event)
            }
        } catch (e: Exception) {
            localMockProvider.stream(request).collect { event ->
                emit(event)
            }
        }
    }

    // Health check aggregator
    suspend fun getHealthReport(): List<ProviderHealth> = withContext(Dispatchers.IO) {
        listOf(
            geminiProvider.healthCheck(),
            nvidiaNimProvider.healthCheck(),
            teamoRouterProvider.healthCheck(),
            openRouterProvider.healthCheck(),
            localMockProvider.healthCheck()
        )
    }

    // Backward compatibility method
    suspend fun processQuery(prompt: String, studentContext: String? = null): AIResponse {
        val req = AiRequest(prompt = prompt, studentContext = studentContext)
        val resp = execute(studentId = "default_student", prompt = prompt)
        return AIResponse(
            text = resp.text,
            providerName = resp.providerName,
            modelName = resp.modelName,
            isFallback = resp.isFallback
        )
    }
}
