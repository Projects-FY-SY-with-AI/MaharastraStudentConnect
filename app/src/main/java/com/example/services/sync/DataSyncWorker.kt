package com.example.services.sync

import com.example.services.automation.StudentAlertEngine
import com.example.services.ingestion.DataIngestionOrchestrator

data class SyncJobExecutionReport(
    val syncJobName: String,
    val isSuccess: Boolean,
    val recordsUpdated: Int,
    val lastRunTimestamp: String = "Today, 08:30 AM",
    val nextScheduledRun: String = "Today, 09:30 AM"
)

object DataSyncScheduler {

    private val ingestionOrchestrator = DataIngestionOrchestrator()
    private val alertEngine = StudentAlertEngine()

    suspend fun executeBackgroundSync(studentId: String): List<SyncJobExecutionReport> {
        val reports = mutableListOf<SyncJobExecutionReport>()

        val sources = ingestionOrchestrator.getAllRegisteredSources()
        for (source in sources) {
            val result = ingestionOrchestrator.runIngestionPipelineForSource(source.id)
            reports.add(
                SyncJobExecutionReport(
                    syncJobName = "Sync ${source.name}",
                    isSuccess = result.status == "SUCCESS",
                    recordsUpdated = result.recordsUpdated
                )
            )
        }

        return reports
    }
}
