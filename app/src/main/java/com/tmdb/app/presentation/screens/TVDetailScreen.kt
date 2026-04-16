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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.tmdb.app.R
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.tmdb.app.domain.model.CastMember
import com.tmdb.app.domain.model.Video
import com.tmdb.app.presentation.components.GuestFavoritesDialog
import com.tmdb.app.presentation.components.MovieDetailSkeleton
import com.tmdb.app.presentation.components.RatingBar
import com.tmdb.app.presentation.components.ReviewCard
import com.tmdb.app.presentation.components.WatchProvidersRow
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
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    IconButton(
                        onClick = { uiState.tvShow?.let { viewModel.toggleFavorite(it) } }
                    ) {
                        Icon(
                            if (uiState.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (uiState.isGuest) stringResource(R.string.login_to_save_favorites) else stringResource(R.string.favorite),
                            tint = if (uiState.isFavorite) colorResource(R.color.favorite_red) else MaterialTheme.colorScheme.onSurface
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
                            modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.backdrop_height)),
                            contentScale = ContentScale.Crop
                        )

                        Column(modifier = Modifier.padding(dimensionResource(R.dimen.spacing_large))) {

                            Text(tvShow.name, style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold)
                            tvShow.tagline?.takeIf { it.isNotBlank() }?.let {
                                Text("\"$it\"", style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                            }

                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

                            if (!uiState.isGuest) {
                                RatingBar(
                                    currentRating = uiState.userRating,
                                    onRatingSelected = { rating ->
                                        viewModel.rateTVShow(tvId, rating)
                                    },
                                    onRatingDeleted = {
                                        viewModel.deleteRating(tvId)
                                    },
                                    enabled = !uiState.isLoading,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_large))) {
                                InfoChip("⭐ ${"%.1f".format(tvShow.voteAverage)}/10")
                                InfoChip("🗳️ ${tvShow.voteCount} ${stringResource(R.string.votes)}")
                                tvShow.numberOfSeasons?.let { InfoChip("📺 ${it} ${stringResource(R.string.seasons)}") }
                                tvShow.numberOfEpisodes?.let { InfoChip("🎬 ${it} ${stringResource(R.string.episodes)}") }
                            }

                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

                            if (tvShow.genres.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
                                    items(tvShow.genres) { genre ->
                                        AssistChip(onClick = {}, label = { Text(genre) })
                                    }
                                }
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))
                            }

                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding_medium))) {
                                    tvShow.firstAirDate?.let {
                                        DetailRow("📅 ${stringResource(R.string.release_date)}", it)
                                    }
                                    DetailRow("📊 ${stringResource(R.string.status)}", tvShow.status)
                                }
                            }

                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_large)))

                            Text(stringResource(R.string.synopsis), style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                            Text(tvShow.overview, style = MaterialTheme.typography.bodyMedium)

                            if (uiState.cast.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.section_spacing)))
                                Text("🎭 ${stringResource(R.string.cast)}", style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))) {
                                    items(uiState.cast) { member ->
                                        CastCard(
                                            member = member,
                                            onClick = { onActorClick(member.id) }
                                        )
                                    }
                                }
                            }

                            if (uiState.videos.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.section_spacing)))
                                Text("🎬 ${stringResource(R.string.trailers)}", style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                                uiState.videos.forEachIndexed { index, video ->
                                    key("youtube_player_${video.key}_$index") {
                                        YoutubePlayer(
                                            videoKey = video.key,
                                            title = video.name
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))
                                }
                            }

                            if (uiState.reviews.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.section_spacing)))
                                Text("📝 ${stringResource(R.string.reviews)}", style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                                uiState.reviews.forEach { review ->
                                    ReviewCard(
                                        review = review,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))
                                }
                            }

                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.section_spacing)))
                            Text("📺 ${stringResource(R.string.where_to_watch)}", style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                            WatchProvidersRow(
                                watchProviders = uiState.watchProviders,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.bottom_padding)))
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
