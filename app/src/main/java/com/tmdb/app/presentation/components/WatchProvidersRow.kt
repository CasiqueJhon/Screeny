package com.tmdb.app.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.tmdb.app.R
import com.tmdb.app.domain.model.WatchProvider
import com.tmdb.app.domain.model.WatchProviders

@Composable
fun WatchProvidersRow(
    watchProviders: WatchProviders?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (watchProviders == null) {
            WatchProvidersEmptyState()
            return
        }
        
        val hasAnyProvider = watchProviders.streaming.isNotEmpty() || 
                             watchProviders.rent.isNotEmpty() || 
                             watchProviders.buy.isNotEmpty()
        
        if (!hasAnyProvider) {
            WatchProvidersEmptyState()
            return
        }
        if (watchProviders.streaming.isNotEmpty()) {
            Text(
                text = stringResource(R.string.streaming),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_small))
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.spacing_tiny))
            ) {
                items(watchProviders.streaming.sortedBy { it.displayPriority }) { provider ->
                    WatchProviderItem(provider = provider)
                }
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))
        }
        
        if (watchProviders.rent.isNotEmpty()) {
            Text(
                text = stringResource(R.string.rent),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_small))
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.spacing_tiny))
            ) {
                items(watchProviders.rent.sortedBy { it.displayPriority }) { provider ->
                    WatchProviderItem(provider = provider)
                }
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))
        }
        
        if (watchProviders.buy.isNotEmpty()) {
            Text(
                text = stringResource(R.string.buy),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_small))
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.spacing_tiny))
            ) {
                items(watchProviders.buy.sortedBy { it.displayPriority }) { provider ->
                    WatchProviderItem(provider = provider)
                }
            }
        }
    }
}

@Composable
private fun WatchProviderItem(
    provider: WatchProvider,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(dimensionResource(R.dimen.provider_card_size))
            .height(dimensionResource(R.dimen.provider_card_size)),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(dimensionResource(R.dimen.spacing_small))
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (provider.logoPath != null) {
                AsyncImage(
                    model = "https://image.tmdb.org/t/p/w154${provider.logoPath}",
                    contentDescription = provider.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(R.dimen.provider_card_padding)),
                    contentScale = ContentScale.Fit
                )
            } else {
                Text(
                    text = provider.name,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun WatchProvidersEmptyState() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.provider_empty_padding)),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.provider_empty_spacing)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Movie,
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.provider_empty_icon_size)),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
            Text(
                text = stringResource(R.string.available_in_cinemas),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Start
            )
        }
    }
}
