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
data class MovieDetailUiState(
    val movie: MovieDetail? = null,
    val cast: List<CastMember> = emptyList(),
    val videos: List<Video> = emptyList(),
    val similarMovies: List<Movie> = emptyList(),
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
class MovieDetailViewModel @Inject constructor(
    private val repository: MovieRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MovieDetailUiState())
    val uiState: StateFlow<MovieDetailUiState> = _uiState.asStateFlow()

    init {
        _uiState.update { it.copy(isGuest = authRepository.isGuest()) }
    }

    fun loadMovieDetail(movieId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val detail = repository.getMovieDetail(movieId)
                val cast = repository.getMovieCredits(movieId)
                val videos = repository.getMovieVideos(movieId)
                val similarMovies = try {
                    repository.getSimilarMovies(movieId)
                } catch (e: Exception) {
                    emptyList()
                }
                _uiState.update {
                    it.copy(movie = detail, cast = cast, videos = videos, similarMovies = similarMovies, isLoading = false)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.toErrorType()) }
            }
        }
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId()
            repository.isFavorite(movieId, userId).collect { isFav ->
                _uiState.update { it.copy(isFavorite = isFav) }
            }
        }
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId()
            repository.getUserRating(movieId, userId).collect { rating ->
                _uiState.update { it.copy(userRating = rating) }
            }
        }
        loadReviews(movieId)
        loadWatchProviders(movieId)
    }

    fun loadReviews(movieId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingReviews = true) }
            try {
                val reviews = repository.getMovieReviews(movieId)
                _uiState.update { it.copy(reviews = reviews.take(3), isLoadingReviews = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingReviews = false) }
            }
        }
    }

    fun loadWatchProviders(movieId: Int) {
        viewModelScope.launch {
            try {
                val providers = repository.getMovieWatchProviders(movieId)
                _uiState.update { it.copy(watchProviders = providers) }
            } catch (e: Exception) {
            }
        }
    }

    fun rateMovie(movieId: Int, rating: Double) {
        if (authRepository.isGuest()) {
            _uiState.update { it.copy(showGuestDialog = true) }
            return
        }
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId()
            repository.rateMovie(movieId, rating, userId)
        }
    }

    fun deleteRating(movieId: Int) {
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId()
            repository.deleteMovieRating(movieId, userId)
        }
    }

    fun toggleFavorite(movie: MovieDetail) {
        if (authRepository.isGuest()) {
            _uiState.update { it.copy(showGuestDialog = true, error = null) }
            return
        }
        _uiState.update { it.copy(error = null, showGuestDialog = false) }
        viewModelScope.launch {
            val movieModel = Movie(
                id = movie.id, title = movie.title, overview = movie.overview,
                posterPath = movie.posterPath, backdropPath = movie.backdropPath,
                voteAverage = movie.voteAverage, voteCount = movie.voteCount,
                releaseDate = movie.releaseDate, genreIds = emptyList()
            )
            val userId = authRepository.getCurrentUserId()
            if (userId != null) {
                if (_uiState.value.isFavorite) {
                    repository.removeFavorite(movie.id, userId)
                } else {
                    repository.addFavorite(movieModel, userId)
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
