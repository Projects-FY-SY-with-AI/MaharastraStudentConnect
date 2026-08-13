package com.example.data.local.daos

import androidx.room.*
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface OpportunityDao {
    @Query("SELECT * FROM cached_opportunities ORDER BY cachedAt DESC")
    fun getAllCachedOpportunities(): Flow<List<CachedOpportunityEntity>>

    @Query("SELECT * FROM cached_opportunities WHERE type = :type ORDER BY cachedAt DESC")
    fun getOpportunitiesByType(type: String): Flow<List<CachedOpportunityEntity>>

    @Query("SELECT * FROM cached_opportunities WHERE id = :id LIMIT 1")
    suspend fun getOpportunityById(id: String): CachedOpportunityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOpportunities(items: List<CachedOpportunityEntity>)

    @Query("DELETE FROM cached_opportunities WHERE expiresAt < :currentTimeMillis")
    suspend fun purgeExpiredOpportunities(currentTimeMillis: Long = System.currentTimeMillis())

    @Query("DELETE FROM cached_opportunities")
    suspend fun clearAll()
}

@Dao
interface ScholarshipDao {
    @Query("SELECT * FROM cached_scholarships ORDER BY cachedAt DESC")
    fun getAllCachedScholarships(): Flow<List<CachedScholarshipEntity>>

    @Query("SELECT * FROM cached_scholarships WHERE id = :id LIMIT 1")
    suspend fun getScholarshipById(id: String): CachedScholarshipEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScholarships(items: List<CachedScholarshipEntity>)

    @Query("DELETE FROM cached_scholarships WHERE expiresAt < :currentTimeMillis")
    suspend fun purgeExpiredScholarships(currentTimeMillis: Long = System.currentTimeMillis())

    @Query("DELETE FROM cached_scholarships")
    suspend fun clearAll()
}

@Dao
interface NoticeDao {
    @Query("SELECT * FROM cached_college_notices ORDER BY cachedAt DESC")
    fun getAllCachedNotices(): Flow<List<CachedCollegeNoticeEntity>>

    @Query("SELECT * FROM cached_college_notices WHERE id = :id LIMIT 1")
    suspend fun getNoticeById(id: String): CachedCollegeNoticeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotices(items: List<CachedCollegeNoticeEntity>)

    @Query("DELETE FROM cached_college_notices WHERE expiresAt < :currentTimeMillis")
    suspend fun purgeExpiredNotices(currentTimeMillis: Long = System.currentTimeMillis())

    @Query("DELETE FROM cached_college_notices")
    suspend fun clearAll()
}

@Dao
interface AlertDao {
    @Query("SELECT * FROM student_alerts WHERE studentId = :studentId AND isDismissed = 0 ORDER BY updatedTimestamp DESC")
    fun getActiveAlertsForStudent(studentId: String): Flow<List<StudentAlertEntity>>

    @Query("SELECT COUNT(*) FROM student_alerts WHERE studentId = :studentId AND isRead = 0 AND isDismissed = 0")
    fun getUnreadCount(studentId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlerts(alerts: List<StudentAlertEntity>)

    @Query("UPDATE student_alerts SET isRead = 1 WHERE id = :alertId")
    suspend fun markAsRead(alertId: String)

    @Query("UPDATE student_alerts SET isDismissed = 1 WHERE id = :alertId")
    suspend fun dismissAlert(alertId: String)

    @Query("DELETE FROM student_alerts WHERE studentId = :studentId")
    suspend fun clearUserAlerts(studentId: String)
}

@Dao
interface SourceDao {
    @Query("SELECT * FROM source_freshness_metadata")
    fun getAllSourceFreshness(): Flow<List<SourceFreshnessEntity>>

    @Query("SELECT * FROM source_freshness_metadata WHERE sourceId = :sourceId LIMIT 1")
    suspend fun getSourceFreshness(sourceId: String): SourceFreshnessEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSourceFreshness(entity: SourceFreshnessEntity)
}

@Dao
interface SearchHistoryDao {
    @Query("SELECT * FROM search_history ORDER BY searchedAt DESC LIMIT 10")
    fun getRecentSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun recordSearch(entity: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE searchedAt < :cutoffTime")
    suspend fun purgeOldSearchHistory(cutoffTime: Long)

    @Query("DELETE FROM search_history")
    suspend fun clearSearchHistory()
}

@Dao
interface SavedOpportunityDao {
    @Query("SELECT * FROM saved_opportunities WHERE studentId = :studentId ORDER BY savedAt DESC")
    fun getSavedOpportunities(studentId: String): Flow<List<SavedOpportunityEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_opportunities WHERE studentId = :studentId AND entityId = :entityId)")
    fun isOpportunitySaved(studentId: String, entityId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveOpportunity(item: SavedOpportunityEntity)

    @Query("DELETE FROM saved_opportunities WHERE studentId = :studentId AND entityId = :entityId")
    suspend fun removeSavedOpportunity(studentId: String, entityId: String)

    @Query("DELETE FROM saved_opportunities WHERE studentId = :studentId")
    suspend fun clearUserSavedItems(studentId: String)
}

@Dao
interface PendingActionDao {
    @Query("SELECT * FROM pending_sync_actions WHERE status = 'PENDING' OR status = 'FAILED' ORDER BY createdAt ASC")
    fun getPendingActions(): Flow<List<PendingSyncActionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueueAction(action: PendingSyncActionEntity)

    @Query("UPDATE pending_sync_actions SET status = :status, lastErrorMessage = :errorMessage, retryCount = retryCount + 1 WHERE actionId = :actionId")
    suspend fun updateActionStatus(actionId: String, status: String, errorMessage: String? = null)

    @Query("DELETE FROM pending_sync_actions WHERE actionId = :actionId")
    suspend fun removeAction(actionId: String)

    @Query("DELETE FROM pending_sync_actions WHERE studentId = :studentId")
    suspend fun clearUserPendingActions(studentId: String)
}

@Dao
interface SyncStateDao {
    @Query("SELECT * FROM sync_metadata WHERE syncKey = :syncKey LIMIT 1")
    fun getSyncMetadata(syncKey: String): Flow<SyncMetadataEntity?>

    @Query("SELECT * FROM sync_metadata")
    fun getAllSyncMetadata(): Flow<List<SyncMetadataEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSyncMetadata(metadata: SyncMetadataEntity)
}
