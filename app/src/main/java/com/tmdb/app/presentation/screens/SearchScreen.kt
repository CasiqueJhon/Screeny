package com.tmdb.app.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.tmdb.app.presentation.components.EmptyState
import com.tmdb.app.presentation.components.MovieListItemSkeleton
import com.tmdb.app.presentation.viewmodel.SearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onMovieClick: (Int) -> Unit,
    onTVShowClick: (Int) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
    tvViewModel: com.tmdb.app.presentation.viewmodel.SearchTVViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val uiState by viewModel.uiState.collectAsState()
    val tvUiState by tvViewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(if (selectedTab == 0) "🔍 Buscar Películas" else "🔍 Buscar Series") })
        }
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
            
            OutlinedTextField(
                value = if (selectedTab == 0) uiState.query else tvUiState.query,
                onValueChange = { query ->
                    if (selectedTab == 0) viewModel.onQueryChange(query) else tvViewModel.onQueryChange(query)
                },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                placeholder = { Text(if (selectedTab == 0) "Buscar película..." else "Buscar serie...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.large
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    0 -> {
                        when {
                            uiState.isLoading -> LazyColumn(contentPadding = PaddingValues(8.dp)) {
                                items(8) {
                                    MovieListItemSkeleton()
                                }
                            }
                            uiState.query.isBlank() -> EmptyState(
                                message = "Escribe para buscar películas...",
                                icon = androidx.compose.material.icons.Icons.Filled.Search,
                                modifier = Modifier.align(Alignment.Center)
                            )
                            uiState.movies.isEmpty() && !uiState.isLoading -> EmptyState(
                                message = "Lo sentimos, no se han encontrado películas",
                                modifier = Modifier.align(Alignment.Center)
                            )
                            else -> LazyColumn(contentPadding = PaddingValues(8.dp)) {
                                items(uiState.movies) { movie ->
                                    MovieListItem(movie = movie, onClick = { onMovieClick(movie.id) })
                                }
                            }
                        }
                    }
                    1 -> {
                        when {
                            tvUiState.isLoading -> LazyColumn(contentPadding = PaddingValues(8.dp)) {
                                items(8) {
                                    MovieListItemSkeleton()
                                }
                            }
                            tvUiState.query.isBlank() -> EmptyState(
                                message = "Escribe para buscar series...",
                                icon = androidx.compose.material.icons.Icons.Filled.Search,
                                modifier = Modifier.align(Alignment.Center)
                            )
                            tvUiState.tvShows.isEmpty() && !tvUiState.isLoading -> EmptyState(
                                message = "Lo sentimos, no se han encontrado series",
                                modifier = Modifier.align(Alignment.Center)
                            )
                            else -> LazyColumn(contentPadding = PaddingValues(8.dp)) {
                                items(tvUiState.tvShows) { tvShow ->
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

@Composable
fun MovieListItem(movie: com.tmdb.app.domain.model.Movie, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 8.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w200${movie.posterPath}",
                contentDescription = movie.title,
                modifier = Modifier.size(60.dp, 90.dp).clip(MaterialTheme.shapes.small),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(movie.title, style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold)
                Text("⭐ ${"%.1f".format(movie.voteAverage)}", style = MaterialTheme.typography.bodySmall)
                movie.releaseDate?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
