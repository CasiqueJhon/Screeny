package com.tmdb.app.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tmdb.app.presentation.components.EmptyState
import com.tmdb.app.presentation.viewmodel.FavoritesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onMovieClick: (Int) -> Unit,
    onTVShowClick: (Int) -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val favoriteMovies by viewModel.favoriteMovies.collectAsState()
    val favoriteTVShows by viewModel.favoriteTVShows.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("❤️ Mis Favoritas") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("🎬 Películas") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("📺 Series") }
                )
            }
            
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    0 -> {
                        if (favoriteMovies.isEmpty()) {
                            EmptyState(
                                message = "No tienes películas favoritas aún",
                                icon = Icons.Filled.FavoriteBorder,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        } else {
                            LazyColumn(contentPadding = PaddingValues(8.dp)) {
                                items(favoriteMovies) { movie ->
                                    MovieListItem(movie = movie, onClick = { onMovieClick(movie.id) })
                                }
                            }
                        }
                    }
                    1 -> {
                        if (favoriteTVShows.isEmpty()) {
                            EmptyState(
                                message = "No tienes series favoritas aún",
                                icon = Icons.Filled.FavoriteBorder,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        } else {
                            LazyColumn(contentPadding = PaddingValues(8.dp)) {
                                items(favoriteTVShows) { tvShow ->
                                    TVShowListItem(tvShow = tvShow, onClick = { onTVShowClick(tvShow.id) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
