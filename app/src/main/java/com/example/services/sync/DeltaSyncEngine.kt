package com.example.services.sync

import com.example.data.models.ChangeSet
import com.example.data.models.ChangeType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * Phase 15 Delta Synchronization Engine
 * Replaces monolithic dataset sync with incremental change sets based on version cursors.
 */
class DeltaSyncEngine {

    private val domainVersions = ConcurrentHashMap<String, Long>()

    private val _recentChangeSets = MutableStateFlow<List<ChangeSet<*>>>(
        listOf(
            ChangeSet("SCHOLARSHIPS", listOf("sch_ebc_2026", "sch_punyashlok"), ChangeType.UPDATED, fromVersion = 104L, toVersion = 105L),
            ChangeSet("OPPORTUNITIES", listOf("opp_pune_ai_intern"), ChangeType.CREATED, fromVersion = 412L, toVersion = 413L),
            ChangeSet("COLLEGE_NOTICES", listOf("notif_sppu_exam_timetable"), ChangeType.CREATED, fromVersion = 88L, toVersion = 89L)
        )
    )
    val recentChangeSets: StateFlow<List<ChangeSet<*>>> = _recentChangeSets.asStateFlow()

    fun getLocalVersion(domain: String): Long {
        return domainVersions[domain] ?: 100L
    }

    fun setLocalVersion(domain: String, version: Long) {
        domainVersions[domain] = version
    }

    suspend fun <T> applyDeltaSync(
        domain: String,
        fetchChanges: suspend (fromVersion: Long) -> ChangeSet<T>,
        applyToLocalRoom: suspend (List<T>, ChangeType) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        val currentVer = getLocalVersion(domain)
        try {
            val changeSet = fetchChanges(currentVer)
            if (changeSet.changes.isNotEmpty()) {
                applyToLocalRoom(changeSet.changes, changeSet.changeType)
            }
            setLocalVersion(domain, changeSet.toVersion)
            _recentChangeSets.value = (listOf(changeSet) + _recentChangeSets.value).take(20)
            true
        } catch (e: Exception) {
            false
        }
    }
}
