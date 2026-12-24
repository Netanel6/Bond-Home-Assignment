package com.netanel.bond.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.netanel.bond.data.BookRepository
import com.netanel.bond.data.BookRepository.Companion.MIN_QUERY_LENGTH
import com.netanel.bond.data.SearchResult
import com.netanel.bond.logging.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val DEBOUNCE_MILLIS = 500L
private const val KEY_QUERY = "query"
private const val TAG = "SearchViewModel"

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: BookRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(
        SearchUiState(query = savedStateHandle.get<String>(KEY_QUERY).orEmpty()),
    )
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private val retries = MutableStateFlow(0)

    init {
        viewModelScope.launch { observeSearches() }
    }

    fun onEvent(event: SearchUiEvent) {
        when (event) {
            is SearchUiEvent.QueryChanged -> {
                savedStateHandle[KEY_QUERY] = event.query
                _state.update { it.copy(query = event.query) }
            }

            SearchUiEvent.Retry -> {
                AppLogger.d(TAG) { "Retry requested" }
                retries.update { it + 1 }
            }
        }
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private suspend fun observeSearches() {
        // Only the query drives the search, so new results never restart the typing pause.
        val queries = savedStateHandle.getStateFlow(KEY_QUERY, "")
            .map { it.trim() }
            // A query that is too short clears the screen at once; only real searches wait.
            .debounce { if (it.length < MIN_QUERY_LENGTH) 0L else DEBOUNCE_MILLIS }
            // A trailing space, or typing and undoing within the pause, must not repeat the search.
            .distinctUntilChanged()

        combine(queries, retries) { query, _ -> query }
            // Cancels the previous search, so an old answer can never replace a newer one.
            .flatMapLatest(::contentFor)
            .onEach { content ->
                AppLogger.d(TAG) { "State: ${content::class.simpleName}" }
                _state.update { it.copy(content = content) }
            }
            .collect()
    }

    private fun contentFor(query: String) = flow {
        if (query.length < MIN_QUERY_LENGTH) {
            emit(SearchContent.Idle)
            return@flow
        }
        emit(SearchContent.Loading)
        emit(
            when (val result = repository.search(query)) {
                is SearchResult.Failure -> SearchContent.Error(result.error)
                is SearchResult.Success ->
                    if (result.books.isEmpty()) {
                        SearchContent.Empty(query)
                    } else {
                        SearchContent.Results(result.books)
                    }
            },
        )
    }
}
