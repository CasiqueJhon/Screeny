package com.tmdb.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RatingDao {
    @Query("SELECT * FROM ratings WHERE userId = :userId AND mediaId = :mediaId AND mediaType = :mediaType")
    fun getRating(userId: Long, mediaId: Int, mediaType: String): Flow<RatingEntity?>

    @Query("SELECT * FROM ratings WHERE userId = :userId AND mediaType = :mediaType")
    fun getAllRatings(userId: Long, mediaType: String): Flow<List<RatingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRating(rating: RatingEntity)

    @Query("DELETE FROM ratings WHERE userId = :userId AND mediaId = :mediaId AND mediaType = :mediaType")
    suspend fun deleteRating(userId: Long, mediaId: Int, mediaType: String)
}
