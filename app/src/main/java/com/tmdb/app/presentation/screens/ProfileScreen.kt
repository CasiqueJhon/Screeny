package com.tmdb.app.presentation.screens

import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.tmdb.app.presentation.viewmodel.AuthViewModel

@Composable
fun ProfileScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onLogout: () -> Unit,
    onThemeChange: ((Boolean) -> Unit)? = null,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val authUiState by authViewModel.uiState.collectAsState()

    if (authUiState.isLoggedIn && !authUiState.isGuest) {
        UserProfileScreen(onLogout = onLogout, onThemeChange = onThemeChange)
    } else {
        LoginScreen(
            onLoginSuccess = onLogout,
            onRegisterClick = onNavigateToRegister,
            onGuestClick = onLogout
        )
    }
}
