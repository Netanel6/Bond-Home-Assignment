package com.netanel.bond.ui.favourites

import com.netanel.bond.data.Book

/** The screen has no events for its ViewModel: opening a book and going back are navigation. */
data class FavouritesUiState(
    /** Null until the database has answered, so the empty message never flashes. */
    val books: List<Book>? = null,
)
