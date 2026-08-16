package com.example.services.ai.routing

import com.example.data.models.AiTaskType
import java.util.concurrent.ConcurrentHashMap

enum class GeminiModelCategory {
    FAST,
    BALANCED,
    HIGH_REASONING,
    LONG_CONTEXT,
    MULTILINGUAL
}

object GeminiModelRegistry {
    // Official Supported Gemini Models (Strictly adhering to modern preview/latest standards)
    const val MODEL_FLASH = "gemini-3.5-flash"
    const val MODEL_FLASH_LITE = "gemini-3.1-flash-lite-preview"
    const val MODEL_PRO = "gemini-3.1-pro-preview"
    const val MODEL_FLASH_LATEST = "gemini-flash-latest"

    private val categoryMap = ConcurrentHashMap<GeminiModelCategory, String>().apply {
        put(GeminiModelCategory.FAST, MODEL_FLASH_LITE)
        put(GeminiModelCategory.BALANCED, MODEL_FLASH)
        put(GeminiModelCategory.HIGH_REASONING, MODEL_PRO)
        put(GeminiModelCategory.LONG_CONTEXT, MODEL_FLASH)
        put(GeminiModelCategory.MULTILINGUAL, MODEL_FLASH)
    }

    private val fallbackChains = mapOf(
        GeminiModelCategory.FAST to listOf(MODEL_FLASH_LITE, MODEL_FLASH, MODEL_FLASH_LATEST),
        GeminiModelCategory.BALANCED to listOf(MODEL_FLASH, MODEL_FLASH_LITE, MODEL_FLASH_LATEST),
        GeminiModelCategory.HIGH_REASONING to listOf(MODEL_PRO, MODEL_FLASH, MODEL_FLASH_LITE),
        GeminiModelCategory.LONG_CONTEXT to listOf(MODEL_FLASH, MODEL_PRO),
        GeminiModelCategory.MULTILINGUAL to listOf(MODEL_FLASH, MODEL_PRO)
    )

    fun getModelForCategory(category: GeminiModelCategory): String {
        return categoryMap[category] ?: MODEL_FLASH
    }

    fun getModelForTask(taskType: AiTaskType): String {
        val category = when (taskType) {
            AiTaskType.FAST_CHAT,
            AiTaskType.FAST_CLASSIFICATION,
            AiTaskType.CLASSIFICATION,
            AiTaskType.NOTICE_SUMMARIZATION,
            AiTaskType.DATA_EXTRACTION,
            AiTaskType.SEMANTIC_RETRIEVAL -> GeminiModelCategory.FAST

            AiTaskType.COMPLEX_REASONING,
            AiTaskType.MULTI_OPPORTUNITY_COMPARISON,
            AiTaskType.ELIGIBILITY_REASONING,
            AiTaskType.SKILL_GAP_ANALYSIS,
            AiTaskType.EXAM_STUDY_PLANNER -> GeminiModelCategory.HIGH_REASONING

            AiTaskType.TRANSLATION_MARATHI -> GeminiModelCategory.MULTILINGUAL

            AiTaskType.DOCUMENT_ANALYSIS,
            AiTaskType.DOCUMENT_EXPLANATION,
            AiTaskType.RESUME_ANALYSIS -> GeminiModelCategory.LONG_CONTEXT

            else -> GeminiModelCategory.BALANCED
        }
        return getModelForCategory(category)
    }

    fun getFallbackModels(category: GeminiModelCategory): List<String> {
        return fallbackChains[category] ?: listOf(MODEL_FLASH)
    }

    fun setModelOverride(category: GeminiModelCategory, modelName: String) {
        categoryMap[category] = modelName
    }

    fun getAllConfiguredModels(): Map<GeminiModelCategory, String> {
        return categoryMap.toMap()
    }
}
