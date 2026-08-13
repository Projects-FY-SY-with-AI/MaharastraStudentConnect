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

class NvidiaNimProviderAdapter : AIProvider {
    override val name: String = "NVIDIA NIM AI"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val apiKeys = listOf(
        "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",
        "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"
    )

    private val modelsToTry = listOf(
        "meta/llama-3.3-70b-instruct",
        "nvidia/llama-3.1-nemotron-70b-instruct",
        "meta/llama3-70b-instruct"
    )

    override suspend fun isAvailable(): Boolean {
        return apiKeys.any { it.isNotBlank() }
    }

    override suspend fun generateResponse(request: AIRequest): AIResponse = withContext(Dispatchers.IO) {
        val fullPrompt = if (!request.studentContext.isNullOrBlank()) {
            "Student Context:\n${request.studentContext}\n\nUser Question: ${request.prompt}"
        } else {
            request.prompt
        }

        var lastException: Exception? = null

        for (key in apiKeys) {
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
                        put("max_tokens", 1024)
                    }

                    val okReq = Request.Builder()
                        .url("https://integrate.api.nvidia.com/v1/chat/completions")
                        .addHeader("Authorization", "Bearer $key")
                        .addHeader("Content-Type", "application/json")
                        .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                        .build()

                    val resp = client.newCall(okReq).execute()
                    val bodyStr = resp.body?.string() ?: ""

                    if (!resp.isSuccessful) {
                        throw RuntimeException("NVIDIA NIM HTTP ${resp.code} ($model): $bodyStr")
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
                    throw RuntimeException("NVIDIA NIM returned empty choice ($model)")
                } catch (e: Exception) {
                    lastException = e
                }
            }
        }

        throw lastException ?: RuntimeException("All NVIDIA NIM keys and models failed")
    }
}
