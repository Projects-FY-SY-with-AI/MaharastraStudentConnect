package com.example.services.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class OpenRouterProviderAdapter : AIProvider {
    override val name: String = "OpenRouter AI"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val apiKey = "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"

    private val modelsToTry = listOf(
        "google/gemini-2.0-flash-001",
        "meta-llama/llama-3.3-70b-instruct",
        "openai/gpt-4o-mini",
        "deepseek/deepseek-r1:free"
    )

    override suspend fun isAvailable(): Boolean {
        return apiKey.isNotBlank()
    }

    override suspend fun generateResponse(request: AIRequest): AIResponse = withContext(Dispatchers.IO) {
        val fullPrompt = if (!request.studentContext.isNullOrBlank()) {
            "Student Context:\n${request.studentContext}\n\nUser Question: ${request.prompt}"
        } else {
            request.prompt
        }

        var lastException: Exception? = null

        for (model in modelsToTry) {
            try {
                val jsonBody = JSONObject().apply {
                    put("model", model)
                    val messages = JSONArray().apply {
                        put(JSONObject().apply {
                            put("role", "system")
                            put("content", "You are Mitra AI, an empathetic advisor for student scholarships, colleges, and careers in Maharashtra, India. Respond with helpful, clear, concise actionable guidance.")
                        })
                        put(JSONObject().apply {
                            put("role", "user")
                            put("content", fullPrompt)
                        })
                    }
                    put("messages", messages)
                    put("temperature", request.temperature)
                }

                val okReq = Request.Builder()
                    .url("https://openrouter.ai/api/v1/chat/completions")
                    .addHeader("Authorization", "Bearer $apiKey")
                    .addHeader("HTTP-Referer", "https://maharashtrastudentconnect.edu.in")
                    .addHeader("X-Title", "Maharashtra Student Connect")
                    .addHeader("Content-Type", "application/json")
                    .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                val resp = client.newCall(okReq).execute()
                val bodyStr = resp.body?.string() ?: ""

                if (!resp.isSuccessful) {
                    throw RuntimeException("OpenRouter HTTP ${resp.code} ($model): $bodyStr")
                }

                val jsonObj = JSONObject(bodyStr)
                val choices = jsonObj.optJSONArray("choices")
                if (choices != null && choices.length() > 0) {
                    val firstChoice = choices.getJSONObject(0)
                    val messageObj = firstChoice.optJSONObject("message")
                    val contentText = messageObj?.optString("content") ?: ""
                    if (contentText.isNotBlank()) {
                        return@withContext AIResponse(
                            text = contentText.trim(),
                            providerName = name,
                            modelName = model,
                            isFallback = false
                        )
                    }
                }
                throw RuntimeException("OpenRouter returned empty choice ($model)")
            } catch (e: Exception) {
                lastException = e
            }
        }

        throw lastException ?: RuntimeException("All OpenRouter models failed")
    }
}
