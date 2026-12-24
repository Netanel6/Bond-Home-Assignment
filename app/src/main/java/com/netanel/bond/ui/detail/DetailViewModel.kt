package com.netanel.bond.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.netanel.bond.data.FavouritesRepository
import com.netanel.bond.navigation.DetailRoute
import com.netanel.bond.navigation.toBook
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val favourites: FavouritesRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val book = savedStateHandle.toRoute<DetailRoute>().toBook()

    val state: StateFlow<DetailUiState> = favourites.observeIsFavourite(book.key)
        .map { DetailUiState(book, it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState(book))

    fun onEvent(event: DetailUiEvent) {
        when (event) {
            is DetailUiEvent.FavouriteChanged -> viewModelScope.launch {
                favourites.setFavourite(book, event.favourite)
            }
        }
    }
}
