package com.tmdb.app.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.content.pm.PackageManager
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.tmdb.app.R
import com.tmdb.app.presentation.components.MovieDetailSkeleton
import com.tmdb.app.presentation.viewmodel.ActorDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActorDetailScreen(
    actorId: Int,
    onBack: () -> Unit,
    onMovieClick: (Int) -> Unit = {},
    onTVShowClick: (Int) -> Unit = {},
    viewModel: ActorDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberSaveable(
        key = "actor_detail_scroll_$actorId",
        saver = LazyListState.Saver
    ) {
        LazyListState(0, 0)
    }

    LaunchedEffect(actorId) { viewModel.loadActorDetail(actorId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.actor?.name ?: "", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when {
                uiState.isLoading -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        MovieDetailSkeleton()
                    }
                }
                uiState.actor != null -> {
                    val actor = uiState.actor!!
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                if (actor.profilePath != null) {
                                    AsyncImage(
                                        model = "https://image.tmdb.org/t/p/w300${actor.profilePath}",
                                        contentDescription = actor.name,
                                        modifier = Modifier
                                            .size(120.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(120.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Filled.Person,
                                            contentDescription = null,
                                            modifier = Modifier.size(60.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        actor.name,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    actor.birthday?.let {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            "📅 $it",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    actor.placeOfBirth?.let {
                                        Text(
                                            "📍 $it",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        if (actor.biography.isNotBlank()) {
                            item {
                                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    Text(
                                        "Biografía",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        actor.biography,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        if (actor.externalIds.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(24.dp))
                                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    Text(
                                        "Redes Sociales",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    SocialMediaRow(externalIds = actor.externalIds)
                                }
                            }
                        }

                        if (uiState.credits.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    "Filmografía",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                            items(
                                items = uiState.credits,
                                key = { "${it.id}_${it.mediaType}_${it.character ?: it.releaseDate ?: ""}" }
                            ) { credit ->
                                ActorCreditCard(
                                    credit = credit,
                                    onMovieClick = { if (credit.mediaType == "movie") onMovieClick(credit.id) },
                                    onTVShowClick = { if (credit.mediaType == "tv") onTVShowClick(credit.id) }
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
                uiState.error != null -> {
                    Text(
                        "Error: ${uiState.error}",
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

private fun openSocialMediaApp(
    context: android.content.Context,
    packageName: String?,
    deepLink: String,
    webUrl: String
) {
    try {
        if (packageName != null) {
            val pm = context.packageManager
            try {
                pm.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES)
                val intent = android.content.Intent(
                    android.content.Intent.ACTION_VIEW,
                    android.net.Uri.parse(deepLink)
                )
                intent.setPackage(packageName)
                context.startActivity(intent)
                return
            } catch (e: PackageManager.NameNotFoundException) {
            }
        }
        
        val intent = android.content.Intent(
            android.content.Intent.ACTION_VIEW,
            android.net.Uri.parse(webUrl)
        )
        context.startActivity(intent)
    } catch (e: Exception) {
        try {
            val intent = android.content.Intent(
                android.content.Intent.ACTION_VIEW,
                android.net.Uri.parse(webUrl)
            )
            context.startActivity(intent)
        } catch (ex: Exception) {
        }
    }
}

@Composable
fun SocialMediaRow(externalIds: Map<String, String?>) {
    val context = LocalContext.current
    
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        externalIds["facebook"]?.let { facebookId ->
            IconButton(
                onClick = {
                    openSocialMediaApp(
                        context = context,
                        packageName = "com.facebook.katana",
                        deepLink = "fb://page/$facebookId",
                        webUrl = "https://www.facebook.com/$facebookId"
                    )
                }
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.facebook),
                    contentDescription = "Facebook",
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        
        externalIds["instagram"]?.let { instagramId ->
            IconButton(
                onClick = {
                    openSocialMediaApp(
                        context = context,
                        packageName = "com.instagram.android",
                        deepLink = "instagram://user?username=$instagramId",
                        webUrl = "https://www.instagram.com/$instagramId"
                    )
                }
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.instagram),
                    contentDescription = "Instagram",
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        
        externalIds["twitter"]?.let { twitterId ->
            IconButton(
                onClick = {
                    openSocialMediaApp(
                        context = context,
                        packageName = "com.twitter.android",
                        deepLink = "twitter://user?screen_name=$twitterId",
                        webUrl = "https://twitter.com/$twitterId"
                    )
                }
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.twitter),
                    contentDescription = "Twitter",
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        
        externalIds["youtube"]?.let { youtubeId ->
            IconButton(
                onClick = {
                    val pm = context.packageManager
                    val youtubeWebUrl = if (youtubeId.startsWith("UC") || youtubeId.startsWith("HC")) {
                        "https://www.youtube.com/channel/$youtubeId"
                    } else {
                        "https://www.youtube.com/@$youtubeId"
                    }
                    
                    try {
                        pm.getPackageInfo("com.google.android.youtube", PackageManager.GET_ACTIVITIES)
                        val youtubeDeepLink = if (youtubeId.startsWith("UC") || youtubeId.startsWith("HC")) {
                            "vnd.youtube://channel/$youtubeId"
                        } else {
                            "vnd.youtube://user/$youtubeId"
                        }
                        val intent = android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse(youtubeDeepLink)
                        )
                        intent.setPackage("com.google.android.youtube")
                        context.startActivity(intent)
                    } catch (e: PackageManager.NameNotFoundException) {
                        val intent = android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse(youtubeWebUrl)
                        )
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        val intent = android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse(youtubeWebUrl)
                        )
                        context.startActivity(intent)
                    }
                }
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.youtube),
                    contentDescription = "YouTube",
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun ActorCreditCard(
    credit: com.tmdb.app.domain.model.ActorCredit,
    onMovieClick: () -> Unit,
    onTVShowClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = {
                if (credit.mediaType == "movie") onMovieClick() else onTVShowClick()
            })
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (credit.posterPath != null) {
                AsyncImage(
                    model = "https://image.tmdb.org/t/p/w154${credit.posterPath}",
                    contentDescription = credit.title,
                    modifier = Modifier
                        .size(60.dp, 90.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(60.dp, 90.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (credit.mediaType == "movie") Icons.Filled.Movie else Icons.Filled.Tv,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    credit.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                credit.character?.let {
                    Text(
                        "como $it",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                credit.releaseDate?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
