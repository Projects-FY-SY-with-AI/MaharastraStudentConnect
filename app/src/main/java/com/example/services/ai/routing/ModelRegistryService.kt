package com.example.services.ai.routing

import com.example.data.models.AiModelConfiguration
import com.example.data.models.AiTaskType
import java.util.concurrent.ConcurrentHashMap

class ModelRegistryService {

    private val registeredModels = ConcurrentHashMap<String, AiModelConfiguration>()

    init {
        seedInitialCatalog()
    }

    private fun seedInitialCatalog() {
        // --- 1. GOOGLE GEMINI MODELS ---
        register(
            AiModelConfiguration(
                provider = "Gemini",
                modelId = "gemini-3.5-flash-lite",
                priority = 1,
                taskCapabilities = listOf(AiTaskType.FAST_CHAT, AiTaskType.CLASSIFICATION, AiTaskType.NOTICE_SUMMARIZATION, AiTaskType.DATA_EXTRACTION),
                contextWindow = 128000,
                costTier = "ULTRA_FAST_FREE_TIER"
            )
        )
        register(
            AiModelConfiguration(
                provider = "Gemini",
                modelId = "gemini-3.6-flash",
                priority = 1,
                taskCapabilities = listOf(AiTaskType.CAREER_GUIDANCE, AiTaskType.SCHOLARSHIP_MATCHING, AiTaskType.JOB_MATCHING, AiTaskType.COLLEGE_GUIDANCE, AiTaskType.APPLICATION_GUIDANCE, AiTaskType.TOOL_ORCHESTRATION),
                contextWindow = 1000000,
                costTier = "STANDARD_TIER"
            )
        )
        register(
            AiModelConfiguration(
                provider = "Gemini",
                modelId = "gemini-3.5-flash",
                priority = 2,
                taskCapabilities = listOf(AiTaskType.CAREER_GUIDANCE, AiTaskType.SCHOLARSHIP_MATCHING, AiTaskType.JOB_MATCHING, AiTaskType.COLLEGE_GUIDANCE, AiTaskType.COMPLEX_REASONING),
                contextWindow = 1000000,
                costTier = "STANDARD_TIER"
            )
        )
        register(
            AiModelConfiguration(
                provider = "Gemini",
                modelId = "gemini-embedding-2",
                priority = 1,
                taskCapabilities = listOf(AiTaskType.DATA_EXTRACTION),
                contextWindow = 8192,
                costTier = "EMBEDDING_TIER"
            )
        )

        // --- 2. NVIDIA NIM MODELS ---
        register(
            AiModelConfiguration(
                provider = "NVIDIA",
                modelId = "nvidia/glm-5.2",
                priority = 1,
                taskCapabilities = listOf(AiTaskType.COMPLEX_REASONING, AiTaskType.MULTI_OPPORTUNITY_COMPARISON, AiTaskType.ELIGIBILITY_REASONING, AiTaskType.TOOL_ORCHESTRATION),
                contextWindow = 128000,
                costTier = "NVIDIA_NIM_FREE_SHOWCASE"
            )
        )
        register(
            AiModelConfiguration(
                provider = "NVIDIA",
                modelId = "nvidia/llama-3.1-nemotron-70b-instruct",
                priority = 2,
                taskCapabilities = listOf(AiTaskType.COMPLEX_REASONING, AiTaskType.CAREER_GUIDANCE, AiTaskType.SKILL_GAP_ANALYSIS),
                contextWindow = 128000,
                costTier = "NVIDIA_NIM_FREE_SHOWCASE"
            )
        )
        register(
            AiModelConfiguration(
                provider = "NVIDIA",
                modelId = "nvidia/nemotron-3.5-content-safety",
                priority = 1,
                taskCapabilities = listOf(AiTaskType.SAFETY_MODERATION),
                contextWindow = 32000,
                costTier = "NVIDIA_NIM_FREE_SHOWCASE"
            )
        )
        register(
            AiModelConfiguration(
                provider = "NVIDIA",
                modelId = "nvidia/nemotron-3-embed-1b",
                priority = 1,
                taskCapabilities = listOf(AiTaskType.DATA_EXTRACTION),
                contextWindow = 8192,
                costTier = "NVIDIA_NIM_FREE_SHOWCASE"
            )
        )
        register(
            AiModelConfiguration(
                provider = "NVIDIA",
                modelId = "meta/llama-3.3-70b-instruct",
                priority = 3,
                taskCapabilities = listOf(AiTaskType.COMPLEX_REASONING, AiTaskType.MULTI_OPPORTUNITY_COMPARISON),
                contextWindow = 128000,
                costTier = "NVIDIA_NIM_FREE_SHOWCASE"
            )
        )

        // --- 3. TEAMOROUTER MODELS ---
        register(
            AiModelConfiguration(
                provider = "TeamoRouter",
                modelId = "teamo/fast-router-v1",
                priority = 1,
                taskCapabilities = listOf(AiTaskType.FAST_CHAT, AiTaskType.CLASSIFICATION, AiTaskType.NOTICE_SUMMARIZATION),
                contextWindow = 64000,
                costTier = "TEAMO_ROUTER_POOL"
            )
        )
        register(
            AiModelConfiguration(
                provider = "TeamoRouter",
                modelId = "teamo/strong-reasoning-v2",
                priority = 2,
                taskCapabilities = listOf(AiTaskType.COMPLEX_REASONING, AiTaskType.MULTI_OPPORTUNITY_COMPARISON, AiTaskType.CAREER_GUIDANCE),
                contextWindow = 128000,
                costTier = "TEAMO_ROUTER_POOL"
            )
        )

        // --- 4. OPENROUTER MODELS ---
        register(
            AiModelConfiguration(
                provider = "OpenRouter",
                modelId = "google/gemini-2.0-flash-001",
                priority = 2,
                taskCapabilities = listOf(AiTaskType.FAST_CHAT, AiTaskType.CAREER_GUIDANCE),
                contextWindow = 128000,
                costTier = "OPENROUTER_SHOWCASE"
            )
        )
        register(
            AiModelConfiguration(
                provider = "OpenRouter",
                modelId = "meta-llama/llama-3.3-70b-instruct",
                priority = 2,
                taskCapabilities = listOf(AiTaskType.COMPLEX_REASONING, AiTaskType.MULTI_OPPORTUNITY_COMPARISON),
                contextWindow = 128000,
                costTier = "OPENROUTER_SHOWCASE"
            )
        )

        // --- 5. LOCAL DETERMINISTIC INTELLIGENCE ---
        register(
            AiModelConfiguration(
                provider = "LocalFallback",
                modelId = "msc-offline-rule-engine",
                priority = 99,
                taskCapabilities = AiTaskType.values().toList(),
                contextWindow = 32000,
                costTier = "OFFLINE_ZERO_COST",
                healthScore = 1.0,
                enabled = true
            )
        )
    }

    fun register(model: AiModelConfiguration) {
        val key = "${model.provider}:${model.modelId}"
        registeredModels[key] = model
    }

    fun getModelsForTask(taskType: AiTaskType): List<AiModelConfiguration> {
        return registeredModels.values
            .filter { it.enabled && it.taskCapabilities.contains(taskType) }
            .sortedWith(compareBy<AiModelConfiguration> { it.priority }.thenByDescending { it.healthScore })
    }

    fun updateModelHealth(provider: String, modelId: String, isHealthy: Boolean) {
        val key = "$provider:$modelId"
        val existing = registeredModels[key]
        if (existing != null) {
            val newScore = if (isHealthy) Math.min(1.0, existing.healthScore + 0.1) else Math.max(0.1, existing.healthScore - 0.3)
            registeredModels[key] = existing.copy(healthScore = newScore)
        }
    }

    fun getAllModels(): List<AiModelConfiguration> {
        return registeredModels.values.toList()
    }
}
