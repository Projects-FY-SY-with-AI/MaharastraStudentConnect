package com.example.services.sync.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.local.MaharashtraStudentDatabase
import com.example.data.local.entities.CachedCollegeNoticeEntity
import com.example.data.local.entities.CachedOpportunityEntity
import com.example.data.local.entities.CachedScholarshipEntity
import com.example.data.local.entities.SourceFreshnessEntity
import com.example.data.local.entities.SyncMetadataEntity
import com.example.data.models.MockData
import com.example.services.automation.StudentAlertEngine
import com.example.services.ingestion.DataIngestionOrchestrator
import com.example.services.notification.NativeNotificationManager

class OpportunitySyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val database = MaharashtraStudentDatabase.getInstance(applicationContext)

        return try {
            val opportunities = MockData.opportunitiesList.map {
                CachedOpportunityEntity(
                    id = it.id,
                    title = it.title,
                    type = it.category,
                    companyOrDepartment = it.organization,
                    district = it.district,
                    location = it.location,
                    stipendOrSalary = it.earnings,
                    deadline = it.duration,
                    description = it.description,
                    requirements = it.requiredSkills.joinToString(", "),
                    isVerified = true,
                    matchScorePercent = it.matchPercentage,
                    cachedAt = System.currentTimeMillis()
                )
            }
            database.opportunityDao().insertOpportunities(opportunities)

            database.syncStateDao().upsertSyncMetadata(
                SyncMetadataEntity(
                    syncKey = "OPPORTUNITY_SYNC",
                    lastSyncTime = System.currentTimeMillis(),
                    lastSuccessfulSync = System.currentTimeMillis(),
                    lastStatus = "SUCCESS",
                    recordsUpdated = opportunities.size
                )
            )
            Result.success()
        } catch (e: Exception) {
            database.syncStateDao().upsertSyncMetadata(
                SyncMetadataEntity(
                    syncKey = "OPPORTUNITY_SYNC",
                    lastSyncTime = System.currentTimeMillis(),
                    lastStatus = "FAILED",
                    lastError = e.message
                )
            )
            Result.retry()
        }
    }
}

class ScholarshipSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val database = MaharashtraStudentDatabase.getInstance(applicationContext)

        return try {
            val scholarships = MockData.scholarshipsList.map {
                CachedScholarshipEntity(
                    id = it.id,
                    title = it.name,
                    department = it.provider,
                    schemeName = it.name,
                    categoryEligibility = it.categoryTag,
                    incomeCap = 800000.0,
                    benefitAmountText = it.estimatedBenefit,
                    deadline = it.deadline,
                    applicationUrl = "https://mahadbt.maharashtra.gov.in",
                    description = it.description,
                    isMahaDbtOfficial = true,
                    cachedAt = System.currentTimeMillis()
                )
            }
            database.scholarshipDao().insertScholarships(scholarships)

            database.syncStateDao().upsertSyncMetadata(
                SyncMetadataEntity(
                    syncKey = "SCHOLARSHIP_SYNC",
                    lastSyncTime = System.currentTimeMillis(),
                    lastSuccessfulSync = System.currentTimeMillis(),
                    lastStatus = "SUCCESS",
                    recordsUpdated = scholarships.size
                )
            )
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}

class CollegeNoticeSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val database = MaharashtraStudentDatabase.getInstance(applicationContext)

        return try {
            val sampleNotices = com.example.data.repository.StudentNoticeRepository().notices.value
            val notices = sampleNotices.map {
                CachedCollegeNoticeEntity(
                    id = it.id,
                    title = it.title,
                    collegeOrUniversityName = it.sourceInfo.sourceName,
                    noticeCategory = it.category.name,
                    publishDate = it.publishedAt ?: "13 Aug 2026",
                    deadlineDate = it.deadline,
                    attachmentUrl = it.sourceUrl,
                    bodyContent = it.description ?: "",
                    isUrgent = it.priority == com.example.data.models.NoticePriority.URGENT || it.priority == com.example.data.models.NoticePriority.HIGH,
                    cachedAt = System.currentTimeMillis()
                )
            }
            database.noticeDao().insertNotices(notices)

            database.syncStateDao().upsertSyncMetadata(
                SyncMetadataEntity(
                    syncKey = "NOTICE_SYNC",
                    lastSyncTime = System.currentTimeMillis(),
                    lastSuccessfulSync = System.currentTimeMillis(),
                    lastStatus = "SUCCESS",
                    recordsUpdated = notices.size
                )
            )
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}

class SourceHealthWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val database = MaharashtraStudentDatabase.getInstance(applicationContext)
        val orchestrator = DataIngestionOrchestrator()

        return try {
            val sources = orchestrator.getAllRegisteredSources()
            for (source in sources) {
                database.sourceDao().upsertSourceFreshness(
                    SourceFreshnessEntity(
                        sourceId = source.id,
                        sourceName = source.name,
                        sourceType = source.connectorType.name,
                        cachedAt = System.currentTimeMillis(),
                        lastVerifiedAt = System.currentTimeMillis(),
                        expiresAt = System.currentTimeMillis() + (12 * 3600 * 1000L),
                        sourceStatus = source.healthState.name,
                        freshnessState = "FRESH"
                    )
                )
            }
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}

class DeadlineMonitorWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val database = MaharashtraStudentDatabase.getInstance(applicationContext)
        val alertEngine = StudentAlertEngine()

        return try {
            val alerts = alertEngine.getAllAlerts("stu_aarav_001")
            val entities = alerts.map {
                com.example.data.local.entities.StudentAlertEntity(
                    id = it.id,
                    studentId = "stu_aarav_001",
                    alertType = it.alertType.name,
                    priority = it.priority.name,
                    title = it.title,
                    description = it.description,
                    relatedEntityType = it.relatedEntityType,
                    relatedEntityId = it.relatedEntityId,
                    source = it.source,
                    createdAt = it.createdAt,
                    updatedTimestamp = System.currentTimeMillis()
                )
            }
            database.alertDao().insertAlerts(entities)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}

class StudentAlertWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val alertEngine = StudentAlertEngine()
        val notificationManager = NativeNotificationManager(applicationContext)

        return try {
            val alerts = alertEngine.getAllAlerts("stu_aarav_001")
            for (alert in alerts) {
                notificationManager.postAlertNotification(alert)
            }
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}

class CacheCleanupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val database = MaharashtraStudentDatabase.getInstance(applicationContext)
        val currentTime = System.currentTimeMillis()

        return try {
            database.opportunityDao().purgeExpiredOpportunities(currentTime)
            database.scholarshipDao().purgeExpiredScholarships(currentTime)
            database.noticeDao().purgeExpiredNotices(currentTime)
            database.searchHistoryDao().purgeOldSearchHistory(currentTime - (7 * 24 * 3600 * 1000L)) // Keep 7 days
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
