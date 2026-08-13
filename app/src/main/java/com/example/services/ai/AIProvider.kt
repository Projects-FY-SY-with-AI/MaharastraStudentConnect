package com.example.services.ai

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
    suspend fun generateResponse(request: AIRequest): AIResponse
}

