package com.netanel.bond.ui.search

import com.netanel.bond.data.Book
import com.netanel.bond.data.SearchError

data class SearchUiState(
    val query: String = "",
    val content: SearchContent = SearchContent.Idle,
)

sealed interface SearchContent {
    data object Idle : SearchContent
    data object Loading : SearchContent
    data class Results(val books: List<Book>) : SearchContent
    data class Empty(val query: String) : SearchContent
    data class Error(val error: SearchError) : SearchContent
}

/** What the user did on the screen. */
sealed interface SearchUiEvent {
    data class QueryChanged(val query: String) : SearchUiEvent
    data object Retry : SearchUiEvent
}
