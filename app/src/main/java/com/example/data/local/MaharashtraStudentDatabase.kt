package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.daos.*
import com.example.data.local.entities.*

@Database(
    entities = [
        CachedOpportunityEntity::class,
        CachedScholarshipEntity::class,
        CachedCollegeNoticeEntity::class,
        StudentAlertEntity::class,
        SourceFreshnessEntity::class,
        SearchHistoryEntity::class,
        SavedOpportunityEntity::class,
        StudentOpportunityLifecycleEntity::class,
        PendingSyncActionEntity::class,
        SyncMetadataEntity::class,
        ApplicationJourneyEntity::class,
        ApplicationRequirementEntity::class,
        TimelineEventEntity::class,
        CalendarEventEntity::class,
        CareerProfileEntity::class,
        StudentSkillEntity::class,
        StudentResumeEntity::class,
        ApplicationPrivateNoteEntity::class,
        CollegeEntity::class,
        CollegeShortlistEntity::class,
        CollegeResearchChecklistEntity::class,
        CollegeStudentNoteEntity::class,
        OrganizationEntity::class,
        OrganizationMemberEntity::class,
        OrganizationApplicationEntity::class,
        OrganizationDraftEntity::class,
        ContentReportEntity::class,
        OrganizationAuditLogEntity::class,
        OpportunityProvenanceEntity::class,
        OpportunityVersionEntity::class,
        OpportunityRiskEntity::class,
        ApplicationConversationEntity::class,
        ApplicationMessageEntity::class,
        InterviewScheduleEntity::class,
        SharedApplicationDocumentEntity::class,
        StudentSafetyReportEntity::class,
        BlockedOrganizationEntity::class,
        ConnectorHealthEntity::class,
        SecurityEventEntity::class,
        ContentAppealEntity::class,
        DistrictIntelligenceSnapshotEntity::class,
        SkillDemandSnapshotEntity::class,
        CareerTrendSnapshotEntity::class,
        CareerActionPlanEntity::class,
        StudentReadinessSnapshotEntity::class,
        IntelligenceMetadataEntity::class,
        StudentIntelligencePreferencesEntity::class,
        CachedUnifiedSearchResultEntity::class,
        CachedCanonicalEntityRecord::class,
        DataIngestionAuditEntity::class,
        ManualDataReviewEntity::class,
        DataChangeHistoryEntity::class,
        CachedConsentEntity::class,
        UserSessionEntity::class,
        SecurityAuditLogEntity::class,
        SecurityIncidentEntity::class,
        AccountDeletionRequestEntity::class,
        DataExportRequestEntity::class,
        PerformanceEventEntity::class,
        ConnectorHealthEntityRecord::class,
        SyncVersionEntity::class,
        IdempotencyEntity::class,
        CacheEntryEntity::class,
        AiConversationEntity::class,
        AiMessageEntity::class,
        AiMemoryItemEntity::class,
        AiContextAuditEntity::class,
        AiUsageMetricEntity::class,
        AiProviderHealthEntity::class,
        AiBriefingEntity::class,
        AiActionPlanEntity::class,
        AiResponseCacheEntity::class,
        AiPrivacyConsentEntity::class
    ],
    version = 10,
    exportSchema = false
)
abstract class MaharashtraStudentDatabase : RoomDatabase() {

    abstract fun opportunityDao(): OpportunityDao
    abstract fun scholarshipDao(): ScholarshipDao
    abstract fun noticeDao(): NoticeDao
    abstract fun alertDao(): AlertDao
    abstract fun sourceDao(): SourceDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun savedOpportunityDao(): SavedOpportunityDao
    abstract fun pendingActionDao(): PendingActionDao
    abstract fun syncStateDao(): SyncStateDao
    abstract fun applicationJourneyDao(): ApplicationJourneyDao
    abstract fun applicationRequirementDao(): ApplicationRequirementDao
    abstract fun calendarEventDao(): CalendarEventDao
    abstract fun studentCareerProfileDao(): StudentCareerProfileDao
    abstract fun resumeProfileDao(): ResumeProfileDao
    abstract fun applicationNoteDao(): ApplicationNoteDao
    abstract fun collegeDao(): CollegeDao
    abstract fun collegeShortlistDao(): CollegeShortlistDao
    abstract fun collegeResearchChecklistDao(): CollegeResearchChecklistDao
    abstract fun collegeNoteDao(): CollegeNoteDao
    abstract fun organizationDao(): OrganizationDao
    abstract fun organizationMemberDao(): OrganizationMemberDao
    abstract fun organizationApplicationDao(): OrganizationApplicationDao
    abstract fun organizationDraftDao(): OrganizationDraftDao
    abstract fun contentReportDao(): ContentReportDao
    abstract fun organizationAuditLogDao(): OrganizationAuditLogDao
    abstract fun opportunityProvenanceDao(): OpportunityProvenanceDao
    abstract fun opportunityVersionDao(): OpportunityVersionDao
    abstract fun opportunityRiskDao(): OpportunityRiskDao
    abstract fun applicationConversationDao(): ApplicationConversationDao
    abstract fun interviewScheduleDao(): InterviewScheduleDao
    abstract fun safetyCenterDao(): SafetyCenterDao
    abstract fun adminModerationDao(): AdminModerationDao
    abstract fun districtIntelligenceDao(): DistrictIntelligenceDao
    abstract fun skillDemandDao(): SkillDemandDao
    abstract fun careerTrendDao(): CareerTrendDao
    abstract fun careerActionPlanDao(): CareerActionPlanDao
    abstract fun studentReadinessSnapshotDao(): StudentReadinessSnapshotDao
    abstract fun intelligenceMetadataDao(): IntelligenceMetadataDao
    abstract fun studentIntelligencePreferencesDao(): StudentIntelligencePreferencesDao
    abstract fun phase13Dao(): Phase13Dao
    abstract fun phase14SecurityDao(): Phase14SecurityDao
    abstract fun phase15PerformanceDao(): Phase15PerformanceDao
    abstract fun aiConversationDao(): AiConversationDao
    abstract fun aiMessageDao(): AiMessageDao
    abstract fun aiMemoryDao(): AiMemoryDao
    abstract fun aiAuditDao(): AiAuditDao
    abstract fun aiMetricsDao(): AiMetricsDao
    abstract fun aiProviderHealthDao(): AiProviderHealthDao
    abstract fun aiBriefingDao(): AiBriefingDao
    fun proactiveBriefingDao(): ProactiveBriefingDao = aiBriefingDao()
    abstract fun aiActionPlanDao(): AiActionPlanDao
    fun studentActionPlanDao(): StudentActionPlanDao = aiActionPlanDao()
    abstract fun aiCacheDao(): AiCacheDao
    abstract fun aiPrivacyConsentDao(): AiPrivacyConsentDao
    fun privacyConsentDao(): PrivacyConsentDao = aiPrivacyConsentDao()

    /**
     * Security helper method to wipe all user-scoped private data on logout
     */
    suspend fun clearUserScopedData(studentId: String) {
        alertDao().clearUserAlerts(studentId)
        savedOpportunityDao().clearUserSavedItems(studentId)
        pendingActionDao().clearUserPendingActions(studentId)
        searchHistoryDao().clearSearchHistory()
        collegeShortlistDao().clearUserShortlists(studentId)
        collegeResearchChecklistDao().clearUserChecklists(studentId)
        collegeNoteDao().clearUserNotes(studentId)
        phase14SecurityDao().clearUserConsents(studentId)
        phase14SecurityDao().clearUserSessions(studentId)
    }

    companion object {
        @Volatile
        private var INSTANCE: MaharashtraStudentDatabase? = null

        fun getInstance(context: Context): MaharashtraStudentDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MaharashtraStudentDatabase::class.java,
                    "maharashtra_student_connect_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
