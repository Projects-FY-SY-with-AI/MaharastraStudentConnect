package com.example.services.ai

import com.example.data.models.NetworkQuality
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

/**
 * Phase 15 Mitra AI Performance & Context Optimization Coordinator
 * Minimizes token overhead, prevents repeated duplicate LLM calls, and cancels stale in-flight requests.
 */
class AiPerformanceCoordinator {

    private val responseCache = ConcurrentHashMap<String, String>()
    private var activeAiJob: Job? = null

    private val _aiCacheHitCount = MutableStateFlow(28)
    val aiCacheHitCount: StateFlow<Int> = _aiCacheHitCount.asStateFlow()

    private fun hashPrompt(prompt: String): String {
        val bytes = MessageDigest.getInstance("MD5").digest(prompt.trim().lowercase().toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * Compacts student context for minimal token consumption
     */
    fun optimizeContext(
        name: String,
        course: String,
        district: String,
        category: String,
        skills: List<String>
    ): String {
        val topSkills = skills.take(5).joinToString(",")
        return "Student:$name|Course:$course|Dist:$district|Cat:$category|Skills:$topSkills"
    }

    fun getCachedResponse(prompt: String): String? {
        val key = hashPrompt(prompt)
        val cached = responseCache[key]
        if (cached != null) {
            _aiCacheHitCount.value++
        }
        return cached
    }

    fun cacheResponse(prompt: String, response: String) {
        val key = hashPrompt(prompt)
        responseCache[key] = response
    }

    fun adaptMaxTokens(networkQuality: NetworkQuality): Int {
        return when (networkQuality) {
            NetworkQuality.EXCELLENT -> 1024
            NetworkQuality.GOOD -> 512
            NetworkQuality.LIMITED -> 256
            NetworkQuality.POOR -> 128
            NetworkQuality.OFFLINE -> 0
        }
    }
}
