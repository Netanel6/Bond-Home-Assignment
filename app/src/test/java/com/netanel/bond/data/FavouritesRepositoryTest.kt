package com.netanel.bond.data

import com.netanel.bond.data.local.FavouriteDao
import com.netanel.bond.data.local.FavouriteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FavouritesRepositoryTest {

    private val repository = FavouritesRepository(FakeFavouriteDao())
    private val book = Book("/works/OL1W", "Good Omens", listOf("Pratchett, Terry", "Neil Gaiman"), 1990, 7)

    @Test
    fun `a saved book comes back with all its fields`() = runTest {
        repository.setFavourite(book, true)

        assertEquals(listOf(book), repository.observeAll().first())
        assertTrue(repository.observeIsFavourite(book.key).first())
    }

    @Test
    fun `missing fields stay missing`() = runTest {
        val bare = Book("/works/OL2W", "Untitled", emptyList(), null, null)

        repository.setFavourite(bare, true)

        assertEquals(listOf(bare), repository.observeAll().first())
    }

    @Test
    fun `saving twice keeps one entry`() = runTest {
        repository.setFavourite(book, true)
        repository.setFavourite(book, true)

        assertEquals(listOf(book), repository.observeAll().first())
    }

    @Test
    fun `removing a book clears it`() = runTest {
        repository.setFavourite(book, true)
        repository.setFavourite(book, false)

        assertEquals(emptyList<Book>(), repository.observeAll().first())
        assertFalse(repository.observeIsFavourite(book.key).first())
    }

    /** Mirrors the DAO contract in memory. The SQL itself is checked by Room at compile time. */
    private class FakeFavouriteDao : FavouriteDao {
        private val rows = MutableStateFlow(emptyMap<String, FavouriteEntity>())

        override fun observeAll(): Flow<List<FavouriteEntity>> =
            rows.map { map -> map.values.sortedByDescending { it.savedAt } }

        override fun observeExists(bookKey: String): Flow<Boolean> = rows.map { bookKey in it }

        override suspend fun insert(favourite: FavouriteEntity) =
            rows.update { if (favourite.bookKey in it) it else it + (favourite.bookKey to favourite) }

        override suspend fun delete(bookKey: String) = rows.update { it - bookKey }
    }
}
