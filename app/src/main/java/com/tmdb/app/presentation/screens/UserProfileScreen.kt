package com.tmdb.app.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tmdb.app.presentation.viewmodel.AuthViewModel
import com.tmdb.app.presentation.viewmodel.UserProfileViewModel
import com.tmdb.app.util.ThemePreferences
import com.tmdb.app.util.getMessage
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.EntryPointAccessors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    onLogout: () -> Unit,
    onThemeChange: ((Boolean) -> Unit)? = null,
    authViewModel: AuthViewModel = hiltViewModel(),
    profileViewModel: UserProfileViewModel = hiltViewModel()
) {
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showGenresDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    
    val authUiState by authViewModel.uiState.collectAsState()
    val profileUiState by profileViewModel.uiState.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    
    val context = LocalContext.current
    val themePreferences = remember {
        EntryPointAccessors.fromApplication(
            context.applicationContext,
            ThemePreferencesEntryPoint::class.java
        ).themePreferences()
    }
    var isDarkTheme by remember { mutableStateOf(themePreferences.isDarkTheme()) }

    LaunchedEffect(authUiState.isLoggedIn) {
        if (!authUiState.isLoggedIn) {
            onLogout()
        } else if (authUiState.isLoggedIn && !authUiState.isGuest) {
            profileViewModel.forceSyncGenresToOneSignal()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("👤 Mi Perfil") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Filled.Person,
                contentDescription = null,
                modifier = Modifier.size(120.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            currentUser?.let { user ->
                Text(
                    user.name,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    user.email,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ProfileMenuItem(
                        icon = Icons.Filled.Person,
                        title = "Perfil",
                        subtitle = "Información de tu cuenta"
                    ) {
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    ProfileMenuItem(
                        icon = Icons.Filled.Lock,
                        title = "Cambiar Contraseña",
                        subtitle = "Actualiza tu contraseña"
                    ) {
                        showPasswordDialog = true
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                isDarkTheme = !isDarkTheme
                                themePreferences.setDarkTheme(isDarkTheme)
                                onThemeChange?.invoke(isDarkTheme)
                            }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (isDarkTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    "Tema",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    if (isDarkTheme) "Modo oscuro" else "Modo claro",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = isDarkTheme,
                            onCheckedChange = {
                                isDarkTheme = it
                                themePreferences.setDarkTheme(it)
                                onThemeChange?.invoke(it)
                            }
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    val notificationRepository = remember {
                        EntryPointAccessors.fromApplication(
                            context.applicationContext,
                            NotificationRepositoryEntryPoint::class.java
                        ).notificationRepository()
                    }
                    var notificationsEnabled by remember { mutableStateOf(notificationRepository.areNotificationsEnabled()) }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                notificationsEnabled = !notificationsEnabled
                                notificationRepository.setNotificationsEnabled(notificationsEnabled)
                            }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Notifications,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    "Notificaciones",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    if (notificationsEnabled) "Activadas" else "Desactivadas",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = {
                                notificationsEnabled = it
                                notificationRepository.setNotificationsEnabled(it)
                            }
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    ProfileMenuItem(
                        icon = Icons.Filled.Category,
                        title = "Géneros Favoritos",
                        subtitle = "${profileUiState.favoriteGenres.size} géneros seleccionados"
                    ) {
                        showGenresDialog = true
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    ProfileMenuItem(
                        icon = Icons.Filled.ExitToApp,
                        title = "Cerrar Sesión",
                        subtitle = "Salir de tu cuenta",
                        isDestructive = true
                    ) {
                        showLogoutDialog = true
                    }
                }
            }
        }
    }

    if (showPasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showPasswordDialog = false },
            onConfirm = { currentPassword, newPassword ->
                profileViewModel.updatePassword(currentPassword, newPassword)
                showPasswordDialog = false
            },
            viewModel = profileViewModel
        )
    }

    if (showGenresDialog) {
        FavoriteGenresDialog(
            onDismiss = { showGenresDialog = false },
            onConfirm = { genres ->
                profileViewModel.updateFavoriteGenres(genres)
                showGenresDialog = false
            },
            viewModel = profileViewModel
        )
    }

    if (showLogoutDialog) {
        LogoutConfirmationDialog(
            onDismiss = { showLogoutDialog = false },
            onConfirm = {
                authViewModel.logout()
                showLogoutDialog = false
            }
        )
    }

    profileUiState.successMessage?.let {
        LaunchedEffect(it) {
            kotlinx.coroutines.delay(com.tmdb.app.util.Constants.SUCCESS_MESSAGE_DURATION)
            profileViewModel.clearMessages()
        }
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface ThemePreferencesEntryPoint {
    fun themePreferences(): ThemePreferences
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface NotificationRepositoryEntryPoint {
    fun notificationRepository(): com.tmdb.app.data.repository.NotificationRepository
}

@Composable
fun ProfileMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            Icons.Filled.ChevronRight,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit,
    viewModel: UserProfileViewModel
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cambiar Contraseña") },
        text = {
            Column {
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = { currentPassword = it },
                    label = { Text("Contraseña Actual") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("Nueva Contraseña") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirmar Nueva Contraseña") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                )
                uiState.error?.let { error ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error.getMessage(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (newPassword == confirmPassword && newPassword.length >= com.tmdb.app.util.Constants.MIN_PASSWORD_LENGTH) {
                        onConfirm(currentPassword, newPassword)
                    }
                },
                enabled = currentPassword.isNotBlank() &&
                        newPassword.isNotBlank() &&
                        newPassword == confirmPassword &&
                        newPassword.length >= com.tmdb.app.util.Constants.MIN_PASSWORD_LENGTH &&
                        !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp))
                } else {
                    Text("Confirmar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun FavoriteGenresDialog(
    onDismiss: () -> Unit,
    onConfirm: (List<com.tmdb.app.domain.model.Genre>) -> Unit,
    viewModel: UserProfileViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedGenres by remember { mutableStateOf<Set<Int>>(uiState.favoriteGenres.map { it.id }.toSet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Géneros Favoritos") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(uiState.availableGenres) { genre ->
                        FilterChip(
                            selected = selectedGenres.contains(genre.id),
                            onClick = {
                                selectedGenres = if (selectedGenres.contains(genre.id)) {
                                    selectedGenres - genre.id
                                } else {
                                    selectedGenres + genre.id
                                }
                            },
                            label = { Text(genre.name) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val genres = uiState.availableGenres.filter { selectedGenres.contains(it.id) }
                    onConfirm(genres)
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun LogoutConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cerrar Sesión") },
        text = { Text("¿Estás seguro de que deseas cerrar sesión?") },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Sí, cerrar sesión")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
