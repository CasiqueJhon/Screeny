package com.tmdb.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieCacheDao {
    @Query("SELECT * FROM movie_cache WHERE category = :category AND (genreId = :genreId OR (:genreId IS NULL AND genreId IS NULL)) AND type = :type ORDER BY timestamp DESC LIMIT 1")
    fun getCachedData(category: String, genreId: Int?, type: String): Flow<MovieCacheEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCache(cache: MovieCacheEntity)
    
    @Query("DELETE FROM movie_cache WHERE timestamp < :expirationTime")
    suspend fun clearExpiredCache(expirationTime: Long)
    
    @Query("DELETE FROM movie_cache WHERE category = :category AND type = :type")
    suspend fun clearCacheByCategory(category: String, type: String)
}
