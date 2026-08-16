package com.example.services.ai.resilience

import com.example.data.models.CircuitState
import com.example.data.models.ProviderHealth
import java.util.concurrent.ConcurrentHashMap

class AiCircuitBreaker(
    private val failureThreshold: Int = 3,
    private val cooldownDurationMs: Long = 45000L // 45s cooldown
) {
    private data class CircuitRecord(
        var state: CircuitState = CircuitState.CLOSED,
        var consecutiveFailures: Int = 0,
        var lastFailureTimestamp: Long = 0,
        var halfOpenAttempts: Int = 0
    )

    private val circuits = ConcurrentHashMap<String, CircuitRecord>()

    fun canExecute(providerName: String): Boolean {
        val record = circuits.computeIfAbsent(providerName) { CircuitRecord() }
        val now = System.currentTimeMillis()

        return when (record.state) {
            CircuitState.CLOSED -> true
            CircuitState.OPEN -> {
                if (now - record.lastFailureTimestamp > cooldownDurationMs) {
                    record.state = CircuitState.HALF_OPEN
                    record.halfOpenAttempts = 0
                    true
                } else {
                    false
                }
            }
            CircuitState.HALF_OPEN -> {
                record.halfOpenAttempts < 2
            }
        }
    }

    fun recordSuccess(providerName: String) {
        val record = circuits.computeIfAbsent(providerName) { CircuitRecord() }
        record.consecutiveFailures = 0
        record.state = CircuitState.CLOSED
        record.halfOpenAttempts = 0
    }

    fun recordFailure(providerName: String, errorReason: String? = null) {
        val record = circuits.computeIfAbsent(providerName) { CircuitRecord() }
        record.lastFailureTimestamp = System.currentTimeMillis()
        record.consecutiveFailures++

        if (record.state == CircuitState.HALF_OPEN || record.consecutiveFailures >= failureThreshold) {
            record.state = CircuitState.OPEN
        }
    }

    fun recordFailure(providerName: String, exception: Throwable) {
        recordFailure(providerName, exception.message)
    }

    fun getState(providerName: String): CircuitState = getCircuitState(providerName)

    fun getCircuitState(providerName: String): CircuitState {
        val record = circuits[providerName] ?: return CircuitState.CLOSED
        val now = System.currentTimeMillis()
        if (record.state == CircuitState.OPEN && now - record.lastFailureTimestamp > cooldownDurationMs) {
            return CircuitState.HALF_OPEN
        }
        return record.state
    }

    fun reset(providerName: String) {
        circuits.remove(providerName)
    }
}
