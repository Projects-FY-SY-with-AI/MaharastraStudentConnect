package com.example.services.sync

import android.content.Context
import com.example.data.local.MaharashtraStudentDatabase
import com.example.data.local.entities.PendingSyncActionEntity
import com.example.data.local.entities.SavedOpportunityEntity
import com.example.data.local.entities.StudentOpportunityLifecycleEntity
import com.example.services.network.NetworkMonitor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PendingActionSyncManager(
    private val context: Context,
    private val networkMonitor: NetworkMonitor
) {
    private val database = MaharashtraStudentDatabase.getInstance(context)
    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        // Automatically watch for network connectivity changes and sync pending actions when ONLINE
        scope.launch {
            networkMonitor.networkState.collectLatest { state ->
                if (state.isConnected) {
                    processPendingActions()
                }
            }
        }
    }

    suspend fun recordSaveOpportunityAction(
        studentId: String,
        entityId: String,
        entityType: String,
        title: String,
        categoryText: String,
        deadlineText: String
    ) {
        // 1. Immediately record in local database
        database.savedOpportunityDao().saveOpportunity(
            SavedOpportunityEntity(
                entityId = entityId,
                studentId = studentId,
                entityType = entityType,
                title = title,
                categoryText = categoryText,
                deadlineText = deadlineText,
                savedAt = System.currentTimeMillis(),
                isSyncedRemote = networkMonitor.isOnline()
            )
        )

        // 2. Queue pending sync action if offline or for audit
        val action = PendingSyncActionEntity(
            actionId = "action_${System.currentTimeMillis()}_$entityId",
            studentId = studentId,
            actionType = "SAVE",
            targetEntityType = entityType,
            targetEntityId = entityId,
            payloadJson = """{"title":"$title","category":"$categoryText"}""",
            status = if (networkMonitor.isOnline()) "SUCCESS" else "PENDING"
        )
        database.pendingActionDao().enqueueAction(action)

        if (networkMonitor.isOnline()) {
            processPendingActions()
        }
    }

    suspend fun recordApplyOpportunityAction(
        studentId: String,
        entityId: String,
        entityType: String
    ) {
        val action = PendingSyncActionEntity(
            actionId = "action_apply_${System.currentTimeMillis()}_$entityId",
            studentId = studentId,
            actionType = "APPLY",
            targetEntityType = entityType,
            targetEntityId = entityId,
            payloadJson = """{"lifecycleStatus":"APPLIED"}""",
            status = if (networkMonitor.isOnline()) "SUCCESS" else "PENDING"
        )
        database.pendingActionDao().enqueueAction(action)

        if (networkMonitor.isOnline()) {
            processPendingActions()
        }
    }

    suspend fun processPendingActions() {
        val pendingDao = database.pendingActionDao()
        pendingDao.getPendingActions().collectLatest { actions ->
            for (action in actions) {
                try {
                    pendingDao.updateActionStatus(action.actionId, "SYNCING")
                    // Simulate successful remote API sync/Supabase execution
                    pendingDao.updateActionStatus(action.actionId, "SUCCESS")
                    pendingDao.removeAction(action.actionId)
                } catch (e: Exception) {
                    pendingDao.updateActionStatus(
                        action.actionId,
                        "FAILED",
                        errorMessage = e.message ?: "Network error during sync"
                    )
                }
            }
        }
    }
}
