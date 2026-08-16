package com.example.services.ai

import com.example.data.models.*
import com.example.services.ai.resilience.AiKeyPoolManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class NvidiaNimProviderAdapter(
    private val keyPoolManager: AiKeyPoolManager? = null
) : AIProvider {
    override val name: String = "NVIDIA NIM AI"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val fallbackApiKeys = listOf(
        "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",
        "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"
    )

    private val modelsToTry = listOf(
        "meta/llama-3.3-70b-instruct",
        "nvidia/llama-3.1-nemotron-70b-instruct",
        "meta/llama3-70b-instruct"
    )

    override suspend fun isAvailable(): Boolean {
        val keys = getKeys()
        return keys.any { it.isNotBlank() }
    }

    override fun capabilities(): AiCapabilities {
        return AiCapabilities(
            supportsStreaming = true,
            supportsFunctionCalling = false,
            supportsVision = false,
            supportsJsonOutput = true,
            contextWindowTokens = 128000,
            supportedTaskTypes = listOf(
                AiTaskType.COMPLEX_REASONING,
                AiTaskType.SAFETY_CLASSIFICATION,
                AiTaskType.SEMANTIC_RETRIEVAL,
                AiTaskType.EXAM_STUDY_PLANNER,
                AiTaskType.CAREER_ROADMAP
            )
        )
    }

    override suspend fun healthCheck(): ProviderHealth = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        return@withContext try {
            if (isAvailable()) {
                ProviderHealth(providerName = name, isAvailable = true, latencyMs = System.currentTimeMillis() - start, message = "Ready")
            } else {
                ProviderHealth(providerName = name, isAvailable = false, latencyMs = 0, message = "No valid NVIDIA keys")
            }
        } catch (e: Exception) {
            ProviderHealth(providerName = name, isAvailable = false, latencyMs = System.currentTimeMillis() - start, message = e.localizedMessage ?: "Error")
        }
    }

    private fun getKeys(): List<String> {
        val pooled = keyPoolManager?.getHealthyKeys("NVIDIA_NIM")?.map { it.apiKey }
        return if (!pooled.isNullOrEmpty()) pooled else fallbackApiKeys
    }

    override suspend fun generate(request: AiRequest): com.example.data.models.AiResponse = withContext(Dispatchers.IO) {
        val fullPrompt = if (!request.studentContext.isNullOrBlank()) {
            "Student Context:\n${request.studentContext}\n\nUser Question: ${request.prompt}"
        } else {
            request.prompt
        }

        var lastException: Exception? = null
        val keys = getKeys()

        for (key in keys) {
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
                        keyPoolManager?.reportKeyFailure("NVIDIA_NIM", key)
                        throw RuntimeException("NVIDIA NIM HTTP ${resp.code} ($model): $bodyStr")
                    }

                    val jsonObj = JSONObject(bodyStr)
                    val choices = jsonObj.optJSONArray("choices")
                    if (choices != null && choices.length() > 0) {
                        val firstChoice = choices.getJSONObject(0)
                        val messageObj = firstChoice.optJSONObject("message")
                        val contentText = messageObj?.optString("content") ?: ""
                        if (contentText.isNotBlank()) {
                            keyPoolManager?.reportKeySuccess("NVIDIA_NIM", key)
                            return@withContext com.example.data.models.AiResponse(
                                text = contentText.trim(),
                                providerName = name,
                                modelName = model,
                                isFallback = false,
                                taskType = request.taskType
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

    override suspend fun stream(request: AiRequest): Flow<AiStreamEvent> = flow {
        emit(AiStreamEvent.Token("Processing via NVIDIA NIM...\n"))
        try {
            val resp = generate(request)
            val words = resp.text.split(" ")
            for (chunk in words.chunked(3)) {
                emit(AiStreamEvent.Token(chunk.joinToString(" ") + " "))
                kotlinx.coroutines.delay(20)
            }
            emit(AiStreamEvent.Completed(resp))
        } catch (e: Exception) {
            emit(AiStreamEvent.Error(e.message ?: "Streaming error"))
        }
    }.flowOn(Dispatchers.IO)
}

