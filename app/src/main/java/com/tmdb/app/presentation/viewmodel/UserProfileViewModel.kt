package com.tmdb.app.presentation.viewmodel

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tmdb.app.data.repository.AuthRepository
import com.tmdb.app.data.repository.MovieRepository
import com.tmdb.app.domain.model.Genre
import com.tmdb.app.util.ErrorType
import com.tmdb.app.util.toErrorType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@Stable
data class UserProfileUiState(
    val name: String = "",
    val email: String = "",
    val favoriteGenres: List<Genre> = emptyList(),
    val availableGenres: List<Genre> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingGenres: Boolean = false,
    val error: ErrorType? = null,
    val successMessage: String? = null
)

@HiltViewModel
class UserProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val movieRepository: MovieRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserProfileUiState())
    val uiState: StateFlow<UserProfileUiState> = _uiState.asStateFlow()

    init {
        loadUserData()
        loadAvailableGenres()
        syncGenresToOneSignal()
    }
    
    private fun syncGenresToOneSignal() {
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId()
            if (userId != null && !authRepository.isGuest()) {
                kotlinx.coroutines.delay(500)
                val user = authRepository.getUserByIdSync(userId)
                user?.let {
                    if (it.favoriteGenres.isNotBlank()) {
                        val genreIds = it.favoriteGenres.split(",").mapNotNull { id -> id.toIntOrNull() }
                        if (genreIds.isNotEmpty()) {
                            val genreTags = genreIds.associate { "genre_$it" to "true" }
                            com.tmdb.app.util.OneSignalHelper.setUserId(userId.toString())
                            com.tmdb.app.util.OneSignalHelper.setTags(genreTags)
                        }
                    }
                }
            }
        }
    }

    private fun loadUserData() {
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId()
            if (userId != null) {
                authRepository.getCurrentUser().collect { user ->
                    user?.let {
                        val genreIds = if (it.favoriteGenres.isNotBlank()) {
                            it.favoriteGenres.split(",").mapNotNull { id -> id.toIntOrNull() }
                        } else {
                            emptyList()
                        }
                        val genres = _uiState.value.availableGenres.filter { g -> genreIds.contains(g.id) }
                        _uiState.update { state ->
                            state.copy(
                                name = it.name,
                                email = it.email,
                                favoriteGenres = genres
                            )
                        }
                    }
                }
            }
        }
    }

    private fun loadAvailableGenres() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingGenres = true) }
            try {
                val genres = movieRepository.getMovieGenres()
                _uiState.update {
                    it.copy(
                        availableGenres = genres,
                        isLoadingGenres = false
                    )
                }
                loadUserData()
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingGenres = false, error = e.toErrorType()) }
            }
        }
    }

    fun updatePassword(currentPassword: String, newPassword: String) {
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId()
            if (userId == null) {
                _uiState.update { it.copy(error = ErrorType.Auth("Usuario no encontrado")) }
                return@launch
            }

            val user = authRepository.getUserByIdSync(userId)
            if (user == null || user.passwordHash != hashPassword(currentPassword)) {
                _uiState.update { it.copy(error = ErrorType.Auth("Contraseña actual incorrecta")) }
                return@launch
            }

            _uiState.update { it.copy(isLoading = true, error = null) }
            authRepository.updatePassword(userId, newPassword)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Contraseña actualizada correctamente"
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = ErrorType.Auth(e.message ?: "Error desconocido")) }
                }
        }
    }

    fun updateFavoriteGenres(genres: List<Genre>) {
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId()
            if (userId == null) {
                _uiState.update { it.copy(error = ErrorType.Auth("Usuario no encontrado")) }
                return@launch
            }

            _uiState.update { it.copy(isLoading = true, error = null) }
            authRepository.updateFavoriteGenres(userId, genres)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            favoriteGenres = genres,
                            isLoading = false,
                            successMessage = "Géneros favoritos actualizados"
                        )
                    }
                    syncGenresToOneSignal()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = ErrorType.Auth(e.message ?: "Error desconocido")) }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }
    
    fun forceSyncGenresToOneSignal() {
        syncGenresToOneSignal()
    }

    private fun hashPassword(password: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(password.toByteArray())
        return hash.joinToString("") { "%02x".format(it) }
    }
}
