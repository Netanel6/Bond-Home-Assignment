package com.netanel.bond.data.remote

import com.netanel.bond.data.OpenLibraryBookRepository
import com.netanel.bond.data.SearchError
import com.netanel.bond.data.SearchResult
import com.netanel.bond.di.NetworkModule
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Runs the real Retrofit setup. An interceptor answers every request, so nothing leaves the machine. */
class OpenLibraryApiTest {

    private val requests = mutableListOf<Request>()

    @Test
    fun `sends the query, the needed fields, the limit and a user agent`() = runTest {
        repository { response(it, 200, """{"docs": []}""") }.search("harry potter & co")

        val request = requests.single()
        assertEquals("openlibrary.org", request.url.host)
        assertEquals("/search.json", request.url.encodedPath)
        assertEquals("harry potter & co", request.url.queryParameter("q"))
        assertEquals("key,title,author_name,first_publish_year,cover_i", request.url.queryParameter("fields"))
        assertEquals("50", request.url.queryParameter("limit"))
        assertTrue(request.header("User-Agent").orEmpty().startsWith("BookFinder/"))
    }

    @Test
    fun `decodes a successful response`() = runTest {
        val body = """{"numFound": 1, "docs": [{"key": "/works/OL1W", "title": "Dune", "cover_i": 1}]}"""

        val result = repository { response(it, 200, body) }.search("dune")

        assertEquals("Dune", (result as SearchResult.Success).books.single().title)
    }

    @Test
    fun `an HTTP error status is a server error`() = runTest {
        val result = repository { response(it, 503, "Search is temporarily unavailable") }.search("dune")

        assertEquals(SearchResult.Failure(SearchError.Server), result)
    }

    @Test
    fun `malformed JSON is a server error`() = runTest {
        val result = repository { response(it, 200, "<html>oops</html>") }.search("dune")

        assertEquals(SearchResult.Failure(SearchError.Server), result)
    }

    @Test
    fun `a timeout is a network error`() = runTest {
        val result = repository { throw SocketTimeoutException() }.search("dune")

        assertEquals(SearchResult.Failure(SearchError.Network), result)
    }

    @Test
    fun `no connection is a network error`() = runTest {
        val result = repository { throw IOException() }.search("dune")

        assertEquals(SearchResult.Failure(SearchError.Network), result)
    }

    private fun repository(answer: (Request) -> Response): OpenLibraryBookRepository {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                requests += chain.request()
                answer(chain.request())
            }
            .build()
        return OpenLibraryBookRepository(NetworkModule.createOpenLibraryApi(client))
    }

    private fun response(request: Request, code: Int, body: String) = Response.Builder()
        .request(request)
        .protocol(Protocol.HTTP_1_1)
        .code(code)
        .message("test")
        .body(body.toResponseBody("application/json".toMediaType()))
        .build()
}
