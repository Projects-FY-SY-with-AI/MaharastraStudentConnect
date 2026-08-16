package com.example.services.ai.routing

import com.example.data.models.AiRoutingDecision
import com.example.data.models.AiTaskType
import com.example.services.ai.resilience.AiCircuitBreaker

data class RoutingPlan(
    val primaryProvider: String,
    val primaryModel: String,
    val fallbackProviders: List<Pair<String, String>>, // list of (Provider, Model)
    val rationale: String
)

class AiProviderRouter(
    private val circuitBreaker: AiCircuitBreaker? = null,
    private val modelRegistry: ModelRegistryService = ModelRegistryService()
) {
    constructor(modelRegistry: ModelRegistryService) : this(null, modelRegistry)

    fun determineRouting(taskType: AiTaskType): RoutingPlan {
        return when (taskType) {
            AiTaskType.FAST_CHAT,
            AiTaskType.FAST_CLASSIFICATION,
            AiTaskType.CLASSIFICATION,
            AiTaskType.NOTICE_SUMMARIZATION,
            AiTaskType.DATA_EXTRACTION,
            AiTaskType.SEMANTIC_RETRIEVAL -> {
                RoutingPlan(
                    primaryProvider = "Gemini",
                    primaryModel = GeminiModelRegistry.getModelForCategory(GeminiModelCategory.FAST),
                    fallbackProviders = listOf(
                        "NVIDIA" to "nvidia/llama-3.1-nemotron-70b-instruct",
                        "TeamoRouter" to "teamo/fast-router-v1",
                        "OpenRouter" to "google/gemini-2.0-flash-001",
                        "LocalFallback" to "msc-offline-rule-engine"
                    ),
                    rationale = "High-speed token-optimized response via Gemini Fast model with resilient NVIDIA/Teamo fallbacks."
                )
            }

            AiTaskType.TRANSLATION_MARATHI -> {
                RoutingPlan(
                    primaryProvider = "Gemini",
                    primaryModel = GeminiModelRegistry.getModelForCategory(GeminiModelCategory.MULTILINGUAL),
                    fallbackProviders = listOf(
                        "NVIDIA" to "nvidia/llama-3.1-nemotron-70b-instruct",
                        "TeamoRouter" to "teamo/strong-reasoning-v2",
                        "OpenRouter" to "meta-llama/llama-3.3-70b-instruct",
                        "LocalFallback" to "msc-offline-rule-engine"
                    ),
                    rationale = "High-accuracy Marathi and Hindi language parsing and response generation via Gemini."
                )
            }

            AiTaskType.STUDENT_CONVERSATION,
            AiTaskType.SCHOLARSHIP_MATCHING,
            AiTaskType.SCHOLARSHIP_RECOMMENDER,
            AiTaskType.JOB_MATCHING,
            AiTaskType.CAREER_GUIDANCE,
            AiTaskType.CAREER_ROADMAP,
            AiTaskType.COLLEGE_GUIDANCE,
            AiTaskType.COLLEGE_ADVISOR,
            AiTaskType.APPLICATION_GUIDANCE,
            AiTaskType.RESUME_ANALYSIS,
            AiTaskType.DOCUMENT_ANALYSIS,
            AiTaskType.DOCUMENT_EXPLANATION,
            AiTaskType.EXAM_STUDY_PLANNER -> {
                RoutingPlan(
                    primaryProvider = "Gemini",
                    primaryModel = GeminiModelRegistry.getModelForCategory(GeminiModelCategory.BALANCED),
                    fallbackProviders = listOf(
                        "NVIDIA" to "nvidia/llama-3.1-nemotron-70b-instruct",
                        "TeamoRouter" to "teamo/strong-reasoning-v2",
                        "OpenRouter" to "meta-llama/llama-3.3-70b-instruct",
                        "LocalFallback" to "msc-offline-rule-engine"
                    ),
                    rationale = "Grounded student intelligence and personalized guidance powered by Gemini."
                )
            }

            AiTaskType.COMPLEX_REASONING,
            AiTaskType.MULTI_OPPORTUNITY_COMPARISON,
            AiTaskType.ELIGIBILITY_REASONING,
            AiTaskType.SKILL_GAP_ANALYSIS -> {
                RoutingPlan(
                    primaryProvider = "Gemini",
                    primaryModel = GeminiModelRegistry.getModelForCategory(GeminiModelCategory.HIGH_REASONING),
                    fallbackProviders = listOf(
                        "NVIDIA" to "nvidia/glm-5.2",
                        "TeamoRouter" to "teamo/strong-reasoning-v2",
                        "OpenRouter" to "meta-llama/llama-3.3-70b-instruct",
                        "LocalFallback" to "msc-offline-rule-engine"
                    ),
                    rationale = "Complex multi-factor scholarship and career eligibility reasoning with Gemini Pro and NVIDIA GLM fallbacks."
                )
            }

            AiTaskType.TOOL_ORCHESTRATION,
            AiTaskType.TOOL_EXECUTION,
            AiTaskType.DEADLINE_ANALYSIS -> {
                RoutingPlan(
                    primaryProvider = "Gemini",
                    primaryModel = GeminiModelRegistry.getModelForCategory(GeminiModelCategory.BALANCED),
                    fallbackProviders = listOf(
                        "NVIDIA" to "nvidia/glm-5.2",
                        "TeamoRouter" to "teamo/strong-reasoning-v2",
                        "LocalFallback" to "msc-offline-rule-engine"
                    ),
                    rationale = "Deterministic tool workflow execution and deadline analysis via Gemini."
                )
            }

            AiTaskType.SAFETY_MODERATION,
            AiTaskType.SAFETY_CLASSIFICATION -> {
                RoutingPlan(
                    primaryProvider = "Gemini",
                    primaryModel = GeminiModelRegistry.getModelForCategory(GeminiModelCategory.FAST),
                    fallbackProviders = listOf(
                        "NVIDIA" to "nvidia/nemotron-3.5-content-safety",
                        "LocalFallback" to "msc-offline-rule-engine"
                    ),
                    rationale = "Rapid safety classification and content filtering."
                )
            }
        }
    }

    fun makeDecision(taskType: AiTaskType): AiRoutingDecision {
        val plan = determineRouting(taskType)
        return AiRoutingDecision(
            selectedProvider = plan.primaryProvider,
            selectedModel = plan.primaryModel,
            fallbackChain = plan.fallbackProviders.map { "${it.first} (${it.second})" },
            rationale = plan.rationale,
            taskCategory = taskType
        )
    }

    fun route(taskType: AiTaskType): AiRoutingDecision = makeDecision(taskType)
}

