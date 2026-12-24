package com.netanel.bond.data

import com.netanel.bond.data.local.FavouriteDao
import com.netanel.bond.data.local.toBook
import com.netanel.bond.data.local.toEntity
import com.netanel.bond.logging.AppLogger
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val TAG = "FavouritesRepository"

/** The database is the single source of truth: screens observe it and never keep their own copy. */
class FavouritesRepository @Inject constructor(private val dao: FavouriteDao) {

    fun observeAll(): Flow<List<Book>> = dao.observeAll().map { rows -> rows.map { it.toBook() } }

    fun observeIsFavourite(key: String): Flow<Boolean> = dao.observeExists(key)

    suspend fun setFavourite(book: Book, favourite: Boolean) {
        if (favourite) {
            dao.insert(book.toEntity(savedAt = System.currentTimeMillis()))
        } else {
            dao.delete(book.key)
        }
        AppLogger.d(TAG) { "Favourite ${if (favourite) "added" else "removed"}: ${book.key}" }
    }
}
