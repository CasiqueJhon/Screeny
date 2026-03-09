package com.tmdb.app.presentation.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.tmdb.app.domain.model.CastMember
import com.tmdb.app.domain.model.Video
import com.tmdb.app.presentation.components.GuestFavoritesDialog
import com.tmdb.app.presentation.components.MovieDetailSkeleton
import com.tmdb.app.presentation.viewmodel.TVDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TVDetailScreen(
    tvId: Int,
    onBack: () -> Unit,
    onNavigateToRegister: () -> Unit = {},
    onActorClick: (Int) -> Unit = {},
    viewModel: TVDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(tvId) { viewModel.loadTVShowDetail(tvId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.tvShow?.name ?: "", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { uiState.tvShow?.let { viewModel.toggleFavorite(it) } }
                    ) {
                        Icon(
                            if (uiState.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (uiState.isGuest) "Inicia sesión para guardar favoritos" else "Favorito",
                            tint = if (uiState.isFavorite) Color.Red else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when {
                uiState.isLoading -> {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        MovieDetailSkeleton()
                    }
                }
                uiState.tvShow != null -> {
                    val tvShow = uiState.tvShow!!
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {

                        AsyncImage(
                            model = "https://image.tmdb.org/t/p/w780${tvShow.backdropPath ?: tvShow.posterPath}",
                            contentDescription = tvShow.name,
                            modifier = Modifier.fillMaxWidth().height(220.dp),
                            contentScale = ContentScale.Crop
                        )

                        Column(modifier = Modifier.padding(16.dp)) {

                            Text(tvShow.name, style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold)
                            tvShow.tagline?.takeIf { it.isNotBlank() }?.let {
                                Text("\"$it\"", style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                InfoChip("⭐ ${"%.1f".format(tvShow.voteAverage)}/10")
                                InfoChip("🗳️ ${tvShow.voteCount} votos")
                                tvShow.numberOfSeasons?.let { InfoChip("📺 ${it} temporadas") }
                                tvShow.numberOfEpisodes?.let { InfoChip("🎬 ${it} episodios") }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            if (tvShow.genres.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(tvShow.genres) { genre ->
                                        AssistChip(onClick = {}, label = { Text(genre) })
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    tvShow.firstAirDate?.let {
                                        DetailRow("📅 Estreno", it)
                                    }
                                    DetailRow("📊 Estado", tvShow.status)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text("Sinopsis", style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(tvShow.overview, style = MaterialTheme.typography.bodyMedium)

                            if (uiState.cast.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(20.dp))
                                Text("🎭 Reparto", style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    items(uiState.cast) { member ->
                                        CastCard(
                                            member = member,
                                            onClick = { onActorClick(member.id) }
                                        )
                                    }
                                }
                            }

                            if (uiState.videos.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(20.dp))
                                Text("🎬 Trailers", style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                uiState.videos.forEachIndexed { index, video ->
                                    key("youtube_player_${video.key}_$index") {
                                        YoutubePlayer(
                                            videoKey = video.key,
                                            title = video.name
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
            if (uiState.showGuestDialog) {
                GuestFavoritesDialog(
                    onDismiss = { viewModel.dismissGuestDialog() },
                    onCreateAccount = {
                        viewModel.dismissGuestDialog()
                        onNavigateToRegister()
                    }
                )
            }
        }
    }
}
