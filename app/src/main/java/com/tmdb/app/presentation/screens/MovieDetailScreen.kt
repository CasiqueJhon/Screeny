package com.tmdb.app.presentation.screens

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import com.tmdb.app.R
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.tmdb.app.domain.model.CastMember
import com.tmdb.app.domain.model.Movie
import com.tmdb.app.domain.model.Video
import com.tmdb.app.presentation.components.GuestFavoritesDialog
import com.tmdb.app.presentation.components.MovieDetailSkeleton
import com.tmdb.app.presentation.components.RatingBar
import com.tmdb.app.presentation.components.ReviewCard
import com.tmdb.app.presentation.components.WatchProvidersRow
import com.tmdb.app.presentation.screens.MovieCard
import com.tmdb.app.presentation.viewmodel.MovieDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailScreen(
    movieId: Int,
    onBack: () -> Unit,
    onNavigateToRegister: () -> Unit = {},
    onActorClick: (Int) -> Unit = {},
    onMovieClick: (Int) -> Unit = {},
    viewModel: MovieDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(movieId) { viewModel.loadMovieDetail(movieId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.movie?.title ?: "", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    IconButton(
                        onClick = { uiState.movie?.let { viewModel.toggleFavorite(it) } }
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
                uiState.movie != null -> {
                    val movie = uiState.movie!!
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {

                        AsyncImage(
                            model = "https://image.tmdb.org/t/p/w780${movie.backdropPath ?: movie.posterPath}",
                            contentDescription = movie.title,
                            modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.backdrop_height)),
                            contentScale = ContentScale.Crop
                        )

                        Column(modifier = Modifier.padding(dimensionResource(R.dimen.spacing_large))) {

                            Text(movie.title, style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold)
                            movie.tagline?.takeIf { it.isNotBlank() }?.let {
                                Text("\"$it\"", style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                            }

                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

                            if (!uiState.isGuest) {
                                RatingBar(
                                    currentRating = uiState.userRating,
                                    onRatingSelected = { rating ->
                                        viewModel.rateMovie(movieId, rating)
                                    },
                                    onRatingDeleted = {
                                        viewModel.deleteRating(movieId)
                                    },
                                    enabled = !uiState.isLoading,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_large))) {
                                InfoChip("⭐ ${"%.1f".format(movie.voteAverage)}/10")
                                InfoChip("🗳️ ${movie.voteCount} ${stringResource(R.string.votes)}")
                                movie.runtime?.let { InfoChip("⏱️ ${it}${stringResource(R.string.minutes)}") }
                            }

                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

                            if (movie.genres.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
                                    items(movie.genres) { genre ->
                                        AssistChip(onClick = {}, label = { Text(genre) })
                                    }
                                }
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))
                            }

                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding_medium))) {
                                    movie.releaseDate?.let {
                                        DetailRow("📅 ${stringResource(R.string.release_date)}", it)
                                    }
                                    DetailRow("📊 ${stringResource(R.string.status)}", movie.status)
                                }
                            }

                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_large)))

                            Text(stringResource(R.string.synopsis), style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                            Text(movie.overview, style = MaterialTheme.typography.bodyMedium)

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

                            if (uiState.similarMovies.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.section_spacing)))
                                Text("🎭 ${stringResource(R.string.similar)}", style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.spacing_small)),
                                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
                                ) {
                                    items(uiState.similarMovies) { movie ->
                                        MovieCard(
                                            movie = movie,
                                            onClick = { onMovieClick(movie.id) },
                                            modifier = Modifier.width(dimensionResource(R.dimen.movie_card_width))
                                        )
                                    }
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

@Composable
fun InfoChip(text: String) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(text, modifier = Modifier.padding(
            horizontal = dimensionResource(R.dimen.spacing_small),
            vertical = dimensionResource(R.dimen.spacing_tiny)
        ),
            style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun CastCard(
    member: CastMember,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(dimensionResource(R.dimen.cast_image_size) + dimensionResource(R.dimen.spacing_xlarge))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (member.profilePath != null) {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w185${member.profilePath}",
                contentDescription = member.name,
                modifier = Modifier.size(dimensionResource(R.dimen.cast_image_size)).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.cast_image_size))
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Person,
                    contentDescription = null,
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size_medium)),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_tiny)))
        Text(member.name, style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold, maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Text(member.character, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
fun YoutubePlayer(videoKey: String, title: String) {
    val context = LocalContext.current
    
    Column(modifier = Modifier.padding(vertical = dimensionResource(R.dimen.spacing_small))) {
        Text(
            title,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.video_player_height))
                .clip(MaterialTheme.shapes.medium)
                .background(colorResource(R.color.video_background))
                .clickable {
                    val intent = android.content.Intent(
                        android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse("https://www.youtube.com/watch?v=$videoKey")
                    )
                    context.startActivity(intent)
                }
        ) {
            AsyncImage(
                model = "https://img.youtube.com/vi/$videoKey/hqdefault.jpg",
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.PlayCircle,
                    contentDescription = stringResource(R.string.back),
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size_xlarge)),
                    tint = colorResource(R.color.white)
                )
            }
        }
    }
}
