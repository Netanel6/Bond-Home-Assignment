package com.netanel.bond.data

import com.netanel.bond.data.remote.BookDto
import com.netanel.bond.data.remote.OpenLibraryApi
import com.netanel.bond.data.remote.SearchResponseDto
import com.netanel.bond.data.remote.openLibraryJson
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class OpenLibraryBookRepositoryTest {

    @Test
    fun `maps every field of a complete book`() = runTest {
        val books = searchFixture()

        assertEquals(
            Book(
                key = "/works/OL1W",
                title = "Harry Potter and the Cursed Child",
                authors = listOf("Jack Thorne", "John Tiffany", "J. K. Rowling"),
                year = 2016,
                coverId = 7989100,
            ),
            books.first(),
        )
    }

    @Test
    fun `keeps books whose optional fields are missing or null`() = runTest {
        val books = searchFixture()

        assertEquals(
            listOf(
                Book("/works/OL2W", "Harry Potter e a criança amaldiçoada", emptyList(), null, null),
                Book("/works/OL3W", "Null fields", emptyList(), null, null),
            ),
            books.drop(1),
        )
    }

    @Test
    fun `drops books without key or title and repeated keys`() = runTest {
        assertEquals(
            listOf("/works/OL1W", "/works/OL2W", "/works/OL3W"),
            searchFixture().map { it.key },
        )
    }

    @Test
    fun `treats a non positive cover id as no cover`() = runTest {
        val repository = repositoryWith {
            SearchResponseDto(listOf(BookDto(key = "/works/OL1W", title = "Dune", coverId = -1)))
        }

        assertEquals(
            SearchResult.Success(listOf(Book("/works/OL1W", "Dune", emptyList(), null, null))),
            repository.search("dune"),
        )
    }

    @Test
    fun `no matches is a successful empty list`() = runTest {
        assertEquals(
            SearchResult.Success(emptyList()),
            repositoryReturning("""{"numFound":0,"docs":[]}""").search("zzqx"),
        )
    }

    @Test
    fun `connection failure is a network error`() = runTest {
        val repository = repositoryWith { throw IOException("offline") }

        assertEquals(SearchResult.Failure(SearchError.Network), repository.search("dune"))
    }

    @Test
    fun `http error is a server error`() = runTest {
        val repository = repositoryWith {
            throw HttpException(Response.error<Any>(500, "".toResponseBody()))
        }

        assertEquals(SearchResult.Failure(SearchError.Server), repository.search("dune"))
    }

    @Test
    fun `malformed json is a server error`() = runTest {
        assertEquals(
            SearchResult.Failure(SearchError.Server),
            repositoryReturning("<html>Service unavailable</html>").search("dune"),
        )
    }

    @Test
    fun `response without docs is a server error and not an empty result`() = runTest {
        assertEquals(
            SearchResult.Failure(SearchError.Server),
            repositoryReturning("""{"error":"unexpected"}""").search("dune"),
        )
    }

    @Test
    fun `unexpected failure is a server error`() = runTest {
        val repository = repositoryWith { throw IllegalStateException("bug") }

        assertEquals(SearchResult.Failure(SearchError.Server), repository.search("dune"))
    }

    @Test
    fun `cancellation is not turned into an error`() = runTest {
        var result: SearchResult? = null
        val repository = repositoryWith { awaitCancellation() }
        val job = launch { result = repository.search("dune") }
        runCurrent()

        job.cancelAndJoin()

        assertTrue(job.isCancelled)
        assertNull(result)
    }

    private suspend fun searchFixture(): List<Book> {
        val json = checkNotNull(javaClass.getResource("/search_response.json")).readText()
        return (repositoryReturning(json).search("harry potter") as SearchResult.Success).books
    }

    private fun repositoryReturning(json: String) =
        repositoryWith { openLibraryJson.decodeFromString<SearchResponseDto>(json) }
}

private fun repositoryWith(search: suspend (String) -> SearchResponseDto): BookRepository =
    OpenLibraryBookRepository(
        object : OpenLibraryApi {
            override suspend fun search(query: String) = search(query)
        },
    )
