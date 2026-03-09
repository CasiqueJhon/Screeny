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
import com.tmdb.app.presentation.viewmodel.SearchTVViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchTVScreen(
    onTVShowClick: (Int) -> Unit,
    viewModel: SearchTVViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("🔍 Buscar Series") })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                placeholder = { Text("Buscar serie...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.large
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.isLoading -> CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                    uiState.query.isBlank() -> Text(
                        "Escribe para buscar...",
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    uiState.tvShows.isEmpty() && !uiState.isLoading -> Text(
                        "No se encontraron resultados",
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    else -> LazyColumn(contentPadding = PaddingValues(8.dp)) {
                        items(uiState.tvShows) { tvShow ->
                            TVShowListItem(tvShow = tvShow, onClick = { onTVShowClick(tvShow.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TVShowListItem(tvShow: com.tmdb.app.domain.model.TVShow, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 8.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w200${tvShow.posterPath}",
                contentDescription = tvShow.name,
                modifier = Modifier.size(60.dp, 90.dp).clip(MaterialTheme.shapes.small),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(tvShow.name, style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold)
                Text("⭐ ${"%.1f".format(tvShow.voteAverage)}", style = MaterialTheme.typography.bodySmall)
                tvShow.firstAirDate?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
