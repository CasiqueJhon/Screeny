package com.tmdb.app.presentation.viewmodel

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tmdb.app.data.repository.AuthRepository
import com.tmdb.app.data.repository.MovieRepository
import com.tmdb.app.domain.model.Genre
import com.tmdb.app.domain.model.TVShow
import com.tmdb.app.util.ErrorType
import com.tmdb.app.util.toErrorType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class TVCategory {
    POPULAR, TOP_RATED, ON_THE_AIR, TRENDING
}

@Stable
data class HomeTVUiState(
    val tvShows: List<TVShow> = emptyList(),
    val filteredTVShows: List<TVShow> = emptyList(),
    val recommendedTVShows: List<TVShow> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val selectedGenreId: Int? = null,
    val isLoading: Boolean = false,
    val isLoadingGenres: Boolean = false,
    val isLoadingRecommendations: Boolean = false,
    val error: ErrorType? = null,
    val currentPage: Int = 1,
    val canLoadMore: Boolean = true,
    val currentCategory: TVCategory = TVCategory.POPULAR
)

@HiltViewModel
class HomeTVViewModel @Inject constructor(
    private val repository: MovieRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeTVUiState())
    val uiState: StateFlow<HomeTVUiState> = _uiState.asStateFlow()

    init {
        loadTVShows(TVCategory.POPULAR)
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
                                val recommended = repository.getRecommendedTVShows(genreIds)
                                _uiState.update { it.copy(recommendedTVShows = recommended, isLoadingRecommendations = false) }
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
                val genres = repository.getTVGenres()
                _uiState.update { it.copy(genres = genres, isLoadingGenres = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingGenres = false, error = e.toErrorType()) }
            }
        }
    }

    fun loadTVShows(category: TVCategory, page: Int = 1) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, currentCategory = category) }
            try {
                val tvShows = when (category) {
                    TVCategory.POPULAR -> repository.getPopularTVShows(page)
                    TVCategory.TOP_RATED -> repository.getTopRatedTVShows(page)
                    TVCategory.ON_THE_AIR -> repository.getOnTheAirTVShows(page)
                    TVCategory.TRENDING -> repository.getTrendingTVShows("day", page)
                }
                _uiState.update { state ->
                    val updatedTVShows = if (page == 1) tvShows else state.tvShows + tvShows
                    state.copy(
                        tvShows = updatedTVShows,
                        filteredTVShows = filterTVShowsByGenre(updatedTVShows, state.selectedGenreId),
                        isLoading = false,
                        currentPage = page,
                        canLoadMore = tvShows.isNotEmpty()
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
                filteredTVShows = filterTVShowsByGenre(state.tvShows, genreId)
            )
        }
    }

    private fun filterTVShowsByGenre(tvShows: List<TVShow>, genreId: Int?): List<TVShow> {
        return if (genreId == null) {
            tvShows
        } else {
            tvShows.filter { it.genreIds.contains(genreId) }
        }
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (!state.isLoading && state.canLoadMore) {
            loadTVShows(state.currentCategory, state.currentPage + 1)
        }
    }
}
