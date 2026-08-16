package com.example.data.local.daos

import androidx.room.*
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface Phase14SecurityDao {

    @Query("SELECT * FROM user_consent_records WHERE userId = :userId ORDER BY grantedAt DESC")
    fun getUserConsents(userId: String): Flow<List<CachedConsentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsent(consent: CachedConsentEntity)

    @Query("UPDATE user_consent_records SET state = 'REVOKED', revokedAt = :revokedAt WHERE consentId = :consentId")
    suspend fun revokeConsent(consentId: String, revokedAt: Long)

    @Query("SELECT * FROM user_device_sessions WHERE userId = :userId ORDER BY lastActiveAt DESC")
    fun getUserSessions(userId: String): Flow<List<UserSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<UserSessionEntity>)

    @Query("UPDATE user_device_sessions SET isRevoked = 1 WHERE sessionId = :sessionId")
    suspend fun revokeSession(sessionId: String)

    @Query("SELECT * FROM platform_security_audit_logs ORDER BY timestamp DESC LIMIT 100")
    fun getSecurityAuditLogs(): Flow<List<SecurityAuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: SecurityAuditLogEntity)

    @Query("SELECT * FROM security_incident_records ORDER BY detectedAt DESC")
    fun getSecurityIncidents(): Flow<List<SecurityIncidentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncident(incident: SecurityIncidentEntity)

    @Query("DELETE FROM user_consent_records WHERE userId = :userId")
    suspend fun clearUserConsents(userId: String)

    @Query("DELETE FROM user_device_sessions WHERE userId = :userId")
    suspend fun clearUserSessions(userId: String)
}
