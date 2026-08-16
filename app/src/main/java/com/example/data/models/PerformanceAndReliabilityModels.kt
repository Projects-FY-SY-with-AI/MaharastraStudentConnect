package com.example.data.models

import java.util.UUID

/**
 * Phase 15: Scalability, Performance, Reliability & Production Operations Models
 * Maharashtra Student Connect
 */

// ==========================================
// 1. PERFORMANCE MONITORING & TELEMETRY
// ==========================================

enum class PerformanceCategory {
    APP_STARTUP,
    DATABASE,
    NETWORK,
    SEARCH,
    SYNC,
    CONNECTOR,
    IMAGE_LOADING,
    AI_REQUEST,
    NAVIGATION,
    ROOM_DATABASE,
    SUPABASE,
    BACKGROUND_WORK
}

enum class PerformanceSeverity {
    OPTIMAL,
    ACCEPTABLE,
    WARNING,
    CRITICAL
}

data class PerformanceMetric(
    val metricId: String = UUID.randomUUID().toString(),
    val name: String,
    val category: PerformanceCategory,
    val durationMs: Long,
    val severity: PerformanceSeverity = PerformanceSeverity.OPTIMAL,
    val metadata: Map<String, String> = emptyMap(),
    val timestamp: Long = System.currentTimeMillis()
)

data class PerformanceSnapshot(
    val coldStartTimeMs: Long = 420L,
    val averageSearchLatencyMs: Long = 68L,
    val databaseQueryAvgMs: Long = 18L,
    val syncDurationAvgMs: Long = 1450L,
    val cacheHitRatePercentage: Int = 89,
    val connectorSuccessRatePercentage: Int = 98,
    val activeCircuitBreakersCount: Int = 0,
    val memoryUsageMb: Long = 64L,
    val timestamp: Long = System.currentTimeMillis()
)

data class PerformanceTelemetryEvent(
    val eventId: String = UUID.randomUUID().toString(),
    val category: PerformanceCategory,
    val operationName: String,
    val durationMs: Long,
    val wasCacheHit: Boolean = false,
    val isNetworkSuccess: Boolean = true,
    val networkQuality: String = "EXCELLENT",
    val timestamp: Long = System.currentTimeMillis()
)

// ==========================================
// 2. APP STARTUP OPTIMIZATION
// ==========================================

enum class StartupPriority {
    CRITICAL,   // Security, Session Auth, Core Identity, Navigation Shell
    HIGH,       // Active Student Profile, Priority Opportunities Cache
    NORMAL,     // Recent Notices, Deadlines, Journey Badges
    DEFERRED    // College Directory Preload, Full Catalog Sync, Analytics Snapshots
}

data class StartupTask(
    val taskId: String,
    val name: String,
    val priority: StartupPriority,
    val estimatedDurationMs: Long = 50L,
    val isExecuted: Boolean = false,
    val executionDurationMs: Long = 0L
)

data class StartupResult(
    val totalColdStartTimeMs: Long,
    val criticalPathDurationMs: Long,
    val tasksExecuted: List<StartupTask>,
    val timestamp: Long = System.currentTimeMillis()
)

// ==========================================
// 3. UNIFIED CACHE POLICY
// ==========================================

enum class CachePolicy {
    CACHE_FIRST,              // Serve local Room cache; refresh asynchronously
    NETWORK_FIRST,            // Fetch remote; fallback to cache if offline/error
    STALE_WHILE_REVALIDATE,   // Return stale cached data instantly while refreshing in background
    NETWORK_ONLY,             // Always hit network (e.g. real-time application submission)
    CACHE_ONLY                // Pure offline read from Room
}

enum class CacheFreshness {
    FRESH,        // Age < TTL
    AGING,        // Age approaching TTL (within 80%)
    STALE,        // Age > TTL but still usable as fallback
    EXPIRED,      // Age > Max Stale Window
    INVALIDATED   // Explicitly purged via mutation
}

enum class CacheInvalidationReason {
    USER_MUTATION,      // Profile update, document upload
    TTL_EXPIRED,        // Normal expiration
    SCHEMA_MIGRATION,   // Database upgrade
    STORAGE_PRESSURE,   // Device storage maintenance
    SECURITY_LOGOUT     // User account wipe
}

data class CacheMetadata(
    val cacheKey: String,
    val entityType: String,
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long,
    val lastAccessedAt: Long = System.currentTimeMillis(),
    val freshness: CacheFreshness = CacheFreshness.FRESH,
    val sizeBytes: Long = 0L
)

data class CacheResult<T>(
    val data: T?,
    val policyUsed: CachePolicy,
    val isFromCache: Boolean,
    val freshness: CacheFreshness,
    val fetchDurationMs: Long = 0L,
    val errorMessage: String? = null
)

// ==========================================
// 4. CURSOR-BASED PAGINATION
// ==========================================

enum class PaginationState {
    INITIAL_LOADING,
    LOADED,
    LOADING_MORE,
    REFRESHING,
    END_REACHED,
    ERROR
}

enum class PaginationDirection {
    FORWARD,
    BACKWARD
}

data class PageCursor(
    val lastItemId: String? = null,
    val lastTimestamp: Long? = null,
    val pageNumber: Int = 1,
    val pageSize: Int = 20,
    val hasMore: Boolean = true
)

data class PagedResult<T>(
    val items: List<T>,
    val nextCursor: PageCursor?,
    val totalCountEstimated: Int = items.size,
    val isCached: Boolean = false,
    val state: PaginationState = PaginationState.LOADED
)

// ==========================================
// 5. NETWORK QUALITY
// ==========================================

enum class NetworkQuality(val label: String, val allowsPrefetch: Boolean, val maxImageSizePx: Int) {
    EXCELLENT("Excellent (4G/5G/Fiber)", true, 1080),
    GOOD("Good (3G/4G)", true, 720),
    LIMITED("Limited (2G/High Jitter)", false, 480),
    POOR("Poor / Flaky", false, 240),
    OFFLINE("Offline", false, 0)
}

data class NetworkMetrics(
    val quality: NetworkQuality = NetworkQuality.GOOD,
    val latencyMs: Long = 45L,
    val bandwidthKbps: Long = 5000L,
    val isMetered: Boolean = false,
    val lastStateChange: Long = System.currentTimeMillis()
)

// ==========================================
// 6. BACKGROUND SYNC & DELTA SYNC
// ==========================================

enum class SyncPriority {
    CRITICAL,   // Urgent notices, security revokes, application status changes
    HIGH,       // Jobs, internships, scholarship deadline updates
    NORMAL,     // Profile updates, saved items
    LOW         // College metadata, global historical analytics
}

enum class ChangeType {
    CREATED,
    UPDATED,
    DELETED,
    INVALIDATED
}

data class ChangeSet<T>(
    val entityType: String,
    val changes: List<T>,
    val changeType: ChangeType,
    val fromVersion: Long,
    val toVersion: Long,
    val timestamp: Long = System.currentTimeMillis()
)

data class SyncExecutionResult(
    val syncId: String = UUID.randomUUID().toString(),
    val priority: SyncPriority,
    val itemsSynced: Int,
    val durationMs: Long,
    val isSuccess: Boolean,
    val failureReason: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

// ==========================================
// 7. CONNECTOR RELIABILITY & CIRCUIT BREAKER
// ==========================================

enum class CircuitBreakerState {
    CLOSED,       // Normal operation (all calls permitted)
    OPEN,         // Tripped (calls blocked immediately; return cached fallback)
    HALF_OPEN     // Testing recovery with limited sample calls
}

enum class ConnectorHealthStatus {
    HEALTHY,
    DEGRADED,
    TEMPORARILY_UNAVAILABLE,
    CIRCUIT_OPEN,
    STALE
}

data class CircuitBreakerMetrics(
    val connectorId: String,
    val state: CircuitBreakerState = CircuitBreakerState.CLOSED,
    val failureCount: Int = 0,
    val consecutiveSuccesses: Int = 0,
    val lastFailureTimestamp: Long = 0L,
    val lastStateChangeTimestamp: Long = System.currentTimeMillis(),
    val failureThreshold: Int = 5,
    val recoveryTimeoutMs: Long = 30_000L // 30s before trying HALF_OPEN
)

// ==========================================
// 8. RELIABILITY & ERROR RECOVERY
// ==========================================

enum class PlatformFailureType {
    NETWORK_TIMEOUT,
    NETWORK_UNAVAILABLE,
    AUTHENTICATION_EXPIRED,
    AUTHORIZATION_DENIED,
    DATABASE_LOCK,
    DATA_CONFLICT,
    CONNECTOR_UNRESPONSIVE,
    RATE_LIMITED,
    PAYLOAD_MALFORMED,
    UNKNOWN
}

enum class RecoveryStrategy {
    RETRY_WITH_EXPONENTIAL_BACKOFF,
    REAUTHENTICATE,
    SERVE_ROOM_CACHE,
    QUEUE_OFFLINE_ACTION,
    NOTIFY_USER,
    FAIL_SAFE_SILENT
}

data class PlatformRecoveryResult(
    val failureType: PlatformFailureType,
    val strategyApplied: RecoveryStrategy,
    val isRecovered: Boolean,
    val userFacingMessage: String
)

// ==========================================
// 9. IDEMPOTENCY & DUPLICATE PREVENTION
// ==========================================

data class IdempotencyRecord(
    val idempotencyKey: String,
    val operationType: String,
    val payloadHash: String,
    val userId: String,
    val status: String = "EXECUTED", // "PROCESSING", "EXECUTED", "FAILED"
    val responseData: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + (24L * 60 * 60 * 1000L) // 24 hours
)

// ==========================================
// 10. DATA CONFLICT RESOLUTION
// ==========================================

enum class ConflictStrategy {
    SERVER_WINS,
    CLIENT_WINS,
    LATEST_TIMESTAMP,
    MERGE_FIELDS,
    MANUAL_REVIEW
}

data class ConflictRecord(
    val conflictId: String = UUID.randomUUID().toString(),
    val entityType: String,
    val entityId: String,
    val localTimestamp: Long,
    val remoteTimestamp: Long,
    val strategy: ConflictStrategy,
    val isResolved: Boolean = false,
    val resolutionSummary: String = ""
)

// ==========================================
// 11. PERFORMANCE MODE (LOW-END / DATA SAVER)
// ==========================================

enum class PerformanceMode(val displayName: String, val description: String) {
    AUTO("Adaptive (Automatic)", "Dynamically switches based on battery and network quality."),
    STANDARD("Standard Performance", "Full animations, high-resolution imagery, and immediate prefetching."),
    DATA_SAVER("Data Saver Mode", "Reduces image resolution, restricts prefetching, and prefers Room cached queries."),
    LOW_POWER("Low Power Mode", "Minimizes background synchronization, stops decorative animations, and throttles heavy computes.")
}
