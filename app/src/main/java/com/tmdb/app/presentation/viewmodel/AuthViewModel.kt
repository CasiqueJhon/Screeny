package com.tmdb.app.presentation.viewmodel

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.tmdb.app.data.repository.AuthRepository
import com.tmdb.app.data.repository.MovieRepository
import com.tmdb.app.domain.model.Genre
import com.tmdb.app.util.Constants
import com.tmdb.app.util.ErrorType
import com.tmdb.app.util.toErrorType
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@Stable
data class AuthUiState(
    val isLoggedIn: Boolean = false,
    val isGuest: Boolean = true,
    val isLoading: Boolean = false,
    val error: ErrorType? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val currentUser = authRepository.getCurrentUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(Constants.STATE_IN_SUBSCRIPTION_TIMEOUT), null)

    init {
        checkAuthState()
    }

    private fun checkAuthState() {
        val userId = authRepository.getCurrentUserId()
        val isGuest = authRepository.isGuest()
        _uiState.update {
            it.copy(
                isLoggedIn = userId != null,
                isGuest = isGuest
            )
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            authRepository.login(email, password)
                .onSuccess {
                    _uiState.update { it.copy(isLoggedIn = true, isGuest = false, isLoading = false) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = ErrorType.Auth(e.message ?: "Error de autenticación")) }
                }
        }
    }

    fun register(name: String, email: String, password: String, favoriteGenres: List<Genre>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            authRepository.register(name, email, password, favoriteGenres)
                .onSuccess {
                    _uiState.update { it.copy(isLoggedIn = true, isGuest = false, isLoading = false) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = ErrorType.Auth(e.message ?: "Error de autenticación")) }
                }
        }
    }

    fun logout() {
        authRepository.logoutGoogle(context)
        _uiState.update { it.copy(isLoggedIn = false, isGuest = true) }
    }

    fun continueAsGuest() {
        authRepository.continueAsGuest()
        _uiState.update { it.copy(isGuest = true, isLoggedIn = false) }
    }

    fun signInWithGoogle(account: GoogleSignInAccount) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            authRepository.signInWithGoogle(account)
                .onSuccess {
                    _uiState.update { it.copy(isLoggedIn = true, isGuest = false, isLoading = false) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = ErrorType.Auth(e.message ?: "Error de autenticación con Google")) }
                }
        }
    }
}
