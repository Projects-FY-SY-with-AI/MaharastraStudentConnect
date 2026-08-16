package com.example.services.ai.resilience

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

class AiQuotaTracker {
    private val providerDailyCounts = ConcurrentHashMap<String, AtomicInteger>()
    private var lastResetDay = System.currentTimeMillis() / (24 * 3600 * 1000)

    private fun checkDayRollover() {
        val currentDay = System.currentTimeMillis() / (24 * 3600 * 1000)
        if (currentDay != lastResetDay) {
            providerDailyCounts.clear()
            lastResetDay = currentDay
        }
    }

    fun canConsume(providerName: String, maxPerDay: Int = 1000): Boolean {
        checkDayRollover()
        val current = getDailyCount(providerName)
        return current < maxPerDay
    }

    fun recordRequest(providerName: String): Int {
        checkDayRollover()
        val counter = providerDailyCounts.computeIfAbsent(providerName) { AtomicInteger(0) }
        return counter.incrementAndGet()
    }

    fun getDailyCount(providerName: String): Int {
        checkDayRollover()
        return providerDailyCounts[providerName]?.get() ?: 0
    }

    fun getDailySummary(): Map<String, Int> {
        checkDayRollover()
        return providerDailyCounts.mapValues { it.value.get() }
    }
}
