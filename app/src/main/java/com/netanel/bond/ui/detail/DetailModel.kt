package com.netanel.bond.ui.detail

import com.netanel.bond.data.Book

data class DetailUiState(
    val book: Book,
    /** Null until the database has answered, so the toggle never shows a wrong value. */
    val isFavourite: Boolean? = null,
)

/** What the user did on the screen. */
sealed interface DetailUiEvent {
    data class FavouriteChanged(val favourite: Boolean) : DetailUiEvent
}
