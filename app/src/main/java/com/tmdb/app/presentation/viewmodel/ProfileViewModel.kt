package com.tmdb.app.presentation.viewmodel

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tmdb.app.data.repository.MovieRepository
import com.tmdb.app.domain.model.UserAccount
import com.tmdb.app.util.ErrorType
import com.tmdb.app.util.toErrorType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@Stable
data class ProfileUiState(
    val account: UserAccount? = null,
    val isLoading: Boolean = false,
    val error: ErrorType? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: MovieRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val account = repository.getAccountDetails()
                _uiState.update { it.copy(account = account, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.toErrorType()) }
            }
        }
    }
}
