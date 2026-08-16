package com.example.services.pagination

import com.example.data.models.PageCursor
import com.example.data.models.PagedResult
import com.example.data.models.PaginationState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Phase 15 Cursor-Based Paginator
 * Prevents full-dataset loading into memory by streaming paginated slices.
 */
class CursorPaginator<T>(
    private val pageSize: Int = 15,
    private val fetchPage: suspend (cursor: PageCursor) -> List<T>,
    private val extractId: (T) -> String
) {

    private val _items = MutableStateFlow<List<T>>(emptyList())
    val items: StateFlow<List<T>> = _items.asStateFlow()

    private val _paginationState = MutableStateFlow(PaginationState.INITIAL_LOADING)
    val paginationState: StateFlow<PaginationState> = _paginationState.asStateFlow()

    private var currentCursor = PageCursor(pageSize = pageSize)

    suspend fun loadInitial(preload: List<T> = emptyList()) = withContext(Dispatchers.IO) {
        if (preload.isNotEmpty()) {
            _items.value = preload.take(pageSize)
            val last = preload.take(pageSize).lastOrNull()
            currentCursor = PageCursor(
                lastItemId = last?.let(extractId),
                pageNumber = 1,
                pageSize = pageSize,
                hasMore = preload.size > pageSize
            )
            _paginationState.value = PaginationState.LOADED
            return@withContext
        }

        _paginationState.value = PaginationState.INITIAL_LOADING
        try {
            val fetched = fetchPage(currentCursor)
            val last = fetched.lastOrNull()
            _items.value = fetched
            currentCursor = currentCursor.copy(
                lastItemId = last?.let(extractId),
                pageNumber = 1,
                hasMore = fetched.size >= pageSize
            )
            _paginationState.value = if (fetched.isEmpty()) PaginationState.END_REACHED else PaginationState.LOADED
        } catch (e: Exception) {
            _paginationState.value = PaginationState.ERROR
        }
    }

    suspend fun loadNextPage() = withContext(Dispatchers.IO) {
        if (_paginationState.value == PaginationState.LOADING_MORE ||
            _paginationState.value == PaginationState.END_REACHED ||
            !currentCursor.hasMore
        ) return@withContext

        _paginationState.value = PaginationState.LOADING_MORE
        try {
            val fetched = fetchPage(currentCursor)
            if (fetched.isEmpty()) {
                currentCursor = currentCursor.copy(hasMore = false)
                _paginationState.value = PaginationState.END_REACHED
            } else {
                // Deduplicate by extracted ID
                val existingIds = _items.value.map(extractId).toSet()
                val uniqueNew = fetched.filter { extractId(it) !in existingIds }

                val last = uniqueNew.lastOrNull() ?: fetched.last()
                _items.value = _items.value + uniqueNew
                currentCursor = currentCursor.copy(
                    lastItemId = extractId(last),
                    pageNumber = currentCursor.pageNumber + 1,
                    hasMore = fetched.size >= pageSize
                )
                _paginationState.value = if (fetched.size < pageSize) PaginationState.END_REACHED else PaginationState.LOADED
            }
        } catch (e: Exception) {
            _paginationState.value = PaginationState.ERROR
        }
    }

    suspend fun refresh() = withContext(Dispatchers.IO) {
        _paginationState.value = PaginationState.REFRESHING
        currentCursor = PageCursor(pageSize = pageSize)
        try {
            val fetched = fetchPage(currentCursor)
            val last = fetched.lastOrNull()
            _items.value = fetched
            currentCursor = currentCursor.copy(
                lastItemId = last?.let(extractId),
                pageNumber = 1,
                hasMore = fetched.size >= pageSize
            )
            _paginationState.value = if (fetched.isEmpty()) PaginationState.END_REACHED else PaginationState.LOADED
        } catch (e: Exception) {
            _paginationState.value = PaginationState.ERROR
        }
    }
}
