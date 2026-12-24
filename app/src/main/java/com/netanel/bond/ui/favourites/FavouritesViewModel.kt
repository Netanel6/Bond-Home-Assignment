package com.netanel.bond.ui.favourites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.netanel.bond.data.FavouritesRepository
import com.netanel.bond.logging.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val TAG = "FavouritesViewModel"

@HiltViewModel
class FavouritesViewModel @Inject constructor(repository: FavouritesRepository) : ViewModel() {

    val state: StateFlow<FavouritesUiState> = repository.observeAll()
        .map { books ->
            AppLogger.d(TAG) { "Favourites loaded: ${books.size}" }
            FavouritesUiState(books)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavouritesUiState())
}
