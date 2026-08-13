package com.example.services.ai

import android.util.Log

class AIGatewayService(
    private val providers: List<AIProvider> = listOf(
        GeminiProvider(),
        TeamoRouterProviderAdapter(),
        OpenRouterProviderAdapter(),
        NvidiaNimProviderAdapter(),
        LocalMockAIProvider()
    )
) {
    suspend fun processQuery(prompt: String, studentContext: String? = null): AIResponse {
        val request = AIRequest(prompt = prompt, studentContext = studentContext)

        for (provider in providers) {
            try {
                if (provider.isAvailable()) {
                    Log.i("AIGatewayService", "Attempting query with provider: ${provider.name}")
                    return provider.generateResponse(request)
                }
            } catch (e: Exception) {
                Log.w("AIGatewayService", "Provider ${provider.name} failed: ${e.message}. Falling back to next provider.")
            }
        }

        // Final safety net fallback
        return LocalMockAIProvider().generateResponse(request)
    }
}
