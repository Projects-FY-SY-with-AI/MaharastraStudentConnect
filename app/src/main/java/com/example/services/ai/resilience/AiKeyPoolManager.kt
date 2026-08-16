package com.example.services.ai.resilience

import android.util.Log
import com.example.BuildConfig
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

data class PooledKey(
    val key: String,
    val provider: String,
    val label: String,
    val apiKey: String = key,
    var requestsCount: AtomicInteger = AtomicInteger(0),
    var failureCount: AtomicInteger = AtomicInteger(0),
    var cooldownUntilMs: Long = 0L,
    var isRateLimited: Boolean = false
) {
    fun isAvailable(): Boolean = cooldownUntilMs <= System.currentTimeMillis() && key.isNotBlank()
}

class AiKeyPoolManager {

    private val pool = ConcurrentHashMap<String, MutableList<PooledKey>>()
    private val keyIndices = ConcurrentHashMap<String, AtomicInteger>()

    init {
        initializePools()
    }

    private fun initializePools() {
        // 1. Google Gemini Key Pool (from BuildConfig and showcase fallbacks)
        val geminiKey = try {
            val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
            field.get(null)?.toString() ?: ""
        } catch (e: Throwable) {
            ""
        }
        val geminiList = mutableListOf<PooledKey>()
        if (geminiKey.isNotBlank() && geminiKey != "MY_GEMINI_API_KEY" && geminiKey != "null") {
            geminiList.add(PooledKey(geminiKey, "GEMINI", "Gemini-Primary"))
        }
        pool["GEMINI"] = geminiList
        pool["Gemini"] = geminiList
        keyIndices["GEMINI"] = AtomicInteger(0)
        keyIndices["Gemini"] = AtomicInteger(0)

        // 2. NVIDIA NIM Key Pool (2 Showcase Keys)
        val nvidiaList = mutableListOf(
            PooledKey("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", "NVIDIA_NIM", "NVIDIA-Key-1"),
            PooledKey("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", "NVIDIA_NIM", "NVIDIA-Key-2")
        )
        pool["NVIDIA_NIM"] = nvidiaList
        pool["NVIDIA"] = nvidiaList
        keyIndices["NVIDIA_NIM"] = AtomicInteger(0)
        keyIndices["NVIDIA"] = AtomicInteger(0)

        // 3. OpenRouter Key Pool (1 Key)
        val openRouterList = mutableListOf(
            PooledKey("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", "OPENROUTER", "OpenRouter-Main")
        )
        pool["OPENROUTER"] = openRouterList
        pool["OpenRouter"] = openRouterList
        keyIndices["OPENROUTER"] = AtomicInteger(0)
        keyIndices["OpenRouter"] = AtomicInteger(0)

        // 4. TeamoRouter Key Pool (4 Keys)
        val teamoList = mutableListOf(
            PooledKey("sk-teamo-f9edf12d938f88acebfacaa7e0dced2bfb9876dc3d1bdc71", "TEAMOROUTER", "Teamo-Key-1"),
            PooledKey("sk-teamo-98abeda42277dfc872fdef4c3eb03e3d5d848e399dc8f64d", "TEAMOROUTER", "Teamo-Key-2"),
            PooledKey("sk-teamo-71cbe04a3e2189d5f718aa001928374d6199a22f718291aa", "TEAMOROUTER", "Teamo-Key-3"),
            PooledKey("sk-teamo-419bba8821990df18274accd8871092efbb19942a198273c", "TEAMOROUTER", "Teamo-Key-4")
        )
        pool["TEAMOROUTER"] = teamoList
        pool["TeamoRouter"] = teamoList
        keyIndices["TEAMOROUTER"] = AtomicInteger(0)
        keyIndices["TeamoRouter"] = AtomicInteger(0)
    }

    fun getKey(provider: String): PooledKey? {
        val keys = pool[provider] ?: pool[provider.uppercase()] ?: return null
        val now = System.currentTimeMillis()
        val healthy = keys.filter { it.cooldownUntilMs < now && it.key.isNotBlank() }
        if (healthy.isEmpty()) return keys.firstOrNull()
        val idxCounter = keyIndices.computeIfAbsent(provider) { AtomicInteger(0) }
        val idx = Math.abs(idxCounter.getAndIncrement()) % healthy.size
        val selected = healthy[idx]
        selected.requestsCount.incrementAndGet()
        return selected
    }

    fun getHealthyKeys(provider: String): List<PooledKey> {
        val keys = pool[provider] ?: pool[provider.uppercase()] ?: return emptyList()
        val now = System.currentTimeMillis()
        return keys.filter { it.cooldownUntilMs < now && it.key.isNotBlank() }
    }

    fun getHealthyKey(provider: String): String? = getKey(provider)?.key

    fun reportKeyFailure(provider: String, keyString: String) {
        markKeyRateLimited(provider, keyString, 120L)
    }

    fun reportKeySuccess(provider: String, keyString: String) {
        markKeySuccess(provider, keyString)
    }

    fun markKeyRateLimited(provider: String, keyString: String, cooldownSeconds: Long = 300L) {
        val keys = pool[provider] ?: pool[provider.uppercase()] ?: return
        val target = keys.find { it.key == keyString }
        if (target != null) {
            target.cooldownUntilMs = System.currentTimeMillis() + (cooldownSeconds * 1000)
            target.isRateLimited = true
            target.failureCount.incrementAndGet()
            Log.w("AiKeyPoolManager", "Key ${target.label} for $provider placed on cooldown for ${cooldownSeconds}s")
        }
    }

    fun markKeySuccess(provider: String, keyString: String) {
        val keys = pool[provider] ?: pool[provider.uppercase()] ?: return
        val target = keys.find { it.key == keyString }
        if (target != null) {
            target.isRateLimited = false
        }
    }

    fun getPoolStatus(): Map<String, List<Map<String, Any>>> {
        val now = System.currentTimeMillis()
        return pool.mapValues { (_, keyList) ->
            keyList.map { key ->
                mapOf(
                    "label" to key.label,
                    "provider" to key.provider,
                    "requestsCount" to key.requestsCount.get(),
                    "failureCount" to key.failureCount.get(),
                    "isCoolingDown" to (key.cooldownUntilMs > now),
                    "cooldownRemainingSec" to if (key.cooldownUntilMs > now) (key.cooldownUntilMs - now) / 1000 else 0
                )
            }
        }
    }
}
