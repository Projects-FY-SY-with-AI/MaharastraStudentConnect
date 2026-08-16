package com.example.services.ai

import com.example.data.models.*
import kotlinx.coroutines.flow.Flow

// Legacy types preserved for backward compatibility
data class AIRequest(
    val prompt: String,
    val studentContext: String? = null,
    val temperature: Float = 0.7f
)

data class AIResponse(
    val text: String,
    val providerName: String,
    val modelName: String = "",
    val isFallback: Boolean = false
)

interface AIProvider {
    val name: String
    suspend fun isAvailable(): Boolean
    suspend fun generate(request: AiRequest): com.example.data.models.AiResponse
    suspend fun stream(request: AiRequest): Flow<AiStreamEvent>
    suspend fun healthCheck(): ProviderHealth
    fun capabilities(): AiCapabilities

    // Legacy overload
    suspend fun generateResponse(request: AIRequest): AIResponse {
        val modernReq = AiRequest(
            prompt = request.prompt,
            studentContext = request.studentContext,
            temperature = request.temperature
        )
        val resp = generate(modernReq)
        return AIResponse(
            text = resp.text,
            providerName = resp.providerName,
            modelName = resp.modelName,
            isFallback = resp.isFallback
        )
    }
}
