package com.tmdb.app.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.tmdb.app.domain.model.Movie
import com.tmdb.app.domain.model.TVShow
import com.tmdb.app.presentation.components.EmptyState
import com.tmdb.app.presentation.components.MovieCardSkeleton
import com.tmdb.app.presentation.viewmodel.HomeViewModel
import com.tmdb.app.presentation.viewmodel.MovieCategory
import com.tmdb.app.presentation.viewmodel.TVCategory
import com.tmdb.app.util.getMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onMovieClick: (Int) -> Unit,
    onTVShowClick: (Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    tvViewModel: com.tmdb.app.presentation.viewmodel.HomeTVViewModel = hiltViewModel()
) {
    var selectedContentTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedMovieCategory by rememberSaveable { mutableIntStateOf(0) }
    var selectedTVCategory by rememberSaveable { mutableIntStateOf(0) }
    val uiState by viewModel.uiState.collectAsState()
    val tvUiState by tvViewModel.uiState.collectAsState()
    val gridState = rememberLazyGridState()
    val tvGridState = rememberLazyGridState()
    
    var showRecommendationsMovies by remember { mutableStateOf(true) }
    var showRecommendationsTV by remember { mutableStateOf(true) }

    LaunchedEffect(selectedContentTab) {
        if (selectedContentTab == 0) {
            viewModel.loadRecommendations()
        } else {
            tvViewModel.loadRecommendations()
        }
    }

    LaunchedEffect(selectedContentTab, selectedMovieCategory) {
        if (selectedContentTab == 0) {
            val category = when (selectedMovieCategory) {
                0 -> MovieCategory.POPULAR
                1 -> MovieCategory.TOP_RATED
                2 -> MovieCategory.UPCOMING
                3 -> MovieCategory.TRENDING
                else -> MovieCategory.POPULAR
            }
            if (selectedMovieCategory != 0) {
                showRecommendationsMovies = false
            }
            viewModel.loadMovies(category)
            gridState.animateScrollToItem(0)
        }
    }

    LaunchedEffect(selectedContentTab, selectedTVCategory) {
        if (selectedContentTab == 1) {
            val category = when (selectedTVCategory) {
                0 -> TVCategory.POPULAR
                1 -> TVCategory.TOP_RATED
                2 -> TVCategory.ON_THE_AIR
                3 -> TVCategory.TRENDING
                else -> TVCategory.POPULAR
            }
            if (selectedTVCategory != 0) {
                showRecommendationsTV = false
            }
            tvViewModel.loadTVShows(category)
            tvGridState.animateScrollToItem(0)
        }
    }

    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= uiState.filteredMovies.size - 4
        }
    }
    val shouldLoadMoreTV by remember {
        derivedStateOf {
            val lastVisible = tvGridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= tvUiState.filteredTVShows.size - 4
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && selectedContentTab == 0) viewModel.loadNextPage()
    }
    LaunchedEffect(shouldLoadMoreTV) {
        if (shouldLoadMoreTV && selectedContentTab == 1) tvViewModel.loadNextPage()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (selectedContentTab == 0) "🎬 Películas" else "📺 Series", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex = selectedContentTab) {
                Tab(
                    selected = selectedContentTab == 0,
                    onClick = { selectedContentTab = 0 },
                    text = { Text("🎬 Películas") }
                )
                Tab(
                    selected = selectedContentTab == 1,
                    onClick = { selectedContentTab = 1 },
                    text = { Text("📺 Series") }
                )
            }
            
            ScrollableTabRow(
                selectedTabIndex = if (selectedContentTab == 0) selectedMovieCategory else selectedTVCategory,
                modifier = Modifier.fillMaxWidth()
            ) {
                val categories = if (selectedContentTab == 0) {
                    listOf("Actuales", "Más Votadas", "Próximas", "🔥 Tendencias")
                } else {
                    listOf("Actuales", "Más Votadas", "En Emisión", "🔥 Tendencias")
                }
                categories.forEachIndexed { index, category ->
                    Tab(
                        selected = (if (selectedContentTab == 0) selectedMovieCategory else selectedTVCategory) == index,
                        onClick = {
                            if (selectedContentTab == 0) {
                                selectedMovieCategory = index
                            } else {
                                selectedTVCategory = index
                            }
                        },
                        text = { Text(category) }
                    )
                }
            }
            
            val genres = if (selectedContentTab == 0) uiState.genres else tvUiState.genres
            val selectedGenreId = if (selectedContentTab == 0) uiState.selectedGenreId else tvUiState.selectedGenreId
            
            if (genres.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedGenreId == null,
                            onClick = {
                                if (selectedContentTab == 0) {
                                    viewModel.setSelectedGenre(null)
                                } else {
                                    tvViewModel.setSelectedGenre(null)
                                }
                            },
                            label = { Text("Todos") }
                        )
                    }
                    items(genres) { genre ->
                        FilterChip(
                            selected = selectedGenreId == genre.id,
                            onClick = {
                                if (selectedContentTab == 0) {
                                    viewModel.setSelectedGenre(genre.id)
                                } else {
                                    tvViewModel.setSelectedGenre(genre.id)
                                }
                            },
                            label = { Text(genre.name) }
                        )
                    }
                }
            }
            
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedContentTab) {
                    0 -> {
                        if (uiState.isLoading && uiState.movies.isEmpty()) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                contentPadding = PaddingValues(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(6) {
                                    MovieCardSkeleton()
                                }
                            }
                        } else {
                            if (uiState.filteredMovies.isEmpty() && !uiState.isLoading) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    EmptyState(
                                        message = "Lo sentimos, no se han encontrado películas",
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    state = gridState,
                                    contentPadding = PaddingValues(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (uiState.recommendedMovies.isNotEmpty() && !uiState.isLoadingRecommendations && uiState.selectedGenreId == null && showRecommendationsMovies && selectedMovieCategory == 0) {
                                        item(span = { GridItemSpan(2) }) {
                                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                                Text(
                                                    "Para ti",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                                                )
                                                LazyRow(
                                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    items(uiState.recommendedMovies.take(10)) { movie ->
                                                        MovieCard(
                                                            movie = movie,
                                                            onClick = { onMovieClick(movie.id) },
                                                            modifier = Modifier.width(140.dp)
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(16.dp))
                                            }
                                        }
                                    }
                                    items(uiState.filteredMovies) { movie ->
                                        MovieCard(movie = movie, onClick = { onMovieClick(movie.id) })
                                    }
                                    if (uiState.isLoading) {
                                        items(2) {
                                            MovieCardSkeleton()
                                        }
                                    }
                                    uiState.error?.let { error ->
                                        item(span = { GridItemSpan(2) }) {
                                            Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                                Text(
                                                    text = error.getMessage(),
                                                    color = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.align(Alignment.Center)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        if (tvUiState.isLoading && tvUiState.tvShows.isEmpty()) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                contentPadding = PaddingValues(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(6) {
                                    MovieCardSkeleton()
                                }
                            }
                        } else {
                            if (tvUiState.filteredTVShows.isEmpty() && !tvUiState.isLoading) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    EmptyState(
                                        message = "Lo sentimos, no se han encontrado series",
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    state = tvGridState,
                                    contentPadding = PaddingValues(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (tvUiState.recommendedTVShows.isNotEmpty() && !tvUiState.isLoadingRecommendations && tvUiState.selectedGenreId == null && showRecommendationsTV && selectedTVCategory == 0) {
                                        item(span = { GridItemSpan(2) }) {
                                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                                Text(
                                                    "Para ti",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                                                )
                                                LazyRow(
                                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    items(tvUiState.recommendedTVShows.take(10)) { tvShow ->
                                                        TVShowCard(
                                                            tvShow = tvShow,
                                                            onClick = { onTVShowClick(tvShow.id) },
                                                            modifier = Modifier.width(140.dp)
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(16.dp))
                                            }
                                        }
                                    }
                                    items(tvUiState.filteredTVShows) { tvShow ->
                                        TVShowCard(tvShow = tvShow, onClick = { onTVShowClick(tvShow.id) })
                                    }
                                    if (tvUiState.isLoading) {
                                        items(2) {
                                            MovieCardSkeleton()
                                        }
                                    }
                                    tvUiState.error?.let { error ->
                                        item(span = { GridItemSpan(2) }) {
                                            Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                                Text(
                                                    text = error.getMessage(),
                                                    color = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.align(Alignment.Center)
                                                )
                                            }
                                        }
                                    }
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
fun MovieCard(movie: Movie, onClick: () -> Unit, modifier: Modifier = Modifier.fillMaxWidth()) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w500${movie.posterPath}",
                contentDescription = movie.title,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
                    .clip(MaterialTheme.shapes.medium)
            )
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.heightIn(min = 40.dp),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⭐", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = " ${"%.1f".format(movie.voteAverage)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun TVShowCard(tvShow: TVShow, onClick: () -> Unit, modifier: Modifier = Modifier.fillMaxWidth()) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w500${tvShow.posterPath}",
                contentDescription = tvShow.name,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
                    .clip(MaterialTheme.shapes.medium)
            )
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = tvShow.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.heightIn(min = 40.dp),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⭐", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = " ${"%.1f".format(tvShow.voteAverage)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
