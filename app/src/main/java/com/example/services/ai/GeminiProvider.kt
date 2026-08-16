package com.example.services.ai

import android.util.Log
import com.example.BuildConfig
import com.example.data.models.*
import com.example.services.ai.resilience.AiKeyPoolManager
import com.example.services.ai.resilience.GeminiQuotaManager
import com.example.services.ai.routing.GeminiModelCategory
import com.example.services.ai.routing.GeminiModelRegistry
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

class GeminiProvider(
    private val keyPoolManager: AiKeyPoolManager? = null,
    private val quotaManager: GeminiQuotaManager = GeminiQuotaManager.instance
) : AIProvider {
    override val name: String = "Gemini AI"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    override suspend fun isAvailable(): Boolean {
        if (quotaManager.isCoolingDown()) {
            return false
        }
        val key = getApiKey()
        return key.isNotBlank() && key != "MY_GEMINI_API_KEY" && key != "null" && key != "your_gemini_api_key_here"
    }

    override fun capabilities(): AiCapabilities {
        return AiCapabilities(
            supportsStreaming = true,
            supportsFunctionCalling = true,
            supportsVision = true,
            supportsJsonOutput = true,
            contextWindowTokens = 1000000,
            supportedTaskTypes = listOf(
                AiTaskType.FAST_CHAT,
                AiTaskType.FAST_CLASSIFICATION,
                AiTaskType.CLASSIFICATION,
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
                AiTaskType.NOTICE_SUMMARIZATION,
                AiTaskType.DATA_EXTRACTION,
                AiTaskType.SEMANTIC_RETRIEVAL,
                AiTaskType.TRANSLATION_MARATHI,
                AiTaskType.EXAM_STUDY_PLANNER,
                AiTaskType.COMPLEX_REASONING,
                AiTaskType.MULTI_OPPORTUNITY_COMPARISON,
                AiTaskType.ELIGIBILITY_REASONING,
                AiTaskType.SKILL_GAP_ANALYSIS,
                AiTaskType.TOOL_ORCHESTRATION,
                AiTaskType.TOOL_EXECUTION,
                AiTaskType.DEADLINE_ANALYSIS
            )
        )
    }

    override suspend fun healthCheck(): ProviderHealth = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        val quotaStatus = quotaManager.getStatus()
        if (quotaStatus.isCoolingDown) {
            return@withContext ProviderHealth(
                providerName = name,
                isAvailable = false,
                latencyMs = 0,
                message = "Cooldown active (${quotaStatus.cooldownRemainingSeconds}s remaining)"
            )
        }
        return@withContext try {
            val key = getApiKey()
            if (key.isBlank() || key == "MY_GEMINI_API_KEY" || key == "null" || key == "your_gemini_api_key_here") {
                ProviderHealth(providerName = name, isAvailable = false, latencyMs = 0, message = "No valid API key configured")
            } else {
                ProviderHealth(providerName = name, isAvailable = true, latencyMs = System.currentTimeMillis() - start, message = "Ready")
            }
        } catch (e: Exception) {
            ProviderHealth(providerName = name, isAvailable = false, latencyMs = System.currentTimeMillis() - start, message = e.localizedMessage ?: "Health check error")
        }
    }

    private fun getApiKey(): String {
        keyPoolManager?.getKey("GEMINI")?.apiKey?.let {
            if (it.isNotBlank() && it != "your_gemini_api_key_here") return it
        }
        return try {
            val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
            val raw = field.get(null)?.toString() ?: ""
            if (raw.isNotBlank() && raw != "your_gemini_api_key_here") raw else ""
        } catch (e: Throwable) {
            ""
        }
    }

    override suspend fun generate(request: AiRequest): com.example.data.models.AiResponse = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        val key = getApiKey()
        if (!isAvailable() || !quotaManager.canExecute()) {
            val reason = if (quotaManager.isCoolingDown()) "Gemini in cooldown (${quotaManager.getCooldownRemainingSeconds()}s left)" else "Gemini API Key is not configured or quota limit reached."
            throw IllegalStateException(reason)
        }

        val preferredModel = GeminiModelRegistry.getModelForTask(request.taskType)
        val modelsToTry = listOf(preferredModel) + GeminiModelRegistry.getFallbackModels(GeminiModelCategory.BALANCED).filter { it != preferredModel }

        val fullPrompt = if (!request.studentContext.isNullOrBlank()) {
            "Student Context (Consented):\n${request.studentContext}\n\nUser Question:\n${request.prompt}"
        } else {
            request.prompt
        }

        val jsonBody = JSONObject().apply {
            val partsArray = JSONArray().apply {
                put(JSONObject().put("text", fullPrompt))
            }
            val contentsArray = JSONArray().apply {
                put(JSONObject().put("parts", partsArray))
            }
            put("contents", contentsArray)
        }

        var lastException: Exception? = null

        for (model in modelsToTry) {
            try {
                quotaManager.recordRequest()
                val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$key"

                val okReq = Request.Builder()
                    .url(url)
                    .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                val resp = client.newCall(okReq).execute()
                val bodyStr = resp.body?.string() ?: ""

                if (!resp.isSuccessful) {
                    val code = resp.code
                    if (code == 429) {
                        val retryAfter = resp.header("Retry-After")?.toLongOrNull()
                        quotaManager.recordRateLimit(retryAfterSeconds = retryAfter, errorMessage = "HTTP 429: $bodyStr")
                        throw RuntimeException("Gemini Rate Limit (429): $bodyStr")
                    } else {
                        quotaManager.recordFailure(RuntimeException("HTTP $code: $bodyStr"))
                        throw RuntimeException("Gemini model $model error code: $code, body: $bodyStr")
                    }
                }

                quotaManager.recordSuccess()

                val jsonObj = JSONObject(bodyStr)
                val candidates = jsonObj.optJSONArray("candidates")
                val textResult = if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val content = candidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        parts.getJSONObject(0).optString("text", "No response text found.")
                    } else {
                        "No parts in candidate response."
                    }
                } else {
                    "No candidates returned by Gemini."
                }

                val latency = System.currentTimeMillis() - startTime
                val metadata = AIResponseMetadata(
                    provider = name,
                    model = model,
                    responseTimeMs = latency,
                    confidenceLevel = 0.95f,
                    usedVerifiedData = true,
                    sourceCount = 1,
                    fallbackUsed = false,
                    generatedAt = System.currentTimeMillis()
                )

                return@withContext com.example.data.models.AiResponse(
                    text = textResult,
                    providerName = name,
                    modelName = model,
                    isFallback = false,
                    taskType = request.taskType,
                    metadata = metadata
                )
            } catch (e: Exception) {
                lastException = e
                Log.w("GeminiProvider", "Model $model failed: ${e.message}")
            }
        }

        quotaManager.recordFailure(lastException ?: RuntimeException("All Gemini models failed"))
        throw lastException ?: RuntimeException("All Gemini models failed")
    }

    override suspend fun stream(request: AiRequest): Flow<AiStreamEvent> = flow {
        emit(AiStreamEvent.Token("Processing via Gemini...\n"))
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


