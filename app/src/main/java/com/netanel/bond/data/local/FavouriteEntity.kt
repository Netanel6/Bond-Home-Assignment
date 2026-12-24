package com.netanel.bond.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.netanel.bond.data.Book
import kotlinx.serialization.json.Json

/** The whole book is stored, so favourites can be shown without a network. */
@Entity(tableName = "favourites")
data class FavouriteEntity(
    @PrimaryKey val bookKey: String,
    val title: String,
    /** A JSON array. Names may contain commas, so a joined string would not be safe. */
    val authors: String,
    val year: Int?,
    val coverId: Long?,
    val savedAt: Long,
)

fun Book.toEntity(savedAt: Long) =
    FavouriteEntity(key, title, Json.encodeToString(authors), year, coverId, savedAt)

fun FavouriteEntity.toBook() =
    Book(bookKey, title, Json.decodeFromString(authors), year, coverId)
