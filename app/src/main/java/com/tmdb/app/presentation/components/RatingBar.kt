package com.tmdb.app.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.tmdb.app.R

@Composable
fun RatingBar(
    currentRating: Double?,
    onRatingSelected: (Double) -> Unit,
    onRatingDeleted: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.rating_bar_spacing))
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.rating_bar_spacing))
        ) {
            for (i in 1..5) {
                val starValue = i * 2.0
                val isFilled = currentRating != null && starValue <= currentRating
                
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "${starValue.toInt()} ${stringResource(R.string.stars)}",
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.star_size))
                        .clickable(enabled = enabled) {
                            if (currentRating == starValue) {
                                onRatingDeleted()
                            } else {
                                onRatingSelected(starValue)
                            }
                        },
                    tint = if (isFilled) colorResource(R.color.star_filled) else colorResource(R.color.star_empty)
                )
            }
        }
        
        if (currentRating != null) {
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.rating_text_spacing)))
            Text(
                text = stringResource(R.string.your_vote, currentRating.toInt()),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
