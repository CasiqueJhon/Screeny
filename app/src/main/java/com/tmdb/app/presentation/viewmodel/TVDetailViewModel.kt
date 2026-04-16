package com.tmdb.app.presentation.viewmodel

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tmdb.app.data.repository.AuthRepository
import com.tmdb.app.data.repository.MovieRepository
import com.tmdb.app.domain.model.*
import com.tmdb.app.util.ErrorType
import com.tmdb.app.util.toErrorType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@Stable
data class TVDetailUiState(
    val tvShow: TVShowDetail? = null,
    val cast: List<CastMember> = emptyList(),
    val videos: List<Video> = emptyList(),
    val reviews: List<Review> = emptyList(),
    val watchProviders: WatchProviders? = null,
    val isFavorite: Boolean = false,
    val userRating: Double? = null,
    val isLoading: Boolean = false,
    val isLoadingReviews: Boolean = false,
    val error: ErrorType? = null,
    val isGuest: Boolean = true,
    val showGuestDialog: Boolean = false
)

@HiltViewModel
class TVDetailViewModel @Inject constructor(
    private val repository: MovieRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TVDetailUiState())
    val uiState: StateFlow<TVDetailUiState> = _uiState.asStateFlow()

    init {
        _uiState.update { it.copy(isGuest = authRepository.isGuest()) }
    }

    fun loadTVShowDetail(tvId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val detail = repository.getTVShowDetail(tvId)
                val cast = repository.getTVShowCredits(tvId)
                val videos = repository.getTVShowVideos(tvId)
                _uiState.update {
                    it.copy(tvShow = detail, cast = cast, videos = videos, isLoading = false)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.toErrorType()) }
            }
        }
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId()
            repository.isTVShowFavorite(tvId, userId).collect { isFav ->
                _uiState.update { it.copy(isFavorite = isFav) }
            }
        }
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId()
            repository.getUserTVShowRating(tvId, userId).collect { rating ->
                _uiState.update { it.copy(userRating = rating) }
            }
        }
        loadReviews(tvId)
        loadWatchProviders(tvId)
    }

    fun loadReviews(tvId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingReviews = true) }
            try {
                val reviews = repository.getTVShowReviews(tvId)
                _uiState.update { it.copy(reviews = reviews.take(3), isLoadingReviews = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingReviews = false) }
            }
        }
    }

    fun loadWatchProviders(tvId: Int) {
        viewModelScope.launch {
            try {
                val providers = repository.getTVShowWatchProviders(tvId)
                _uiState.update { it.copy(watchProviders = providers) }
            } catch (e: Exception) {
            }
        }
    }

    fun rateTVShow(tvId: Int, rating: Double) {
        if (authRepository.isGuest()) {
            _uiState.update { it.copy(showGuestDialog = true) }
            return
        }
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId()
            repository.rateTVShow(tvId, rating, userId)
        }
    }

    fun deleteRating(tvId: Int) {
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId()
            repository.deleteTVShowRating(tvId, userId)
        }
    }

    fun toggleFavorite(tvShow: TVShowDetail) {
        if (authRepository.isGuest()) {
            _uiState.update { it.copy(showGuestDialog = true, error = null) }
            return
        }
        _uiState.update { it.copy(error = null, showGuestDialog = false) }
        viewModelScope.launch {
            val tvShowModel = TVShow(
                id = tvShow.id, name = tvShow.name, overview = tvShow.overview,
                posterPath = tvShow.posterPath, backdropPath = tvShow.backdropPath,
                voteAverage = tvShow.voteAverage, voteCount = tvShow.voteCount,
                firstAirDate = tvShow.firstAirDate, popularity = 0.0, genreIds = emptyList()
            )
            val userId = authRepository.getCurrentUserId()
            if (userId != null) {
                if (_uiState.value.isFavorite) {
                    repository.removeFavoriteTVShow(tvShow.id, userId)
                } else {
                    repository.addFavoriteTVShow(tvShowModel, userId)
                }
            }
        }
    }

    fun dismissGuestDialog() {
        _uiState.update { it.copy(showGuestDialog = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
