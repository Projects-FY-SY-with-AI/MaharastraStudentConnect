package com.example.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.models.*
import com.example.data.repository.StudentActivityRepository
import com.example.data.repository.StudentContextRepository
import com.example.data.repository.OpportunitySortOption
import com.example.data.repository.UnifiedOpportunityRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class OpportunitySummaryStats(
    val urgentCount: Int = 0,
    val newCount: Int = 0,
    val highMatchesCount: Int = 0,
    val deadlinesThisWeekCount: Int = 0
)

data class FeedFilterState(
    val type: OpportunityType? = null,
    val priority: UnifiedPriorityLevel? = null,
    val query: String = "",
    val sort: OpportunitySortOption = OpportunitySortOption.MOST_RELEVANT,
    val savedOnly: Boolean = false,
    val urgentOnly: Boolean = false
)

class ForYouViewModel(
    private val opportunityRepository: UnifiedOpportunityRepository = UnifiedOpportunityRepository(),
    private val contextRepository: StudentContextRepository = StudentContextRepository(),
    private val activityRepository: StudentActivityRepository = StudentActivityRepository()
) : ViewModel() {

    val studentContext: StateFlow<StudentUnifiedContext> = contextRepository.unifiedContext

    private val _selectedTypeFilter = MutableStateFlow<OpportunityType?>(null)
    val selectedTypeFilter: StateFlow<OpportunityType?> = _selectedTypeFilter.asStateFlow()

    private val _selectedPriorityFilter = MutableStateFlow<UnifiedPriorityLevel?>(null)
    val selectedPriorityFilter: StateFlow<UnifiedPriorityLevel?> = _selectedPriorityFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOption = MutableStateFlow(OpportunitySortOption.MOST_RELEVANT)
    val sortOption: StateFlow<OpportunitySortOption> = _sortOption.asStateFlow()

    private val _onlySaved = MutableStateFlow(false)
    val onlySaved: StateFlow<Boolean> = _onlySaved.asStateFlow()

    private val _onlyUrgent = MutableStateFlow(false)
    val onlyUrgent: StateFlow<Boolean> = _onlyUrgent.asStateFlow()

    private val filterState: Flow<FeedFilterState> = combine(
        combine(_selectedTypeFilter, _selectedPriorityFilter, _searchQuery) { type, priority, query ->
            Triple(type, priority, query)
        },
        combine(_sortOption, _onlySaved, _onlyUrgent) { sort, saved, urgent ->
            Triple(sort, saved, urgent)
        }
    ) { (type, priority, query), (sort, saved, urgent) ->
        FeedFilterState(type, priority, query, sort, saved, urgent)
    }

    // Filtered & Sorted Feed
    val opportunities: StateFlow<List<UnifiedOpportunity>> = combine(
        opportunityRepository.unifiedOpportunities,
        filterState
    ) { _, filter ->
        opportunityRepository.getFilteredOpportunities(
            typeFilter = filter.type,
            priorityFilter = filter.priority,
            searchQuery = filter.query,
            onlySaved = filter.savedOnly,
            onlyUrgent = filter.urgentOnly,
            sortOption = filter.sort
        )
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Summary Stats
    val summaryStats: StateFlow<OpportunitySummaryStats> = opportunityRepository.unifiedOpportunities.map { all ->
        val urgent = all.count { it.priorityLevel == UnifiedPriorityLevel.CRITICAL || it.priorityLevel == UnifiedPriorityLevel.URGENT }
        val highMatches = all.count { it.relevanceScore >= 88 }
        val deadlinesThisWeek = all.count { opp ->
            val d = opp.deadline ?: ""
            d.contains("Today") || d.contains("Tomorrow") || d.contains("16 Aug") || d.contains("18 Aug") || d.contains("20 Aug")
        }
        OpportunitySummaryStats(
            urgentCount = urgent,
            newCount = all.size,
            highMatchesCount = highMatches,
            deadlinesThisWeekCount = deadlinesThisWeek
        )
    }.stateIn(viewModelScope, SharingStarted.Lazily, OpportunitySummaryStats())

    // Daily Student Briefing Text
    val dailyBriefing: StateFlow<String> = combine(summaryStats, studentContext) { stats, ctx ->
        """
        Good Evening, ${ctx.name}! Here is your personalized briefing for ${ctx.collegeName}:
        • 🔴 You have ${stats.urgentCount} urgent notifications requiring action today (SPPU Practical Exam Schedule & MahaDBT Bank Seeding).
        • 🟢 ${stats.highMatchesCount} high-match opportunities (90%+ fit) match your ${ctx.courseName} profile and ${ctx.skills.take(2).joinToString(", ")} skills.
        • ⏰ ${stats.deadlinesThisWeekCount} important deadlines are coming up this week.
        """.trimIndent()
    }.stateIn(viewModelScope, SharingStarted.Lazily, "Loading student intelligence briefing...")

    // Selected item dialog state
    private val _selectedOpportunityDetail = MutableStateFlow<UnifiedOpportunity?>(null)
    val selectedOpportunityDetail: StateFlow<UnifiedOpportunity?> = _selectedOpportunityDetail.asStateFlow()

    private val _selectedExplanation = MutableStateFlow<RecommendationExplanation?>(null)
    val selectedExplanation: StateFlow<RecommendationExplanation?> = _selectedExplanation.asStateFlow()

    var showPreferencesDialog = MutableStateFlow(false)

    fun setTypeFilter(type: OpportunityType?) {
        _selectedTypeFilter.value = type
    }

    fun setPriorityFilter(priority: UnifiedPriorityLevel?) {
        _selectedPriorityFilter.value = priority
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortOption(option: OpportunitySortOption) {
        _sortOption.value = option
    }

    fun toggleSavedOnly() {
        _onlySaved.value = !_onlySaved.value
    }

    fun toggleUrgentOnly() {
        _onlyUrgent.value = !_onlyUrgent.value
    }

    fun selectOpportunityForDetail(opportunity: UnifiedOpportunity?) {
        _selectedOpportunityDetail.value = opportunity
    }

    fun selectOpportunityForExplanation(opportunity: UnifiedOpportunity) {
        _selectedExplanation.value = UnifiedPriorityEngine.generateExplanation(opportunity, studentContext.value)
    }

    fun dismissExplanation() {
        _selectedExplanation.value = null
    }

    fun updateOpportunityState(opportunityId: String, newState: OpportunityLifecycleState) {
        activityRepository.updateLifecycleState(opportunityId, newState)
        opportunityRepository.refreshUnifiedFeed(studentContext.value)
    }

    fun resetPreferences() {
        activityRepository.resetPreferences()
        opportunityRepository.refreshUnifiedFeed(studentContext.value)
    }
}
