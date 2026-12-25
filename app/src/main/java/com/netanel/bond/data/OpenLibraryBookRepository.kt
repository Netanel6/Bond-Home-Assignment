package com.netanel.bond.data

import com.netanel.bond.data.remote.OpenLibraryApi
import com.netanel.bond.data.remote.toBook
import com.netanel.bond.logging.AppLogger
import kotlinx.coroutines.CancellationException
import java.io.IOException
import javax.inject.Inject

private const val TAG = "BookRepository"

class OpenLibraryBookRepository @Inject constructor(
    private val api: OpenLibraryApi,
) : BookRepository {

    override suspend fun search(query: String): SearchResult =
        try {
            AppLogger.d(TAG) { "Search started: \"$query\"" }
            val docs = api.search(query).docs
            // Keys identify rows in the results list, so they must be unique.
            val books = docs.mapNotNull { it.toBook() }.distinctBy { it.key }
            AppLogger.d(TAG) { "Search finished: \"$query\", ${books.size} of ${docs.size} books usable" }
            SearchResult.Success(books)
        } catch (e: CancellationException) {
            // A newer query replaced this one. That is not a failure, so it must not become a result.
            AppLogger.d(TAG) { "Search cancelled: \"$query\"" }
            throw e
        } catch (e: Exception) {
            when (e) {
                is IOException -> {
                    AppLogger.w(TAG, e) { "Search failed, server not reached: $e" }
                    SearchResult.Failure(SearchError.Network)
                }
                // An HTTP error status, an unreadable body, or anything unexpected.
                else -> {
                    AppLogger.e(TAG, e) { "Search failed: $e" }
                    SearchResult.Failure(SearchError.Server)
                }
            }
        }
}
