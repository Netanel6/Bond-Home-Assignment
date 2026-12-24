package com.netanel.bond.navigation

import com.netanel.bond.data.Book
import kotlinx.serialization.Serializable

@Serializable
data object SearchRoute

@Serializable
data object FavouritesRoute

/** Carries the whole book: search already returned every field, so Detail also works offline. */
@Serializable
data class DetailRoute(
    val key: String,
    val title: String,
    val authors: List<String>,
    val year: Int?,
    val coverId: Long?,
)

fun Book.toDetailRoute() = DetailRoute(key, title, authors, year, coverId)

fun DetailRoute.toBook() = Book(key, title, authors, year, coverId)
