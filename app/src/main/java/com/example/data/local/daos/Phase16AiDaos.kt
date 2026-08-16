package com.example.data.local.daos

import androidx.room.*
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AiConversationDao {
    @Query("SELECT * FROM ai_conversations WHERE studentId = :studentId ORDER BY updatedAt DESC")
    fun getConversationsFlow(studentId: String): Flow<List<AiConversationEntity>>

    @Query("SELECT * FROM ai_conversations WHERE studentId = :studentId ORDER BY updatedAt DESC")
    fun getConversations(studentId: String): Flow<List<AiConversationEntity>>

    @Query("SELECT * FROM ai_conversations WHERE id = :id LIMIT 1")
    suspend fun getConversationById(id: String): AiConversationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: AiConversationEntity)

    @Query("UPDATE ai_conversations SET updatedAt = :timestamp WHERE id = :id")
    suspend fun updateConversationTimestamp(id: String, timestamp: Long)

    @Query("DELETE FROM ai_conversations WHERE id = :id")
    suspend fun deleteConversation(id: String)

    @Query("DELETE FROM ai_conversations WHERE id = :id")
    suspend fun deleteConversationById(id: String)

    @Query("DELETE FROM ai_conversations WHERE studentId = :studentId")
    suspend fun clearConversations(studentId: String)
}

@Dao
interface AiMessageDao {
    @Query("SELECT * FROM ai_messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun getMessagesFlow(conversationId: String): Flow<List<AiMessageEntity>>

    @Query("SELECT * FROM ai_messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun getMessagesForConversation(conversationId: String): Flow<List<AiMessageEntity>>

    @Query("SELECT * FROM ai_messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    suspend fun getMessages(conversationId: String): List<AiMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: AiMessageEntity)

    @Query("DELETE FROM ai_messages WHERE conversationId = :conversationId")
    suspend fun deleteMessagesForConversation(conversationId: String)
}

@Dao
interface AiMemoryDao {
    @Query("SELECT * FROM ai_memory_items WHERE studentId = :studentId ORDER BY createdAt DESC")
    fun getMemoryItemsFlow(studentId: String): Flow<List<AiMemoryEntity>>

    @Query("SELECT * FROM ai_memory_items WHERE studentId = :studentId ORDER BY createdAt DESC")
    fun getMemories(studentId: String): Flow<List<AiMemoryEntity>>

    @Query("SELECT * FROM ai_memory_items WHERE studentId = :studentId ORDER BY createdAt DESC")
    suspend fun getMemoryItems(studentId: String): List<AiMemoryEntity>

    @Query("SELECT * FROM ai_memory_items WHERE studentId = :studentId AND category = :category")
    suspend fun getMemoriesByCategory(studentId: String, category: String): List<AiMemoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemoryItem(item: AiMemoryEntity)

    @Query("DELETE FROM ai_memory_items WHERE id = :id")
    suspend fun deleteMemoryItem(id: String)

    @Query("DELETE FROM ai_memory_items WHERE id = :id")
    suspend fun deleteMemory(id: String)

    @Query("DELETE FROM ai_memory_items WHERE studentId = :studentId")
    suspend fun clearAllMemory(studentId: String)
}

@Dao
interface AiAuditDao {
    @Query("SELECT * FROM ai_context_audit WHERE studentId = :studentId ORDER BY timestamp DESC LIMIT :limit")
    fun getAuditRecordsFlow(studentId: String, limit: Int = 50): Flow<List<AiAuditLogEntity>>

    @Query("SELECT * FROM ai_context_audit WHERE studentId = :studentId ORDER BY timestamp DESC LIMIT :limit")
    fun getLogsForStudent(studentId: String, limit: Int = 50): Flow<List<AiAuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAudit(record: AiAuditLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(record: AiAuditLogEntity)

    @Query("DELETE FROM ai_context_audit WHERE studentId = :studentId")
    suspend fun clearAudit(studentId: String)
}

@Dao
interface AiMetricsDao {
    @Query("SELECT * FROM ai_usage_metrics ORDER BY timestamp DESC LIMIT :limit")
    fun getMetricsFlow(limit: Int = 100): Flow<List<AiExecutionMetricEntity>>

    @Query("SELECT * FROM ai_usage_metrics ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentMetrics(limit: Int = 100): Flow<List<AiExecutionMetricEntity>>

    @Query("SELECT * FROM ai_usage_metrics ORDER BY timestamp DESC")
    suspend fun getAllMetrics(): List<AiExecutionMetricEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetric(metric: AiExecutionMetricEntity)

    @Query("SELECT COUNT(*) FROM ai_usage_metrics WHERE timestamp >= :sinceTimestamp")
    suspend fun countRequestsSince(sinceTimestamp: Long): Int

    @Query("SELECT COUNT(*) FROM ai_usage_metrics WHERE status = 'SUCCESS' AND timestamp >= :sinceTimestamp")
    suspend fun countSuccessSince(sinceTimestamp: Long): Int

    @Query("SELECT COUNT(*) FROM ai_usage_metrics WHERE isFallback = 1 AND timestamp >= :sinceTimestamp")
    suspend fun countFallbackSince(sinceTimestamp: Long): Int
}

@Dao
interface AiProviderHealthDao {
    @Query("SELECT * FROM ai_provider_health")
    fun getAllHealthFlow(): Flow<List<AiProviderHealthEntity>>

    @Query("SELECT * FROM ai_provider_health WHERE providerName = :providerName LIMIT 1")
    suspend fun getHealth(providerName: String): AiProviderHealthEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateHealth(health: AiProviderHealthEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealth(health: AiProviderHealthEntity)
}

@Dao
interface ProactiveBriefingDao {
    @Query("SELECT * FROM ai_generated_briefings WHERE studentId = :studentId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestBriefing(studentId: String): ProactiveBriefingEntity?

    @Query("SELECT * FROM ai_generated_briefings WHERE studentId = :studentId ORDER BY timestamp DESC LIMIT 1")
    fun getLatestBriefingFlow(studentId: String): Flow<ProactiveBriefingEntity?>

    @Query("SELECT * FROM ai_generated_briefings WHERE studentId = :studentId AND isDismissed = 0 ORDER BY timestamp DESC")
    fun getRecentBriefings(studentId: String): Flow<List<ProactiveBriefingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBriefing(briefing: ProactiveBriefingEntity)

    @Query("UPDATE ai_generated_briefings SET isRead = 1 WHERE id = :briefingId")
    suspend fun markRead(briefingId: String)

    @Query("UPDATE ai_generated_briefings SET isDismissed = 1 WHERE id = :briefingId")
    suspend fun dismissBriefing(briefingId: String)
}

// Alias for backward compatibility
typealias AiBriefingDao = ProactiveBriefingDao

@Dao
interface StudentActionPlanDao {
    @Query("SELECT * FROM ai_action_plans WHERE studentId = :studentId ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatestActionPlan(studentId: String): StudentActionPlanEntity?

    @Query("SELECT * FROM ai_action_plans WHERE studentId = :studentId ORDER BY createdAt DESC LIMIT 1")
    fun getLatestActionPlanFlow(studentId: String): Flow<StudentActionPlanEntity?>

    @Query("SELECT * FROM ai_action_plans WHERE studentId = :studentId ORDER BY createdAt DESC LIMIT 1")
    fun getActivePlan(studentId: String): Flow<StudentActionPlanEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActionPlan(plan: StudentActionPlanEntity)
}

// Alias for backward compatibility
typealias AiActionPlanDao = StudentActionPlanDao

@Dao
interface AiCacheDao {
    @Query("SELECT * FROM ai_response_cache WHERE cacheKey = :cacheKey AND expiresAt > :now LIMIT 1")
    suspend fun getCachedResponse(cacheKey: String, now: Long = System.currentTimeMillis()): AiResponseCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cacheResponse(entry: AiResponseCacheEntity)

    @Query("DELETE FROM ai_response_cache WHERE expiresAt <= :now")
    suspend fun pruneExpiredCache(now: Long = System.currentTimeMillis())

    @Query("DELETE FROM ai_response_cache")
    suspend fun clearCache()
}

@Dao
interface PrivacyConsentDao {
    @Query("SELECT * FROM ai_privacy_consents WHERE studentId = :studentId LIMIT 1")
    suspend fun getConsent(studentId: String): AiPrivacyConsentEntity?

    @Query("SELECT * FROM ai_privacy_consents WHERE studentId = :studentId LIMIT 1")
    fun getConsentFlow(studentId: String): Flow<AiPrivacyConsentEntity?>

    @Query("SELECT * FROM ai_privacy_consents WHERE studentId = :studentId")
    fun getConsents(studentId: String): Flow<List<AiPrivacyConsentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveConsent(consent: AiPrivacyConsentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setConsent(consent: AiPrivacyConsentEntity)
}

// Alias for backward compatibility
typealias AiPrivacyConsentDao = PrivacyConsentDao

