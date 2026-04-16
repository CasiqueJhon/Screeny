package com.tmdb.app.data.repository

import com.google.gson.Gson
import com.tmdb.app.data.local.AppDatabase
import com.tmdb.app.data.local.FavoriteEntity
import com.tmdb.app.data.local.MovieCacheEntity
import com.tmdb.app.data.local.RatingEntity
import com.tmdb.app.data.remote.TMDBApi
import com.tmdb.app.data.remote.dto.RatingRequest
import com.tmdb.app.data.repository.GuestSessionRepository
import com.tmdb.app.domain.model.*
import com.tmdb.app.util.Constants
import com.tmdb.app.util.NetworkMonitor
import com.tmdb.app.util.sortByPopularity
import com.tmdb.app.util.sortByRating
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MovieRepository @Inject constructor(
    private val api: TMDBApi,
    private val db: AppDatabase,
    private val networkMonitor: NetworkMonitor,
    private val gson: Gson,
    private val authRepository: AuthRepository,
    private val guestSessionRepository: GuestSessionRepository
) {
    private val dao = db.favoriteDao()
    private val cacheDao = db.movieCacheDao()
    private val ratingDao = db.ratingDao()

    suspend fun getPopularMovies(page: Int = 1, genreId: Int? = null): List<Movie> {
        val cacheKey = "popular_movies_${page}_${genreId ?: "all"}"
        val isConnected = networkMonitor.isConnected.first()
        
        return try {
            if (isConnected) {
                val movies = api.getPopularMovies(page).results
                    .sortByPopularity { it.popularity }
                    .map { it.toMovie() }
                
                val cacheEntity = MovieCacheEntity(
                    cacheKey = cacheKey,
                    data = gson.toJson(movies),
                    timestamp = System.currentTimeMillis(),
                    category = "popular",
                    genreId = genreId,
                    type = "movie"
                )
                cacheDao.insertCache(cacheEntity)
                movies
            } else {
                val cached = cacheDao.getCachedData("popular", genreId, "movie").first()
                if (cached != null && System.currentTimeMillis() - cached.timestamp < Constants.CACHE_EXPIRATION_TIME_MS) {
                    gson.fromJson(cached.data, Array<Movie>::class.java).toList()
                } else {
                    emptyList()
                }
            }
        } catch (e: Exception) {
            val cached = cacheDao.getCachedData("popular", genreId, "movie").first()
            if (cached != null && System.currentTimeMillis() - cached.timestamp < Constants.CACHE_EXPIRATION_TIME_MS) {
                gson.fromJson(cached.data, Array<Movie>::class.java).toList()
            } else {
                throw e
            }
        }
    }

    suspend fun getTopRatedMovies(page: Int = 1): List<Movie> =
        api.getTopRatedMovies(page).results
            .sortByRating { it.voteAverage }
            .map { it.toMovie() }

    suspend fun getUpcomingMovies(page: Int = 1): List<Movie> =
        api.getUpcomingMovies(page).results
            .sortByPopularity { it.popularity }
            .map { it.toMovie() }

    suspend fun getTrendingMovies(timeWindow: String = "day", page: Int = 1): List<Movie> =
        api.getTrendingMovies(timeWindow, page).results
            .sortByPopularity { it.popularity }
            .map { it.toMovie() }

    suspend fun searchMovies(query: String, page: Int = 1): List<Movie> =
        api.searchMovies(query, page).results
            .sortByRating { it.voteAverage }
            .map { it.toMovie() }

    suspend fun getMovieDetail(movieId: Int): MovieDetail =
        api.getMovieDetail(movieId).toMovieDetail()

    suspend fun getMovieCredits(movieId: Int): List<CastMember> =
        api.getMovieCredits(movieId).cast.take(Constants.MAX_CAST_MEMBERS).map { it.toCastMember() }

    suspend fun getMovieVideos(movieId: Int): List<Video> =
        api.getMovieVideos(movieId).results
            .filter { it.site == "YouTube" }
            .map { it.toVideo() }

    suspend fun getSimilarMovies(movieId: Int): List<Movie> =
        api.getSimilarMovies(movieId).results
            .take(5)
            .map { it.toMovie() }

    suspend fun getAccountDetails(): UserAccount =
        api.getAccountDetails().toUserAccount()

    fun getAllFavorites(userId: Long?): Flow<List<Movie>> {
        val currentUserId = userId ?: authRepository.getCurrentUserId() ?: return kotlinx.coroutines.flow.flowOf(emptyList())
        return dao.getAllFavoriteMovies(currentUserId).map { list -> list.map { it.toMovie() } }
    }

    fun isFavorite(movieId: Int, userId: Long?): Flow<Boolean> {
        val currentUserId = userId ?: authRepository.getCurrentUserId() ?: return kotlinx.coroutines.flow.flowOf(false)
        return dao.getFavoriteById(currentUserId, movieId, "movie").map { it != null }
    }

    suspend fun addFavorite(movie: Movie, userId: Long?) {
        val currentUserId = userId ?: authRepository.getCurrentUserId() ?: return
        dao.insertFavorite(movie.toFavoriteEntity(currentUserId))
    }

    suspend fun removeFavorite(movieId: Int, userId: Long?) {
        val currentUserId = userId ?: authRepository.getCurrentUserId() ?: return
        dao.deleteFavoriteById(currentUserId, movieId, "movie")
    }

    suspend fun getPopularTVShows(page: Int = 1): List<TVShow> =
        api.getPopularTVShows(page).results
            .sortByPopularity { it.popularity }
            .map { it.toTVShow() }

    suspend fun getTopRatedTVShows(page: Int = 1): List<TVShow> =
        api.getTopRatedTVShows(page).results
            .sortByRating { it.voteAverage }
            .map { it.toTVShow() }

    suspend fun getOnTheAirTVShows(page: Int = 1): List<TVShow> =
        api.getOnTheAirTVShows(page).results
            .sortByPopularity { it.popularity }
            .map { it.toTVShow() }

    suspend fun getTrendingTVShows(timeWindow: String = "day", page: Int = 1): List<TVShow> =
        api.getTrendingTVShows(timeWindow, page).results
            .sortByPopularity { it.popularity }
            .map { it.toTVShow() }

    suspend fun searchTVShows(query: String, page: Int = 1): List<TVShow> =
        api.searchTVShows(query, page).results
            .sortByRating { it.voteAverage }
            .map { it.toTVShow() }

    suspend fun getTVShowDetail(tvId: Int): TVShowDetail =
        api.getTVShowDetail(tvId).toTVShowDetail()

    suspend fun getTVShowCredits(tvId: Int): List<CastMember> =
        api.getTVShowCredits(tvId).cast.take(Constants.MAX_CAST_MEMBERS).map { it.toCastMember() }

    suspend fun getTVShowVideos(tvId: Int): List<Video> =
        api.getTVShowVideos(tvId).results
            .filter { it.site == "YouTube" }
            .map { it.toVideo() }

    fun getAllFavoriteTVShows(userId: Long?): Flow<List<TVShow>> {
        val currentUserId = userId ?: authRepository.getCurrentUserId() ?: return kotlinx.coroutines.flow.flowOf(emptyList())
        return dao.getAllFavoriteTVShows(currentUserId).map { list -> list.map { it.toTVShow() } }
    }

    fun isTVShowFavorite(tvId: Int, userId: Long?): Flow<Boolean> {
        val currentUserId = userId ?: authRepository.getCurrentUserId() ?: return kotlinx.coroutines.flow.flowOf(false)
        return dao.getFavoriteById(currentUserId, tvId, "tv").map { it != null }
    }

    suspend fun addFavoriteTVShow(tvShow: TVShow, userId: Long?) {
        val currentUserId = userId ?: authRepository.getCurrentUserId() ?: return
        dao.insertFavorite(tvShow.toFavoriteEntity(currentUserId))
    }

    suspend fun removeFavoriteTVShow(tvId: Int, userId: Long?) {
        val currentUserId = userId ?: authRepository.getCurrentUserId() ?: return
        dao.deleteFavoriteById(currentUserId, tvId, "tv")
    }

    suspend fun getMovieGenres(): List<Genre> =
        api.getMovieGenres().genres.map { it.toGenre() }

    suspend fun getTVGenres(): List<Genre> =
        api.getTVGenres().genres.map { it.toGenre() }

    suspend fun getPersonDetail(personId: Int): ActorDetail =
        api.getPersonDetail(personId).toActorDetail()

    suspend fun getPersonExternalIds(personId: Int): Map<String, String?> {
        return try {
            val externalIds = api.getPersonExternalIds(personId)
            mapOf(
                "facebook" to externalIds.facebookId,
                "instagram" to externalIds.instagramId,
                "twitter" to externalIds.twitterId,
                "tiktok" to externalIds.tiktokId,
                "youtube" to externalIds.youtubeId
            ).filterValues { it != null }
        } catch (e: Exception) {
            emptyMap()
        }
    }

    suspend fun getPersonCombinedCredits(personId: Int): List<ActorCredit> =
        api.getPersonCombinedCredits(personId).cast.map { it.toActorCredit() }

    fun getUserRating(movieId: Int, userId: Long?): Flow<Double?> {
        val currentUserId = userId ?: authRepository.getCurrentUserId() ?: return kotlinx.coroutines.flow.flowOf(null)
        return ratingDao.getRating(currentUserId, movieId, "movie").map { it?.rating }
    }

    fun getUserTVShowRating(tvId: Int, userId: Long?): Flow<Double?> {
        val currentUserId = userId ?: authRepository.getCurrentUserId() ?: return kotlinx.coroutines.flow.flowOf(null)
        return ratingDao.getRating(currentUserId, tvId, "tv").map { it?.rating }
    }

    suspend fun rateMovie(movieId: Int, rating: Double, userId: Long?) {
        val currentUserId = userId ?: authRepository.getCurrentUserId() ?: return
        
        val ratingEntity = RatingEntity(
            userId = currentUserId,
            mediaId = movieId,
            mediaType = "movie",
            rating = rating
        )
        ratingDao.insertRating(ratingEntity)

        val guestSessionId = guestSessionRepository.getOrCreateGuestSession()
        if (guestSessionId != null) {
            try {
                api.rateMovie(movieId, guestSessionId, null, RatingRequest(rating))
            } catch (e: Exception) {
            }
        }
    }

    suspend fun deleteMovieRating(movieId: Int, userId: Long?) {
        val currentUserId = userId ?: authRepository.getCurrentUserId() ?: return
        ratingDao.deleteRating(currentUserId, movieId, "movie")

        val guestSessionId = guestSessionRepository.getOrCreateGuestSession()
        if (guestSessionId != null) {
            try {
                api.deleteMovieRating(movieId, guestSessionId, null)
            } catch (e: Exception) {
            }
        }
    }

    suspend fun rateTVShow(tvId: Int, rating: Double, userId: Long?) {
        val currentUserId = userId ?: authRepository.getCurrentUserId() ?: return
        
        val ratingEntity = RatingEntity(
            userId = currentUserId,
            mediaId = tvId,
            mediaType = "tv",
            rating = rating
        )
        ratingDao.insertRating(ratingEntity)

        val guestSessionId = guestSessionRepository.getOrCreateGuestSession()
        if (guestSessionId != null) {
            try {
                api.rateTVShow(tvId, guestSessionId, null, RatingRequest(rating))
            } catch (e: Exception) {
            }
        }
    }

    suspend fun deleteTVShowRating(tvId: Int, userId: Long?) {
        val currentUserId = userId ?: authRepository.getCurrentUserId() ?: return
        ratingDao.deleteRating(currentUserId, tvId, "tv")

        val guestSessionId = guestSessionRepository.getOrCreateGuestSession()
        if (guestSessionId != null) {
            try {
                api.deleteTVShowRating(tvId, guestSessionId, null)
            } catch (e: Exception) {
            }
        }
    }

    suspend fun syncRatingsFromTMDB(userId: Long?) {
        val currentUserId = userId ?: authRepository.getCurrentUserId() ?: return
        val guestSessionId = guestSessionRepository.getOrCreateGuestSession() ?: return

        try {
            var page = 1
            do {
                val ratedMovies = api.getRatedMovies(guestSessionId, page)
                ratedMovies.results.forEach { ratedMovie ->
                    val ratingEntity = RatingEntity(
                        userId = currentUserId,
                        mediaId = ratedMovie.id,
                        mediaType = "movie",
                        rating = ratedMovie.rating
                    )
                    ratingDao.insertRating(ratingEntity)
                }
                page++
            } while (page <= ratedMovies.totalPages)

            page = 1
            do {
                val ratedTVShows = api.getRatedTVShows(guestSessionId, page)
                ratedTVShows.results.forEach { ratedTVShow ->
                    val ratingEntity = RatingEntity(
                        userId = currentUserId,
                        mediaId = ratedTVShow.id,
                        mediaType = "tv",
                        rating = ratedTVShow.rating
                    )
                    ratingDao.insertRating(ratingEntity)
                }
                page++
            } while (page <= ratedTVShows.totalPages)
        } catch (e: Exception) {
        }
    }

    suspend fun getMovieReviews(movieId: Int, page: Int = 1): List<Review> {
        return try {
            api.getMovieReviews(movieId, page).results.map { it.toReview() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getTVShowReviews(tvId: Int, page: Int = 1): List<Review> {
        return try {
            api.getTVShowReviews(tvId, page).results.map { it.toReview() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getMovieWatchProviders(movieId: Int, countryCode: String = "ES"): WatchProviders? {
        return try {
            val response = api.getMovieWatchProviders(movieId)
            val countryData = response.results[countryCode] ?: response.results["US"] ?: return null
            
            WatchProviders(
                streaming = countryData.flatrate?.map { it.toWatchProvider() } ?: emptyList(),
                rent = countryData.rent?.map { it.toWatchProvider() } ?: emptyList(),
                buy = countryData.buy?.map { it.toWatchProvider() } ?: emptyList(),
                link = countryData.link
            )
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getTVShowWatchProviders(tvId: Int, countryCode: String = "ES"): WatchProviders? {
        return try {
            val response = api.getTVShowWatchProviders(tvId)
            val countryData = response.results[countryCode] ?: response.results["US"] ?: return null
            
            WatchProviders(
                streaming = countryData.flatrate?.map { it.toWatchProvider() } ?: emptyList(),
                rent = countryData.rent?.map { it.toWatchProvider() } ?: emptyList(),
                buy = countryData.buy?.map { it.toWatchProvider() } ?: emptyList(),
                link = countryData.link
            )
        } catch (e: Exception) {
            null
        }
    }
    
    suspend fun getRecommendedMovies(favoriteGenreIds: List<Int>): List<Movie> {
        if (favoriteGenreIds.isEmpty()) return emptyList()
        
        val allMovies = mutableListOf<Movie>()
        val randomPageStart = (1..5).random()
        val categoryOrder = listOf(0, 1, 2).shuffled()
        
        categoryOrder.forEachIndexed { index, categoryIndex ->
            val page = randomPageStart + index
            try {
                val movies = when (categoryIndex) {
                    0 -> api.getPopularMovies(page).results.map { it.toMovie() }
                    1 -> api.getTopRatedMovies(page).results.map { it.toMovie() }
                    else -> api.getUpcomingMovies(page).results.map { it.toMovie() }
                }
                allMovies.addAll(movies)
            } catch (e: Exception) {
            }
        }
        
        return allMovies
            .filter { movie -> movie.genreIds.any { it in favoriteGenreIds } }
            .shuffled()
            .sortByRating { it.voteAverage }
            .take(20)
    }
    
    suspend fun getRecommendedTVShows(favoriteGenreIds: List<Int>): List<TVShow> {
        if (favoriteGenreIds.isEmpty()) return emptyList()
        
        val allTVShows = mutableListOf<TVShow>()
        val randomPageStart = (1..5).random()
        val categoryOrder = listOf(0, 1, 2).shuffled()
        
        categoryOrder.forEachIndexed { index, categoryIndex ->
            val page = randomPageStart + index
            try {
                val tvShows = when (categoryIndex) {
                    0 -> api.getPopularTVShows(page).results.map { it.toTVShow() }
                    1 -> api.getTopRatedTVShows(page).results.map { it.toTVShow() }
                    else -> api.getOnTheAirTVShows(page).results.map { it.toTVShow() }
                }
                allTVShows.addAll(tvShows)
            } catch (e: Exception) {
            }
        }
        
        return allTVShows
            .filter { tvShow -> tvShow.genreIds.any { it in favoriteGenreIds } }
            .shuffled()
            .sortByRating { it.voteAverage }
            .take(20)
    }
}

private fun com.tmdb.app.data.remote.dto.MovieDto.toMovie() = Movie(
    id = id, title = title, overview = overview,
    posterPath = posterPath, backdropPath = backdropPath,
    voteAverage = voteAverage, voteCount = voteCount, releaseDate = releaseDate,
    genreIds = genreIds
)

private fun com.tmdb.app.data.remote.dto.MovieDetailResponse.toMovieDetail() = MovieDetail(
    id = id, title = title, overview = overview,
    posterPath = posterPath, backdropPath = backdropPath,
    voteAverage = voteAverage, voteCount = voteCount, releaseDate = releaseDate,
    runtime = runtime, genres = genres.map { it.name }, status = status, tagline = tagline
)

private fun com.tmdb.app.data.remote.dto.CastDto.toCastMember() = CastMember(
    id = id, name = name, character = character, profilePath = profilePath
)

private fun com.tmdb.app.data.remote.dto.VideoDto.toVideo() = Video(
    id = id, key = key, name = name, site = site, type = type
)

private fun com.tmdb.app.data.remote.dto.AccountResponse.toUserAccount() = UserAccount(
    id = id, name = name, username = username,
    avatarPath = avatar?.tmdb?.avatarPath
)

private fun FavoriteEntity.toMovie() = Movie(
    id = id, title = title, overview = overview,
    posterPath = posterPath, backdropPath = backdropPath,
    voteAverage = voteAverage, voteCount = voteCount, releaseDate = releaseDate,
    genreIds = emptyList()
)

private fun Movie.toFavoriteEntity(userId: Long) = FavoriteEntity(
    userId = userId,
    id = id, title = title, overview = overview,
    posterPath = posterPath, backdropPath = backdropPath,
    voteAverage = voteAverage, voteCount = voteCount, releaseDate = releaseDate, type = "movie"
)

private fun com.tmdb.app.data.remote.dto.TVShowDto.toTVShow() = TVShow(
    id = id, name = name, overview = overview,
    posterPath = posterPath, backdropPath = backdropPath,
    voteAverage = voteAverage, voteCount = voteCount, firstAirDate = firstAirDate,
    popularity = popularity, genreIds = genreIds
)

private fun com.tmdb.app.data.remote.dto.TVShowDetailResponse.toTVShowDetail() = TVShowDetail(
    id = id, name = name, overview = overview,
    posterPath = posterPath, backdropPath = backdropPath,
    voteAverage = voteAverage, voteCount = voteCount, firstAirDate = firstAirDate,
    numberOfSeasons = numberOfSeasons, numberOfEpisodes = numberOfEpisodes,
    genres = genres.map { it.name }, status = status, tagline = tagline
)

private fun FavoriteEntity.toTVShow() = TVShow(
    id = id, name = title, overview = overview,
    posterPath = posterPath, backdropPath = backdropPath,
    voteAverage = voteAverage, voteCount = voteCount, firstAirDate = releaseDate,
    popularity = 0.0, genreIds = emptyList()
)

private fun TVShow.toFavoriteEntity(userId: Long) = FavoriteEntity(
    userId = userId,
    id = id, title = name, overview = overview,
    posterPath = posterPath, backdropPath = backdropPath,
    voteAverage = voteAverage, voteCount = voteCount, releaseDate = firstAirDate, type = "tv"
)

private fun com.tmdb.app.data.remote.dto.GenreDto.toGenre() = Genre(
    id = id, name = name
)

private fun com.tmdb.app.data.remote.dto.PersonDetailResponse.toActorDetail() = ActorDetail(
    id = id, name = name, biography = biography,
    profilePath = profilePath, birthday = birthday,
    placeOfBirth = placeOfBirth, popularity = popularity
)

private fun com.tmdb.app.data.remote.dto.CombinedCreditDto.toActorCredit() = ActorCredit(
    id = id,
    title = title ?: name ?: "",
    character = character,
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate ?: firstAirDate,
    mediaType = mediaType
)

private fun com.tmdb.app.data.remote.dto.ReviewDto.toReview() = Review(
    id = id,
    author = author,
    authorName = authorDetails.name,
    authorUsername = authorDetails.username,
    authorAvatarPath = authorDetails.avatarPath,
    authorRating = authorDetails.rating,
    content = content,
    createdAt = createdAt,
    updatedAt = updatedAt,
    url = url
)

private fun com.tmdb.app.data.remote.dto.WatchProviderDto.toWatchProvider() = WatchProvider(
    id = providerId,
    name = providerName,
    logoPath = logoPath,
    displayPriority = displayPriority
)
