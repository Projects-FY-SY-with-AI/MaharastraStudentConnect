package com.example.data.local.daos

import androidx.room.*
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface OpportunityProvenanceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProvenance(provenance: OpportunityProvenanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(provenances: List<OpportunityProvenanceEntity>)

    @Query("SELECT * FROM opportunity_provenances WHERE opportunityId = :oppId LIMIT 1")
    suspend fun getProvenanceForOpportunity(oppId: String): OpportunityProvenanceEntity?

    @Query("SELECT * FROM opportunity_provenances")
    fun getAllProvenances(): Flow<List<OpportunityProvenanceEntity>>
}

@Dao
interface OpportunityVersionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersion(version: OpportunityVersionEntity)

    @Query("SELECT * FROM opportunity_versions WHERE opportunityId = :oppId ORDER BY timestamp DESC")
    fun getVersionsForOpportunity(oppId: String): Flow<List<OpportunityVersionEntity>>
}

@Dao
interface OpportunityRiskDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRiskAssessment(risk: OpportunityRiskEntity)

    @Query("SELECT * FROM opportunity_risk_assessments WHERE opportunityId = :oppId LIMIT 1")
    suspend fun getRiskAssessment(oppId: String): OpportunityRiskEntity?
}

@Dao
interface ApplicationConversationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: ApplicationConversationEntity)

    @Query("SELECT * FROM application_conversations WHERE studentId = :studentId ORDER BY lastMessageAt DESC")
    fun getConversationsForStudent(studentId: String): Flow<List<ApplicationConversationEntity>>

    @Query("SELECT * FROM application_conversations WHERE organizationId = :orgId ORDER BY lastMessageAt DESC")
    fun getConversationsForOrganization(orgId: String): Flow<List<ApplicationConversationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ApplicationMessageEntity)

    @Query("SELECT * FROM application_messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun getMessagesForConversation(conversationId: String): Flow<List<ApplicationMessageEntity>>
}

@Dao
interface InterviewScheduleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: InterviewScheduleEntity)

    @Query("SELECT * FROM interview_schedules WHERE studentId = :studentId ORDER BY scheduledTime ASC")
    fun getSchedulesForStudent(studentId: String): Flow<List<InterviewScheduleEntity>>

    @Query("SELECT * FROM interview_schedules WHERE organizationId = :orgId ORDER BY scheduledTime ASC")
    fun getSchedulesForOrganization(orgId: String): Flow<List<InterviewScheduleEntity>>

    @Query("UPDATE interview_schedules SET status = :newStatus WHERE id = :id")
    suspend fun updateScheduleStatus(id: String, newStatus: String)
}

@Dao
interface SafetyCenterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafetyReport(report: StudentSafetyReportEntity)

    @Query("SELECT * FROM student_safety_reports WHERE reporterStudentId = :studentId ORDER BY createdAt DESC")
    fun getReportsByStudent(studentId: String): Flow<List<StudentSafetyReportEntity>>

    @Query("SELECT * FROM student_safety_reports ORDER BY createdAt DESC")
    fun getAllSafetyReports(): Flow<List<StudentSafetyReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSharedDocument(doc: SharedApplicationDocumentEntity)

    @Query("SELECT * FROM shared_application_documents WHERE studentId = :studentId AND revokedAt IS NULL ORDER BY sharedAt DESC")
    fun getActiveSharedDocumentsForStudent(studentId: String): Flow<List<SharedApplicationDocumentEntity>>

    @Query("UPDATE shared_application_documents SET revokedAt = :revokedTimestamp, isConsentGranted = 0 WHERE id = :docId")
    suspend fun revokeDocumentConsent(docId: String, revokedTimestamp: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlockedOrganization(blocked: BlockedOrganizationEntity)

    @Query("SELECT * FROM blocked_organizations WHERE studentId = :studentId")
    fun getBlockedOrganizations(studentId: String): Flow<List<BlockedOrganizationEntity>>

    @Query("DELETE FROM blocked_organizations WHERE id = :id")
    suspend fun unblockOrganization(id: String)
}

@Dao
interface AdminModerationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSecurityEvent(event: SecurityEventEntity)

    @Query("SELECT * FROM security_events ORDER BY timestamp DESC LIMIT 50")
    fun getRecentSecurityEvents(): Flow<List<SecurityEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContentAppeal(appeal: ContentAppealEntity)

    @Query("SELECT * FROM content_appeals ORDER BY createdAt DESC")
    fun getAllAppeals(): Flow<List<ContentAppealEntity>>

    @Query("UPDATE content_appeals SET status = :status, reviewNotes = :notes WHERE id = :appealId")
    suspend fun updateAppealStatus(appealId: String, status: String, notes: String?)
}
