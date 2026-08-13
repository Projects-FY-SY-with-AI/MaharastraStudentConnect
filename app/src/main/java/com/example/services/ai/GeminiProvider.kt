package com.example.services.ai

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiProvider : AIProvider {
    override val name: String = "Gemini AI"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val modelsToTry = listOf("gemini-2.0-flash", "gemini-1.5-flash")

    override suspend fun isAvailable(): Boolean {
        val key = getApiKey()
        return key.isNotBlank() && key != "MY_GEMINI_API_KEY" && key != "null"
    }

    private fun getApiKey(): String {
        return try {
            val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
            field.get(null)?.toString() ?: ""
        } catch (e: Throwable) {
            ""
        }
    }

    override suspend fun generateResponse(request: AIRequest): AIResponse = withContext(Dispatchers.IO) {
        val key = getApiKey()
        if (!isAvailable()) {
            throw IllegalStateException("Gemini API Key is not configured.")
        }

        val fullPrompt = if (!request.studentContext.isNullOrBlank()) {
            "Student Context:\n${request.studentContext}\n\nUser Question: ${request.prompt}"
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
                val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$key"

                val okReq = Request.Builder()
                    .url(url)
                    .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                val resp = client.newCall(okReq).execute()
                val bodyStr = resp.body?.string() ?: ""

                if (!resp.isSuccessful) {
                    throw RuntimeException("Gemini model $model error code: ${resp.code}, body: $bodyStr")
                }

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

                return@withContext AIResponse(
                    text = textResult,
                    providerName = name,
                    modelName = model,
                    isFallback = false
                )
            } catch (e: Exception) {
                lastException = e
            }
        }

        throw lastException ?: RuntimeException("All Gemini models failed")
    }
}
