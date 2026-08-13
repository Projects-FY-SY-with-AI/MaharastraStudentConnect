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
        ApplicationPrivateNoteEntity::class
    ],
    version = 2,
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

    /**
     * Security helper method to wipe all user-scoped private data on logout
     */
    suspend fun clearUserScopedData(studentId: String) {
        alertDao().clearUserAlerts(studentId)
        savedOpportunityDao().clearUserSavedItems(studentId)
        pendingActionDao().clearUserPendingActions(studentId)
        searchHistoryDao().clearSearchHistory()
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
