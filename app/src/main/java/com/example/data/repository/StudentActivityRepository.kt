package com.example.data.repository

import com.example.data.models.OpportunityLifecycleState
import com.example.data.models.StudentPreferenceSignals
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StudentActivityRepository {

    private val _lifecycleStates = MutableStateFlow<Map<String, OpportunityLifecycleState>>(
        mapOf(
            "sch_1" to OpportunityLifecycleState.SAVED,
            "sch_3" to OpportunityLifecycleState.SAVED,
            "opp_1" to OpportunityLifecycleState.SAVED,
            "not_1" to OpportunityLifecycleState.PLANNING_TO_APPLY
        )
    )
    val lifecycleStates: StateFlow<Map<String, OpportunityLifecycleState>> = _lifecycleStates.asStateFlow()

    private val _preferenceSignals = MutableStateFlow(
        StudentPreferenceSignals(
            categoryInterestScores = mutableMapOf(
                "Cybersecurity" to 20,
                "Scholarship" to 15,
                "Cloud Computing" to 10,
                "Programming" to 8
            ),
            savedItemIds = setOf("sch_1", "sch_3", "opp_1")
        )
    )
    val preferenceSignals: StateFlow<StudentPreferenceSignals> = _preferenceSignals.asStateFlow()

    fun updateLifecycleState(opportunityId: String, newState: OpportunityLifecycleState) {
        val updatedMap = _lifecycleStates.value.toMutableMap()
        updatedMap[opportunityId] = newState
        _lifecycleStates.value = updatedMap

        val currentSignals = _preferenceSignals.value
        val updatedSaved = currentSignals.savedItemIds.toMutableSet()
        val updatedApplied = currentSignals.appliedItemIds.toMutableSet()
        val updatedDismissed = currentSignals.dismissedItemIds.toMutableSet()

        when (newState) {
            OpportunityLifecycleState.SAVED -> updatedSaved.add(opportunityId)
            OpportunityLifecycleState.APPLIED -> updatedApplied.add(opportunityId)
            OpportunityLifecycleState.DISMISSED -> updatedDismissed.add(opportunityId)
            else -> {
                updatedSaved.remove(opportunityId)
            }
        }

        _preferenceSignals.value = currentSignals.copy(
            savedItemIds = updatedSaved,
            appliedItemIds = updatedApplied,
            dismissedItemIds = updatedDismissed
        )
    }

    fun addInterestSignal(topic: String, scoreBoost: Int) {
        val currentMap = _preferenceSignals.value.categoryInterestScores.toMutableMap()
        val oldScore = currentMap[topic] ?: 0
        currentMap[topic] = (oldScore + scoreBoost).coerceIn(-30, 50)
        _preferenceSignals.value = _preferenceSignals.value.copy(categoryInterestScores = currentMap)
    }

    fun resetPreferences() {
        _preferenceSignals.value = StudentPreferenceSignals()
        _lifecycleStates.value = emptyMap()
    }
}
