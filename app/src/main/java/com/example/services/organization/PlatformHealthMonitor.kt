package com.example.services.organization

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlatformHealthStats(
    val healthyConnectorsCount: Int = 4,
    val degradedConnectorsCount: Int = 0,
    val failingConnectorsCount: Int = 0,
    val totalOpportunitiesDiscovered: Int = 128,
    val deduplicatedMergedCount: Int = 34,
    val staleOpportunitiesArchived: Int = 12,
    val pendingModerationCount: Int = 3,
    val activeRiskSignalsCount: Int = 2,
    val averageSyncLatencyMs: Long = 255L,
    val lastSyncCompletedAt: Long = System.currentTimeMillis() - 900000L
)

class PlatformHealthMonitor {

    private val _healthStats = MutableStateFlow(PlatformHealthStats())
    val healthStats: StateFlow<PlatformHealthStats> = _healthStats.asStateFlow()

    fun updateStats(stats: PlatformHealthStats) {
        _healthStats.value = stats
    }
}
