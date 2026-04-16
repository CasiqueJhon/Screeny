package com.tmdb.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [FavoriteEntity::class, UserEntity::class, MovieCacheEntity::class, RatingEntity::class], version = 6, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun userDao(): UserDao
    abstract fun movieCacheDao(): MovieCacheDao
    abstract fun ratingDao(): RatingDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE favorites ADD COLUMN type TEXT NOT NULL DEFAULT 'movie'")
            }
        }
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        email TEXT NOT NULL,
                        name TEXT NOT NULL,
                        passwordHash TEXT NOT NULL,
                        favoriteGenres TEXT NOT NULL
                    )
                """.trimIndent())
            }
        }
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS movie_cache (
                        cacheKey TEXT PRIMARY KEY NOT NULL,
                        data TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        category TEXT NOT NULL,
                        genreId INTEGER,
                        type TEXT NOT NULL
                    )
                """.trimIndent())
            }
        }
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE favorites_new (userId INTEGER NOT NULL, id INTEGER NOT NULL, title TEXT NOT NULL, overview TEXT NOT NULL, posterPath TEXT, backdropPath TEXT, voteAverage REAL NOT NULL, voteCount INTEGER NOT NULL, releaseDate TEXT, type TEXT NOT NULL, PRIMARY KEY(userId, id, type))")
                database.execSQL("INSERT INTO favorites_new (userId, id, title, overview, posterPath, backdropPath, voteAverage, voteCount, releaseDate, type) SELECT 0, id, title, overview, posterPath, backdropPath, voteAverage, voteCount, releaseDate, type FROM favorites")
                database.execSQL("DROP TABLE favorites")
                database.execSQL("ALTER TABLE favorites_new RENAME TO favorites")
            }
        }
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS ratings (
                        userId INTEGER NOT NULL,
                        mediaId INTEGER NOT NULL,
                        mediaType TEXT NOT NULL,
                        rating REAL NOT NULL,
                        timestamp INTEGER NOT NULL,
                        PRIMARY KEY(userId, mediaId, mediaType)
                    )
                """.trimIndent())
            }
        }
    }
}
