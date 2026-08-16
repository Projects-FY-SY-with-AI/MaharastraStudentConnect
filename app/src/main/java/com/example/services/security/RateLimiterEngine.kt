package com.example.services.security

import com.example.data.models.RateLimitAction
import com.example.data.models.RateLimitState
import com.example.data.models.RateLimitStatus
import java.util.concurrent.ConcurrentHashMap

/**
 * Phase 14 Rate Limiting & Abuse Prevention Engine
 * Token bucket implementation for throttling sensitive platform endpoints.
 */
class RateLimiterEngine {

    private data class RequestTracker(
        var requestTimestamps: MutableList<Long> = mutableListOf(),
        var blockedUntil: Long = 0L
    )

    private val userActionBuckets = ConcurrentHashMap<String, RequestTracker>()

    private fun getBucketKey(userId: String, action: RateLimitAction): String = "${userId}_${action.name}"

    fun checkAndRecordAction(userId: String, action: RateLimitAction): RateLimitState {
        val key = getBucketKey(userId, action)
        val now = System.currentTimeMillis()
        val windowMs = 60_000L // 1 minute sliding window

        val tracker = userActionBuckets.computeIfAbsent(key) { RequestTracker() }

        synchronized(tracker) {
            // Check if in cooldown
            if (now < tracker.blockedUntil) {
                val remainingSec = (tracker.blockedUntil - now) / 1000
                return RateLimitState(
                    action = action,
                    status = RateLimitStatus.REQUIRES_COOLDOWN,
                    remainingRequests = 0,
                    resetInSeconds = remainingSec,
                    message = "Too many requests. Please wait $remainingSec seconds before retrying ${action.name}."
                )
            }

            // Prune expired timestamps
            tracker.requestTimestamps.removeAll { it < (now - windowMs) }

            val count = tracker.requestTimestamps.size
            val maxAllowed = action.maxRequestsPerMinute

            if (count >= maxAllowed) {
                // Apply cooldown
                tracker.blockedUntil = now + (action.cooldownSeconds * 1000L)
                return RateLimitState(
                    action = action,
                    status = RateLimitStatus.TEMPORARILY_BLOCKED,
                    remainingRequests = 0,
                    resetInSeconds = action.cooldownSeconds.toLong(),
                    message = "Rate limit exceeded for ${action.name}. Action temporarily blocked for ${action.cooldownSeconds}s."
                )
            }

            // Allow request
            tracker.requestTimestamps.add(now)
            val remaining = maxAllowed - tracker.requestTimestamps.size
            val status = if (remaining <= 2) RateLimitStatus.THROTTLED else RateLimitStatus.ALLOWED

            return RateLimitState(
                action = action,
                status = status,
                remainingRequests = remaining,
                resetInSeconds = 60L,
                message = if (status == RateLimitStatus.THROTTLED) "Approaching rate limit ($remaining remaining)." else "Request permitted."
            )
        }
    }

    fun resetRateLimitForUser(userId: String, action: RateLimitAction) {
        val key = getBucketKey(userId, action)
        userActionBuckets.remove(key)
    }
}
