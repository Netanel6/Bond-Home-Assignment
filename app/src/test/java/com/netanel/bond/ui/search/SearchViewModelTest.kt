package com.netanel.bond.ui.search

import androidx.lifecycle.SavedStateHandle
import com.netanel.bond.data.Book
import com.netanel.bond.data.BookRepository
import com.netanel.bond.data.SearchError
import com.netanel.bond.data.SearchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeBookRepository()
    private val dune = Book("/works/OL1W", "Dune", listOf("Frank Herbert"), 1965, 1)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModelTest(block: suspend TestScope.() -> Unit) = runTest(dispatcher) { block() }

    private fun viewModel(savedQuery: String? = null) = SearchViewModel(
        repository,
        SavedStateHandle(if (savedQuery == null) emptyMap() else mapOf("query" to savedQuery)),
    )

    @Test
    fun `starts idle without searching`() = viewModelTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        assertEquals(SearchUiState(), viewModel.state.value)
        assertEquals(emptyList<String>(), repository.queries)
    }

    @Test
    fun `does not search under three characters`() = viewModelTest {
        val viewModel = viewModel()
        viewModel.type("du")
        advanceUntilIdle()

        assertEquals(SearchContent.Idle, viewModel.state.value.content)
        assertEquals("du", viewModel.state.value.query)
        assertEquals(emptyList<String>(), repository.queries)
    }

    @Test
    fun `searches only once after the typing pause`() = viewModelTest {
        val viewModel = viewModel()
        listOf("d", "du", "dun", "dune").forEach {
            viewModel.type(it)
            advanceTimeBy(200)
        }
        advanceUntilIdle()

        assertEquals(listOf("dune"), repository.queries)
    }

    @Test
    fun `shows loading and then results`() = viewModelTest {
        repository.result = { delay(1_000); SearchResult.Success(listOf(dune)) }
        val viewModel = viewModel()
        viewModel.type("dune")
        advanceTimeBy(501)
        runCurrent()

        assertEquals(SearchContent.Loading, viewModel.state.value.content)
        advanceUntilIdle()
        assertEquals(SearchContent.Results(listOf(dune)), viewModel.state.value.content)
    }

    @Test
    fun `no matches is empty and names the query`() = viewModelTest {
        repository.result = { SearchResult.Success(emptyList()) }
        val viewModel = viewModel()
        viewModel.type("zzqx")
        advanceUntilIdle()

        assertEquals(SearchContent.Empty("zzqx"), viewModel.state.value.content)
    }

    @Test
    fun `network failure is shown as an error`() = viewModelTest { assertError(SearchError.Network) }

    @Test
    fun `server failure is shown as an error`() = viewModelTest { assertError(SearchError.Server) }

    private fun TestScope.assertError(error: SearchError) {
        repository.result = { SearchResult.Failure(error) }
        val viewModel = viewModel()
        viewModel.type("dune")
        advanceUntilIdle()

        assertEquals(SearchContent.Error(error), viewModel.state.value.content)
    }

    @Test
    fun `retry runs the same query again immediately and can succeed or fail`() = viewModelTest {
        repository.result = { SearchResult.Failure(SearchError.Network) }
        val viewModel = viewModel()
        viewModel.type("dune")
        advanceUntilIdle()

        viewModel.onEvent(SearchUiEvent.Retry)
        runCurrent()
        assertEquals(SearchContent.Error(SearchError.Network), viewModel.state.value.content)

        repository.result = { SearchResult.Success(listOf(dune)) }
        viewModel.onEvent(SearchUiEvent.Retry)
        runCurrent()

        assertEquals(SearchContent.Results(listOf(dune)), viewModel.state.value.content)
        assertEquals(listOf("dune", "dune", "dune"), repository.queries)
    }

    @Test
    fun `a slow old search never replaces the newer one`() = viewModelTest {
        repository.result = { query ->
            delay(if (query == "old") 5_000 else 100)
            SearchResult.Success(listOf(dune.copy(title = query)))
        }
        val viewModel = viewModel()
        viewModel.type("old")
        advanceTimeBy(600)
        viewModel.type("new")
        advanceUntilIdle()

        assertEquals(
            SearchContent.Results(listOf(dune.copy(title = "new"))),
            viewModel.state.value.content,
        )
    }

    @Test
    fun `the query is trimmed before it is sent`() = viewModelTest {
        val viewModel = viewModel()
        viewModel.type("  dune  ")
        advanceUntilIdle()

        assertEquals(listOf("dune"), repository.queries)
    }

    @Test
    fun `surrounding spaces do not search again`() = viewModelTest {
        val viewModel = viewModel()
        viewModel.type("dune")
        advanceUntilIdle()
        viewModel.type("dune ")
        advanceUntilIdle()

        assertEquals(listOf("dune"), repository.queries)
        assertEquals("dune ", viewModel.state.value.query)
    }

    @Test
    fun `typing and undoing within the pause does not search again`() = viewModelTest {
        val viewModel = viewModel()
        viewModel.type("dune")
        advanceUntilIdle()
        viewModel.type("dunes")
        advanceTimeBy(200)
        viewModel.type("dune")
        advanceUntilIdle()

        assertEquals(listOf("dune"), repository.queries)
    }

    @Test
    fun `clearing returns to idle without waiting`() = viewModelTest {
        val viewModel = viewModel()
        viewModel.type("dune")
        advanceUntilIdle()
        viewModel.type("")
        runCurrent()

        assertEquals(SearchUiState(), viewModel.state.value)
    }

    @Test
    fun `restored query is searched again`() = viewModelTest {
        val viewModel = viewModel(savedQuery = "dune")
        advanceUntilIdle()

        assertEquals("dune", viewModel.state.value.query)
        assertEquals(listOf("dune"), repository.queries)
    }

    private fun SearchViewModel.type(query: String) = onEvent(SearchUiEvent.QueryChanged(query))

    private class FakeBookRepository : BookRepository {
        val queries = mutableListOf<String>()
        var result: suspend (String) -> SearchResult = { SearchResult.Success(emptyList()) }

        override suspend fun search(query: String): SearchResult {
            queries += query
            return result(query)
        }
    }
}
