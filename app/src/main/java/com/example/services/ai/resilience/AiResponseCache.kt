package com.example.services.ai.resilience

import android.util.LruCache
import com.example.data.models.AiResponse
import java.security.MessageDigest

class AiResponseCache(
    maxSize: Int = 100
) {
    private val memoryCache = LruCache<String, Pair<AiResponse, Long>>(maxSize)
    private val defaultTtlMs = 4 * 3600 * 1000L // 4 hours

    private fun hashKey(taskType: String, prompt: String, studentContext: String?): String {
        val raw = "$taskType|${prompt.trim().lowercase()}|${studentContext?.trim().orEmpty()}"
        val bytes = MessageDigest.getInstance("MD5").digest(raw.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun get(taskType: String, prompt: String, studentContext: String?): AiResponse? {
        val key = hashKey(taskType, prompt, studentContext)
        val entry = memoryCache.get(key) ?: return null
        val now = System.currentTimeMillis()
        if (now > entry.second) {
            memoryCache.remove(key)
            return null
        }
        return entry.first
    }

    fun get(prompt: String, taskType: com.example.data.models.AiTaskType): AiResponse? {
        return get(taskType.name, prompt, null)
    }

    fun put(taskType: String, prompt: String, studentContext: String?, response: AiResponse, ttlMs: Long = defaultTtlMs) {
        val key = hashKey(taskType, prompt, studentContext)
        val expiresAt = System.currentTimeMillis() + ttlMs
        memoryCache.put(key, Pair(response, expiresAt))
    }

    fun put(prompt: String, taskType: com.example.data.models.AiTaskType, response: AiResponse, ttlMs: Long = defaultTtlMs) {
        put(taskType.name, prompt, null, response, ttlMs)
    }

    fun clear() {
        memoryCache.evictAll()
    }
}
