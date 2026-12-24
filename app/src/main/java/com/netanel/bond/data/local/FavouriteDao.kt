package com.netanel.bond.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavouriteDao {

    /** Newest first. */
    @Query("SELECT * FROM favourites ORDER BY savedAt DESC")
    fun observeAll(): Flow<List<FavouriteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favourites WHERE bookKey = :bookKey)")
    fun observeExists(bookKey: String): Flow<Boolean>

    /** Saving a book twice keeps the first row, so its place in the list does not change. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favourite: FavouriteEntity)

    @Query("DELETE FROM favourites WHERE bookKey = :bookKey")
    suspend fun delete(bookKey: String)
}
