package com.netanel.bond.data

sealed interface SearchResult {
    data class Success(val books: List<Book>) : SearchResult
    data class Failure(val error: SearchError) : SearchResult
}

enum class SearchError {
    /** The server could not be reached: no connection or a timeout. */
    Network,

    /** The server answered with an error status or an unreadable body. */
    Server,
}
