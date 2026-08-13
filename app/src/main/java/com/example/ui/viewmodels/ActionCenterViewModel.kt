package com.example.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.models.*
import com.example.data.repository.StudentActivityRepository
import com.example.data.repository.StudentContextRepository
import com.example.data.repository.UnifiedOpportunityRepository
import kotlinx.coroutines.flow.*

data class ActionCenterGroupedItems(
    val immediateActions: List<UnifiedOpportunity> = emptyList(),
    val thisWeekDeadlines: List<UnifiedOpportunity> = emptyList(),
    val recommendedOpportunities: List<UnifiedOpportunity> = emptyList(),
    val profileImprovements: List<String> = emptyList()
)

class ActionCenterViewModel(
    private val opportunityRepository: UnifiedOpportunityRepository = UnifiedOpportunityRepository(),
    private val contextRepository: StudentContextRepository = StudentContextRepository(),
    private val activityRepository: StudentActivityRepository = StudentActivityRepository()
) : ViewModel() {

    val studentContext: StateFlow<StudentUnifiedContext> = contextRepository.unifiedContext

    val groupedActions: StateFlow<ActionCenterGroupedItems> = combine(
        opportunityRepository.unifiedOpportunities,
        studentContext
    ) { opportunities, context ->
        val immediate = opportunities.filter {
            it.priorityLevel == UnifiedPriorityLevel.CRITICAL ||
                    it.priorityLevel == UnifiedPriorityLevel.URGENT ||
                    (it.deadline ?: "").contains("Today") ||
                    (it.deadline ?: "").contains("Tomorrow")
        }

        val thisWeek = opportunities.filter { opp ->
            val d = opp.deadline ?: ""
            !immediate.contains(opp) && (d.contains("16 Aug") || d.contains("18 Aug") || d.contains("20 Aug"))
        }

        val recommended = opportunities.filter {
            !immediate.contains(it) && !thisWeek.contains(it) && it.relevanceScore >= 88
        }.take(4)

        val profileImprovements = mutableListOf<String>()
        if (context.familyIncomeRange.isEmpty() || context.familyIncomeRange.contains("Not specified")) {
            profileImprovements.add("🎓 Complete Income Verification to unlock 4 additional scholarships")
        }
        if (context.skills.size < 8) {
            profileImprovements.add("💡 Add 2 more technical skills to boost internship matches by +15%")
        }
        if (context.interests.isEmpty()) {
            profileImprovements.add("🎯 Specify career interests to refine recommended job opportunities")
        }

        ActionCenterGroupedItems(
            immediateActions = immediate,
            thisWeekDeadlines = thisWeek,
            recommendedOpportunities = recommended,
            profileImprovements = profileImprovements
        )
    }.stateIn(viewModelScope, SharingStarted.Lazily, ActionCenterGroupedItems())

    fun updateLifecycleState(opportunityId: String, newState: OpportunityLifecycleState) {
        activityRepository.updateLifecycleState(opportunityId, newState)
        opportunityRepository.refreshUnifiedFeed(studentContext.value)
    }
}
