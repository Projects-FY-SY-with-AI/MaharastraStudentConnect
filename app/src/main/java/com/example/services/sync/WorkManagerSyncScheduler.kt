package com.example.services.sync

import android.content.Context
import androidx.work.*
import com.example.services.sync.workers.*
import java.util.concurrent.TimeUnit

class WorkManagerSyncScheduler(context: Context) {

    private val workManager = WorkManager.getInstance(context.applicationContext)

    companion object {
        const val UNIQUE_WORK_OPPORTUNITIES = "work_opportunities_sync"
        const val UNIQUE_WORK_SCHOLARSHIPS = "work_scholarships_sync"
        const val UNIQUE_WORK_NOTICES = "work_notices_sync"
        const val UNIQUE_WORK_SOURCE_HEALTH = "work_source_health"
        const val UNIQUE_WORK_DEADLINE_MONITOR = "work_deadline_monitor"
        const val UNIQUE_WORK_CLEANUP = "work_cache_cleanup"
    }

    fun scheduleAllBackgroundSyncs() {
        val networkConstraint = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val batteryAwareConstraint = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        // 1. Opportunities Sync (Every 2 hours when connected)
        val opportunityRequest = PeriodicWorkRequestBuilder<OpportunitySyncWorker>(2, TimeUnit.HOURS)
            .setConstraints(networkConstraint)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_OPPORTUNITIES,
            ExistingPeriodicWorkPolicy.KEEP,
            opportunityRequest
        )

        // 2. Scholarship Sync (Every 4 hours when connected)
        val scholarshipRequest = PeriodicWorkRequestBuilder<ScholarshipSyncWorker>(4, TimeUnit.HOURS)
            .setConstraints(networkConstraint)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_SCHOLARSHIPS,
            ExistingPeriodicWorkPolicy.KEEP,
            scholarshipRequest
        )

        // 3. College Notice Sync (Every 3 hours)
        val noticeRequest = PeriodicWorkRequestBuilder<CollegeNoticeSyncWorker>(3, TimeUnit.HOURS)
            .setConstraints(networkConstraint)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_NOTICES,
            ExistingPeriodicWorkPolicy.KEEP,
            noticeRequest
        )

        // 4. Source Health Monitor (Every 6 hours)
        val healthRequest = PeriodicWorkRequestBuilder<SourceHealthWorker>(6, TimeUnit.HOURS)
            .setConstraints(networkConstraint)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_SOURCE_HEALTH,
            ExistingPeriodicWorkPolicy.KEEP,
            healthRequest
        )

        // 5. Deadline Monitor Worker (Every 1 hour)
        val deadlineRequest = PeriodicWorkRequestBuilder<DeadlineMonitorWorker>(1, TimeUnit.HOURS)
            .setConstraints(networkConstraint)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_DEADLINE_MONITOR,
            ExistingPeriodicWorkPolicy.KEEP,
            deadlineRequest
        )

        // 6. Cache Cleanup (Once every 24 hours, battery not low)
        val cleanupRequest = PeriodicWorkRequestBuilder<CacheCleanupWorker>(24, TimeUnit.HOURS)
            .setConstraints(batteryAwareConstraint)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_CLEANUP,
            ExistingPeriodicWorkPolicy.KEEP,
            cleanupRequest
        )
    }

    fun triggerOneTimeManualSync() {
        val networkConstraint = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = OneTimeWorkRequestBuilder<OpportunitySyncWorker>()
            .setConstraints(networkConstraint)
            .build()

        workManager.enqueue(syncRequest)
    }
}
