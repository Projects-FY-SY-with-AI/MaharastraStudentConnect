package com.example.data.local.daos

import androidx.room.*
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface Phase15PerformanceDao {

    // 1. Performance Events
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: PerformanceEventEntity)

    @Query("SELECT * FROM phase15_performance_events ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentEvents(limit: Int = 100): Flow<List<PerformanceEventEntity>>

    @Query("DELETE FROM phase15_performance_events WHERE timestamp < :cutoffTimestamp")
    suspend fun purgeOldEvents(cutoffTimestamp: Long): Int

    // 2. Connector Health Snapshots
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConnectorHealth(record: ConnectorHealthEntityRecord)

    @Query("SELECT * FROM phase15_connector_health")
    fun getAllConnectorHealth(): Flow<List<ConnectorHealthEntityRecord>>

    // 3. Sync Versions
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSyncVersion(version: SyncVersionEntity)

    @Query("SELECT * FROM phase15_sync_versions WHERE domain = :domain")
    suspend fun getSyncVersion(domain: String): SyncVersionEntity?

    // 4. Idempotency Records
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdempotency(record: IdempotencyEntity)

    @Query("SELECT * FROM phase15_idempotency_records WHERE idempotencyKey = :key")
    suspend fun getIdempotency(key: String): IdempotencyEntity?

    @Query("DELETE FROM phase15_idempotency_records WHERE expiresAt < :now")
    suspend fun purgeExpiredIdempotency(now: Long): Int

    // 5. Cache Entries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCacheEntry(entry: CacheEntryEntity)

    @Query("SELECT * FROM phase15_cache_entries WHERE cacheKey = :key")
    suspend fun getCacheEntry(key: String): CacheEntryEntity?

    @Query("DELETE FROM phase15_cache_entries WHERE expiresAt < :now")
    suspend fun purgeExpiredCache(now: Long): Int
}
