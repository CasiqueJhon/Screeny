package com.tmdb.app.presentation.viewmodel

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tmdb.app.data.repository.AuthRepository
import com.tmdb.app.data.repository.MovieRepository
import com.tmdb.app.domain.model.Genre
import com.tmdb.app.domain.model.Movie
import com.tmdb.app.util.ErrorType
import com.tmdb.app.util.toErrorType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class MovieCategory {
    POPULAR, TOP_RATED, UPCOMING, TRENDING
}

@Stable
data class HomeUiState(
    val movies: List<Movie> = emptyList(),
    val filteredMovies: List<Movie> = emptyList(),
    val recommendedMovies: List<Movie> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val selectedGenreId: Int? = null,
    val isLoading: Boolean = false,
    val isLoadingGenres: Boolean = false,
    val isLoadingRecommendations: Boolean = false,
    val error: ErrorType? = null,
    val currentPage: Int = 1,
    val canLoadMore: Boolean = true,
    val currentCategory: MovieCategory = MovieCategory.POPULAR
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MovieRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadMovies(MovieCategory.POPULAR)
        loadGenres()
        loadRecommendations()
    }
    
    fun loadRecommendations() {
        viewModelScope.launch {
            if (!authRepository.isGuest()) {
                val userId = authRepository.getCurrentUserId()
                if (userId != null) {
                    val user = authRepository.getUserByIdSync(userId)
                    user?.let {
                        val genreIds = if (it.favoriteGenres.isNotBlank()) {
                            it.favoriteGenres.split(",").mapNotNull { id -> id.toIntOrNull() }
                        } else {
                            emptyList()
                        }
                        if (genreIds.isNotEmpty()) {
                            _uiState.update { it.copy(isLoadingRecommendations = true) }
                            try {
                                val recommended = repository.getRecommendedMovies(genreIds)
                                _uiState.update { it.copy(recommendedMovies = recommended, isLoadingRecommendations = false) }
                            } catch (e: Exception) {
                                _uiState.update { it.copy(isLoadingRecommendations = false) }
                            }
                        }
                    }
                }
            }
        }
    }

    fun loadGenres() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingGenres = true) }
            try {
                val genres = repository.getMovieGenres()
                _uiState.update { it.copy(genres = genres, isLoadingGenres = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingGenres = false, error = e.toErrorType()) }
            }
        }
    }

    fun loadMovies(category: MovieCategory, page: Int = 1) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, currentCategory = category) }
            try {
                val movies = when (category) {
                    MovieCategory.POPULAR -> repository.getPopularMovies(page)
                    MovieCategory.TOP_RATED -> repository.getTopRatedMovies(page)
                    MovieCategory.UPCOMING -> repository.getUpcomingMovies(page)
                    MovieCategory.TRENDING -> repository.getTrendingMovies("day", page)
                }
                _uiState.update { state ->
                    val updatedMovies = if (page == 1) movies else state.movies + movies
                    state.copy(
                        movies = updatedMovies,
                        filteredMovies = filterMoviesByGenre(updatedMovies, state.selectedGenreId),
                        isLoading = false,
                        currentPage = page,
                        canLoadMore = movies.isNotEmpty()
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.toErrorType()) }
            }
        }
    }

    fun setSelectedGenre(genreId: Int?) {
        _uiState.update { state ->
            state.copy(
                selectedGenreId = genreId,
                filteredMovies = filterMoviesByGenre(state.movies, genreId)
            )
        }
    }

    private fun filterMoviesByGenre(movies: List<Movie>, genreId: Int?): List<Movie> {
        return if (genreId == null) {
            movies
        } else {
            movies.filter { it.genreIds.contains(genreId) }
        }
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (!state.isLoading && state.canLoadMore) {
            loadMovies(state.currentCategory, state.currentPage + 1)
        }
    }
}
