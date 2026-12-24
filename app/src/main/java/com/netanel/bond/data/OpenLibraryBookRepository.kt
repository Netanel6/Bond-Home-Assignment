package com.netanel.bond.data


import android.os.Build
import androidx.annotation.RequiresExtension
import com.netanel.bond.data.remote.OpenLibraryApi
import com.netanel.bond.data.remote.toBook
import com.netanel.bond.logging.AppLogger
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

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
                is HttpException -> {
                    AppLogger.e(TAG, e) { "Search failed, HTTP ${e.code()}" }
                    SearchResult.Failure(SearchError.Server)
                }
                is SerializationException -> {
                    AppLogger.e(TAG, e) { "Search failed, unreadable response" }
                    SearchResult.Failure(SearchError.Server)
                }
                else -> {
                    AppLogger.e(TAG, e) { "Search failed, unexpected error" }
                    SearchResult.Failure(SearchError.Server)
                }
            }
        }
}
