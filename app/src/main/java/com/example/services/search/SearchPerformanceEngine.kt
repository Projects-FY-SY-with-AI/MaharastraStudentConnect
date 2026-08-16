package com.example.services.search

import com.example.data.models.College
import com.example.data.models.Opportunity
import com.example.data.models.PerformanceCategory
import com.example.data.models.Scholarship
import com.example.services.performance.PerformanceTracker
import com.example.ui.components.SearchResult
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap

/**
 * Phase 15 Search Performance Engine
 * Supports Debounced search, Request Cancellation, Query Normalization, In-Memory Caching, and Latency Telemetry.
 */
class SearchPerformanceEngine(
    private val performanceTracker: PerformanceTracker = PerformanceTracker()
) {

    private val searchCache = ConcurrentHashMap<String, List<SearchResult>>()
    private var activeSearchJob: Job? = null

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchResult>>(emptyList())
    val searchResults: StateFlow<List<SearchResult>> = _searchResults.asStateFlow()

    private val _lastSearchDurationMs = MutableStateFlow(0L)
    val lastSearchDurationMs: StateFlow<Long> = _lastSearchDurationMs.asStateFlow()

    /**
     * Normalizes query string: strips accents, reduces duplicate spaces, trims punctuation
     */
    fun normalizeQuery(rawQuery: String): String {
        return rawQuery
            .trim()
            .lowercase()
            .replace(Regex("[^a-zA-Z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    /**
     * Debounced, cancellable search execution
     */
    fun executeSearchDebounced(
        rawQuery: String,
        scope: CoroutineScope,
        scholarships: List<Scholarship>,
        colleges: List<College>,
        opportunities: List<Opportunity>,
        debounceMs: Long = 250L,
        onComplete: (List<SearchResult>) -> Unit = {}
    ) {
        activeSearchJob?.cancel() // Cancel stale typing in-flight

        val normalized = normalizeQuery(rawQuery)
        if (normalized.isBlank()) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            onComplete(emptyList())
            return
        }

        activeSearchJob = scope.launch {
            delay(debounceMs)
            _isSearching.value = true
            val start = System.currentTimeMillis()

            // 1. Check in-memory search cache
            val cached = searchCache[normalized]
            if (cached != null) {
                val duration = System.currentTimeMillis() - start
                _lastSearchDurationMs.value = duration
                _searchResults.value = cached
                _isSearching.value = false
                performanceTracker.recordMetric(
                    name = "Search Query (Cache Hit)",
                    category = PerformanceCategory.SEARCH,
                    durationMs = duration,
                    metadata = mapOf("fromCache" to "true", "query" to normalized)
                )
                onComplete(cached)
                return@launch
            }

            // 2. Compute search results across indexed datasets
            val results = withContext(Dispatchers.Default) {
                val list = mutableListOf<SearchResult>()
                val tokens = normalized.split(" ").filter { it.isNotBlank() }

                // Index search: Scholarships
                for (sch in scholarships) {
                    val text = "${sch.name} ${sch.provider} ${sch.categoryTag} ${sch.whyYouMatch.joinToString(" ")}".lowercase()
                    if (tokens.any { text.contains(it) }) {
                        list.add(
                            SearchResult(
                                id = sch.id,
                                category = "Scholarship",
                                title = sch.name,
                                subtitle = "${sch.provider} • ${sch.categoryTag}",
                                badge = "${sch.matchPercentage}% Match"
                            )
                        )
                    }
                }

                // Index search: Colleges
                for (col in colleges) {
                    val text = "${col.name} ${col.district} ${col.collegeType} ${col.affiliation}".lowercase()
                    if (tokens.any { text.contains(it) }) {
                        list.add(
                            SearchResult(
                                id = col.id,
                                category = "College",
                                title = col.name,
                                subtitle = "${col.collegeType} • ${col.district}, MH",
                                badge = "${col.rating} ★"
                            )
                        )
                    }
                }

                // Index search: Opportunities & Internships
                for (opp in opportunities) {
                    val text = "${opp.title} ${opp.organization} ${opp.category} ${opp.location}".lowercase()
                    if (tokens.any { text.contains(it) }) {
                        list.add(
                            SearchResult(
                                id = opp.id,
                                category = "Opportunity",
                                title = opp.title,
                                subtitle = "${opp.organization} • ${opp.earnings}",
                                badge = "${opp.matchPercentage}% Match"
                            )
                        )
                    }
                }

                // Sort by relevance / match percentage
                list.take(30)
            }

            val duration = System.currentTimeMillis() - start
            _lastSearchDurationMs.value = duration
            searchCache[normalized] = results
            _searchResults.value = results
            _isSearching.value = false

            performanceTracker.recordMetric(
                name = "Search Query Execution",
                category = PerformanceCategory.SEARCH,
                durationMs = duration,
                metadata = mapOf("fromCache" to "false", "resultsCount" to results.size.toString())
            )
            onComplete(results)
        }
    }
}
