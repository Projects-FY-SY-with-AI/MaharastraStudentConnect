package com.example.data.local.daos

import androidx.room.*
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface Phase13Dao {

    // 1. Search Results Cache with TTL
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedSearchResults(results: List<CachedUnifiedSearchResultEntity>)

    @Query("SELECT * FROM cached_unified_search_results WHERE queryKey = :queryKey ORDER BY matchPercentage DESC")
    suspend fun getCachedSearchResults(queryKey: String): List<CachedUnifiedSearchResultEntity>

    @Query("DELETE FROM cached_unified_search_results WHERE (:currentTime - cachedAtTimestamp) > (ttlSeconds * 1000)")
    suspend fun purgeExpiredSearchResults(currentTime: Long = System.currentTimeMillis())

    // 2. Canonical Entities
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCanonicalEntities(entities: List<CachedCanonicalEntityRecord>)

    @Query("SELECT * FROM cached_canonical_entities WHERE entityType = :entityType")
    fun getCanonicalEntitiesByType(entityType: String): Flow<List<CachedCanonicalEntityRecord>>

    @Query("SELECT * FROM cached_canonical_entities WHERE canonicalId = :id LIMIT 1")
    suspend fun getCanonicalEntityById(id: String): CachedCanonicalEntityRecord?

    // 3. Ingestion Audits
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditRun(audit: DataIngestionAuditEntity)

    @Query("SELECT * FROM data_ingestion_audit_entries ORDER BY startedAt DESC LIMIT 50")
    fun getRecentAuditRuns(): Flow<List<DataIngestionAuditEntity>>

    // 4. Manual Review Queue
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviewItem(item: ManualDataReviewEntity)

    @Query("SELECT * FROM manual_data_review_records ORDER BY submittedAt DESC")
    fun getAllReviewItems(): Flow<List<ManualDataReviewEntity>>

    @Query("UPDATE manual_data_review_records SET reviewStatus = :newStatus, reviewedAt = :reviewedAt, moderatorNotes = :notes WHERE id = :id")
    suspend fun updateReviewStatus(id: String, newStatus: String, reviewedAt: String, notes: String?)

    // 5. Change History
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChangeHistory(records: List<DataChangeHistoryEntity>)

    @Query("SELECT * FROM data_change_history_records ORDER BY detectedAt DESC LIMIT 100")
    fun getRecentChangeHistory(): Flow<List<DataChangeHistoryEntity>>
}
