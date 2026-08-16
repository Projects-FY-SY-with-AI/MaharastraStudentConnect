package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "phase15_performance_events",
    indices = [
        Index("category"),
        Index("timestamp")
    ]
)
data class PerformanceEventEntity(
    @PrimaryKey val eventId: String,
    val category: String,
    val operationName: String,
    val durationMs: Long,
    val wasCacheHit: Boolean,
    val isNetworkSuccess: Boolean,
    val networkQuality: String,
    val timestamp: Long
)

@Entity(
    tableName = "phase15_connector_health",
    indices = [
        Index("connectorId", unique = true)
    ]
)
data class ConnectorHealthEntityRecord(
    @PrimaryKey val connectorId: String,
    val state: String,
    val failureCount: Int,
    val consecutiveSuccesses: Int,
    val lastFailureTimestamp: Long,
    val lastStateChangeTimestamp: Long
)

@Entity(
    tableName = "phase15_sync_versions",
    indices = [
        Index("domain", unique = true)
    ]
)
data class SyncVersionEntity(
    @PrimaryKey val domain: String,
    val localVersion: Long,
    val lastSyncedTimestamp: Long,
    val status: String
)

@Entity(
    tableName = "phase15_idempotency_records",
    indices = [
        Index("idempotencyKey", unique = true),
        Index("userId"),
        Index("expiresAt")
    ]
)
data class IdempotencyEntity(
    @PrimaryKey val idempotencyKey: String,
    val operationType: String,
    val payloadHash: String,
    val userId: String,
    val status: String,
    val responseData: String?,
    val createdAt: Long,
    val expiresAt: Long
)

@Entity(
    tableName = "phase15_cache_entries",
    indices = [
        Index("cacheKey", unique = true),
        Index("entityType"),
        Index("expiresAt")
    ]
)
data class CacheEntryEntity(
    @PrimaryKey val cacheKey: String,
    val entityType: String,
    val createdAt: Long,
    val expiresAt: Long,
    val freshness: String,
    val payloadJson: String
)
