package com.example.services.ai.resilience

import android.util.Log
import com.example.data.models.CircuitState
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.max

data class GeminiQuotaStatus(
    val requestsToday: Int,
    val requestsThisMinute: Int,
    val isCoolingDown: Boolean,
    val cooldownRemainingSeconds: Long,
    val consecutiveFailures: Int,
    val circuitState: CircuitState,
    val lastErrorMessage: String?
)

class GeminiQuotaManager(
    private val maxRequestsPerMinute: Int = 15,
    private val maxRequestsPerDay: Int = 1500,
    private val defaultCooldownMs: Long = 60_000L // 60 seconds
) {
    companion object {
        val instance: GeminiQuotaManager by lazy { GeminiQuotaManager() }
    }

    private val dailyCount = AtomicInteger(0)
    private val minuteCount = AtomicInteger(0)
    private val consecutiveFailures = AtomicInteger(0)
    private val lastMinuteTimestamp = AtomicLong(System.currentTimeMillis() / 60_000)
    private val lastDayTimestamp = AtomicLong(System.currentTimeMillis() / (24 * 3600 * 1000))
    private val cooldownUntilTimestamp = AtomicLong(0L)
    private var lastErrorMessage: String? = null

    private fun checkWindowRollOver() {
        val now = System.currentTimeMillis()
        val currentMinute = now / 60_000
        val currentDay = now / (24 * 3600 * 1000)

        if (currentMinute != lastMinuteTimestamp.get()) {
            minuteCount.set(0)
            lastMinuteTimestamp.set(currentMinute)
        }

        if (currentDay != lastDayTimestamp.get()) {
            dailyCount.set(0)
            lastDayTimestamp.set(currentDay)
        }
    }

    fun canExecute(): Boolean {
        checkWindowRollOver()
        val now = System.currentTimeMillis()

        // 1. Check if in cooldown
        if (now < cooldownUntilTimestamp.get()) {
            return false
        }

        // 2. Check minute rate limit
        if (minuteCount.get() >= maxRequestsPerMinute) {
            Log.w("GeminiQuotaManager", "Minute rate limit reached (${minuteCount.get()}/$maxRequestsPerMinute RPM)")
            return false
        }

        // 3. Check daily quota limit
        if (dailyCount.get() >= maxRequestsPerDay) {
            Log.w("GeminiQuotaManager", "Daily quota limit reached (${dailyCount.get()}/$maxRequestsPerDay RPD)")
            return false
        }

        return true
    }

    fun recordRequest() {
        checkWindowRollOver()
        minuteCount.incrementAndGet()
        dailyCount.incrementAndGet()
    }

    fun recordSuccess() {
        consecutiveFailures.set(0)
        lastErrorMessage = null
    }

    fun recordRateLimit(retryAfterSeconds: Long? = null, errorMessage: String? = "Quota / Rate Limit Exceeded (HTTP 429)") {
        val now = System.currentTimeMillis()
        val cooldownMs = if (retryAfterSeconds != null && retryAfterSeconds > 0) {
            max(retryAfterSeconds * 1000L, 10_000L)
        } else {
            val failureCount = consecutiveFailures.incrementAndGet()
            // Exponential backoff: 60s, 120s, 180s... max 300s
            val multiplier = failureCount.coerceIn(1, 5)
            defaultCooldownMs * multiplier
        }

        cooldownUntilTimestamp.set(now + cooldownMs)
        lastErrorMessage = errorMessage
        Log.w("GeminiQuotaManager", "Gemini rate limited. Cooling down for ${cooldownMs / 1000}s. Reason: $errorMessage")
    }

    fun recordFailure(error: Throwable) {
        val msg = error.localizedMessage ?: error.message ?: "Unknown Gemini error"
        lastErrorMessage = msg
        val count = consecutiveFailures.incrementAndGet()
        if (msg.contains("429", ignoreCase = true) ||
            msg.contains("RESOURCE_EXHAUSTED", ignoreCase = true) ||
            msg.contains("quota", ignoreCase = true)
        ) {
            recordRateLimit(errorMessage = msg)
        } else if (count >= 3) {
            cooldownUntilTimestamp.set(System.currentTimeMillis() + 30_000L)
        }
    }

    fun isCoolingDown(): Boolean {
        return System.currentTimeMillis() < cooldownUntilTimestamp.get()
    }

    fun getCooldownRemainingSeconds(): Long {
        val remainingMs = cooldownUntilTimestamp.get() - System.currentTimeMillis()
        return if (remainingMs > 0) remainingMs / 1000 else 0L
    }

    fun resetCooldown() {
        cooldownUntilTimestamp.set(0L)
        consecutiveFailures.set(0)
        lastErrorMessage = null
    }

    fun getStatus(): GeminiQuotaStatus {
        checkWindowRollOver()
        val now = System.currentTimeMillis()
        val isCooldown = now < cooldownUntilTimestamp.get()
        val remainingSec = if (isCooldown) (cooldownUntilTimestamp.get() - now) / 1000 else 0L
        val circuit = when {
            isCooldown -> CircuitState.OPEN
            consecutiveFailures.get() in 1..2 -> CircuitState.HALF_OPEN
            else -> CircuitState.CLOSED
        }

        return GeminiQuotaStatus(
            requestsToday = dailyCount.get(),
            requestsThisMinute = minuteCount.get(),
            isCoolingDown = isCooldown,
            cooldownRemainingSeconds = remainingSec,
            consecutiveFailures = consecutiveFailures.get(),
            circuitState = circuit,
            lastErrorMessage = lastErrorMessage
        )
    }
}
