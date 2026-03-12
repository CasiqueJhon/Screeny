package com.tmdb.app.presentation.viewmodel

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tmdb.app.data.repository.MovieRepository
import com.tmdb.app.domain.model.ActorCredit
import com.tmdb.app.domain.model.ActorDetail
import com.tmdb.app.util.ErrorType
import com.tmdb.app.util.sortByReleaseDate
import com.tmdb.app.util.toErrorType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@Stable
data class ActorDetailUiState(
    val actor: ActorDetail? = null,
    val credits: List<ActorCredit> = emptyList(),
    val isLoading: Boolean = false,
    val error: ErrorType? = null
)

@HiltViewModel
class ActorDetailViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActorDetailUiState())
    val uiState: StateFlow<ActorDetailUiState> = _uiState.asStateFlow()

    fun loadActorDetail(actorId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val detail = repository.getPersonDetail(actorId)
                val externalIds = repository.getPersonExternalIds(actorId)
                val credits = repository.getPersonCombinedCredits(actorId)
                    .sortByReleaseDate { it.releaseDate }
                _uiState.update {
                    it.copy(
                        actor = detail.copy(externalIds = externalIds),
                        credits = credits,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.toErrorType()) }
            }
        }
    }
}
