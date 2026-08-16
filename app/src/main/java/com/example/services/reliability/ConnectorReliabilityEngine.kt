package com.example.services.reliability

import com.example.data.models.CircuitBreakerMetrics
import com.example.data.models.CircuitBreakerState
import com.example.data.models.ConnectorHealthStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

/**
 * Phase 15 Connector Reliability Engine & Circuit Breaker
 * Isolates external connector outages (MahaDBT, SPPU portal, DTE, AI APIs)
 * to guarantee resilience and seamless fallback to cached verified data.
 */
class ConnectorReliabilityEngine {

    private val circuitBreakers = ConcurrentHashMap<String, CircuitBreakerMetrics>()

    private val _connectorStatuses = MutableStateFlow<Map<String, ConnectorHealthStatus>>(
        mapOf(
            "src_mahadbt" to ConnectorHealthStatus.HEALTHY,
            "src_sppu_notices" to ConnectorHealthStatus.HEALTHY,
            "src_mu_exams" to ConnectorHealthStatus.HEALTHY,
            "src_dte_tech" to ConnectorHealthStatus.HEALTHY,
            "src_internshala" to ConnectorHealthStatus.HEALTHY,
            "src_mitra_ai" to ConnectorHealthStatus.HEALTHY
        )
    )
    val connectorStatuses: StateFlow<Map<String, ConnectorHealthStatus>> = _connectorStatuses.asStateFlow()

    private val _circuitBreakerStates = MutableStateFlow<List<CircuitBreakerMetrics>>(
        listOf(
            CircuitBreakerMetrics(connectorId = "src_mahadbt", state = CircuitBreakerState.CLOSED, failureCount = 0),
            CircuitBreakerMetrics(connectorId = "src_sppu_notices", state = CircuitBreakerState.CLOSED, failureCount = 0),
            CircuitBreakerMetrics(connectorId = "src_mu_exams", state = CircuitBreakerState.CLOSED, failureCount = 0),
            CircuitBreakerMetrics(connectorId = "src_dte_tech", state = CircuitBreakerState.CLOSED, failureCount = 0)
        )
    )
    val circuitBreakerStates: StateFlow<List<CircuitBreakerMetrics>> = _circuitBreakerStates.asStateFlow()

    fun getCircuitBreaker(connectorId: String): CircuitBreakerMetrics {
        return circuitBreakers.getOrPut(connectorId) {
            CircuitBreakerMetrics(connectorId = connectorId)
        }
    }

    /**
     * Executes external network/crawler call with Circuit Breaker and Stale Cache Fallback
     */
    suspend fun <T> executeWithResilience(
        connectorId: String,
        fallbackCache: suspend () -> T?,
        call: suspend () -> T
    ): T? = withContext(Dispatchers.IO) {
        val cb = getCircuitBreaker(connectorId)
        val now = System.currentTimeMillis()

        // 1. Check Circuit Breaker State
        if (cb.state == CircuitBreakerState.OPEN) {
            if (now - cb.lastStateChangeTimestamp > cb.recoveryTimeoutMs) {
                // Trip to HALF_OPEN to test recovery
                updateCircuitBreaker(cb.copy(state = CircuitBreakerState.HALF_OPEN, lastStateChangeTimestamp = now))
            } else {
                // Circuit is open; return cached fallback immediately without calling failing remote
                return@withContext fallbackCache()
            }
        }

        // 2. Execute with Retry & Exponential Backoff
        var attempts = 0
        val maxRetries = 2
        var lastException: Exception? = null

        while (attempts <= maxRetries) {
            try {
                val result = call()
                recordSuccess(connectorId)
                return@withContext result
            } catch (e: Exception) {
                lastException = e
                attempts++
                if (attempts <= maxRetries) {
                    val backoffMs = (2.0.pow(attempts.toDouble()) * 300L).toLong() + Random.nextLong(50, 150)
                    delay(min(backoffMs, 2000L))
                }
            }
        }

        // 3. Record failure and return fallback
        recordFailure(connectorId)
        return@withContext fallbackCache()
    }

    private fun recordSuccess(connectorId: String) {
        val cb = getCircuitBreaker(connectorId)
        val updated = if (cb.state == CircuitBreakerState.HALF_OPEN) {
            cb.copy(
                state = CircuitBreakerState.CLOSED,
                failureCount = 0,
                consecutiveSuccesses = cb.consecutiveSuccesses + 1,
                lastStateChangeTimestamp = System.currentTimeMillis()
            )
        } else {
            cb.copy(failureCount = 0, consecutiveSuccesses = cb.consecutiveSuccesses + 1)
        }
        updateCircuitBreaker(updated)
    }

    private fun recordFailure(connectorId: String) {
        val cb = getCircuitBreaker(connectorId)
        val newFailures = cb.failureCount + 1
        val newState = if (newFailures >= cb.failureThreshold || cb.state == CircuitBreakerState.HALF_OPEN) {
            CircuitBreakerState.OPEN
        } else {
            cb.state
        }
        val updated = cb.copy(
            state = newState,
            failureCount = newFailures,
            lastFailureTimestamp = System.currentTimeMillis(),
            lastStateChangeTimestamp = if (newState != cb.state) System.currentTimeMillis() else cb.lastStateChangeTimestamp
        )
        updateCircuitBreaker(updated)
    }

    private fun updateCircuitBreaker(updated: CircuitBreakerMetrics) {
        circuitBreakers[updated.connectorId] = updated
        _circuitBreakerStates.value = circuitBreakers.values.toList()

        val healthMap = _connectorStatuses.value.toMutableMap()
        healthMap[updated.connectorId] = when (updated.state) {
            CircuitBreakerState.CLOSED -> ConnectorHealthStatus.HEALTHY
            CircuitBreakerState.HALF_OPEN -> ConnectorHealthStatus.DEGRADED
            CircuitBreakerState.OPEN -> ConnectorHealthStatus.CIRCUIT_OPEN
        }
        _connectorStatuses.value = healthMap
    }
}
