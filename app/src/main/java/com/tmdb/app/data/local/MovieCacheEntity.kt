package com.tmdb.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movie_cache")
data class MovieCacheEntity(
    @PrimaryKey val cacheKey: String,
    val data: String,
    val timestamp: Long,
    val category: String,
    val genreId: Int? = null,
    val type: String
)
