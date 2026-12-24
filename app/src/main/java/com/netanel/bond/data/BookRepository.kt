package com.netanel.bond.data

/** Where the app gets books from. Callers do not know whether that is a server, a cache or a fake. */
interface BookRepository {

    /** Failures are returned as [SearchResult.Failure] and never thrown. Cancellation propagates. */
    suspend fun search(query: String): SearchResult

    companion object {
        /** The server rejects shorter queries, so callers must not send them. */
        const val MIN_QUERY_LENGTH = 3
    }
}
