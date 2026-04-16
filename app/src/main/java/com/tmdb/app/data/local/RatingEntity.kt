package com.tmdb.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "ratings",
    primaryKeys = ["userId", "mediaId", "mediaType"]
)
data class RatingEntity(
    val userId: Long,
    val mediaId: Int,
    val mediaType: String,
    val rating: Double,
    val timestamp: Long = System.currentTimeMillis()
)
