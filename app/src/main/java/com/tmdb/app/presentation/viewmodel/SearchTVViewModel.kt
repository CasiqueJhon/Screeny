package com.tmdb.app.presentation.viewmodel

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tmdb.app.data.repository.MovieRepository
import com.tmdb.app.domain.model.TVShow
import com.tmdb.app.util.Constants
import com.tmdb.app.util.ErrorType
import com.tmdb.app.util.toErrorType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@Stable
data class SearchTVUiState(
    val query: String = "",
    val tvShows: List<TVShow> = emptyList(),
    val isLoading: Boolean = false,
    val error: ErrorType? = null
)

@HiltViewModel
class SearchTVViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchTVUiState())
    val uiState: StateFlow<SearchTVUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        searchJob?.cancel()
        if (query.isBlank()) {
            _uiState.update { it.copy(tvShows = emptyList(), isLoading = false) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(Constants.SEARCH_DEBOUNCE_DELAY)
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val results = repository.searchTVShows(query)
                _uiState.update { it.copy(tvShows = results, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.toErrorType()) }
            }
        }
    }
}
