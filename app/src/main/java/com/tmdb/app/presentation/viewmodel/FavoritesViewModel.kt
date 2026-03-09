package com.tmdb.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tmdb.app.data.repository.AuthRepository
import com.tmdb.app.data.repository.MovieRepository
import com.tmdb.app.domain.model.Movie
import com.tmdb.app.domain.model.TVShow
import com.tmdb.app.util.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: MovieRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    val favoriteMovies: StateFlow<List<Movie>> = authRepository.getCurrentUserIdFlow()
        .flatMapLatest { userId ->
            repository.getAllFavorites(userId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(Constants.STATE_IN_SUBSCRIPTION_TIMEOUT), emptyList())
    
    val favoriteTVShows: StateFlow<List<TVShow>> = authRepository.getCurrentUserIdFlow()
        .flatMapLatest { userId ->
            repository.getAllFavoriteTVShows(userId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(Constants.STATE_IN_SUBSCRIPTION_TIMEOUT), emptyList())
}
