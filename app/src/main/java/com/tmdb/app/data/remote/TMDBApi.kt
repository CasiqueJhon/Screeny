package com.tmdb.app.data.remote

import com.tmdb.app.data.remote.dto.*
import retrofit2.http.*

interface TMDBApi {

    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "es-ES"
    ): MovieListResponse

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "es-ES"
    ): MovieListResponse

    @GET("movie/upcoming")
    suspend fun getUpcomingMovies(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "es-ES"
    ): MovieListResponse

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("language") language: String = "es-ES"
    ): MovieListResponse

    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = "es-ES"
    ): MovieDetailResponse

    @GET("movie/{movie_id}/credits")
    suspend fun getMovieCredits(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = "es-ES"
    ): CreditsResponse

    @GET("movie/{movie_id}/videos")
    suspend fun getMovieVideos(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = "es-ES"
    ): VideosResponse

    @GET("movie/{movie_id}/similar")
    suspend fun getSimilarMovies(
        @Path("movie_id") movieId: Int,
        @Query("page") page: Int = 1,
        @Query("language") language: String = "es-ES"
    ): MovieListResponse

    @GET("account/{account_id}")
    suspend fun getAccountDetails(
        @Path("account_id") accountId: String = "me"
    ): AccountResponse

    @GET("tv/popular")
    suspend fun getPopularTVShows(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "es-ES"
    ): TVShowListResponse

    @GET("tv/top_rated")
    suspend fun getTopRatedTVShows(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "es-ES"
    ): TVShowListResponse

    @GET("tv/on_the_air")
    suspend fun getOnTheAirTVShows(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "es-ES"
    ): TVShowListResponse

    @GET("search/tv")
    suspend fun searchTVShows(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("language") language: String = "es-ES"
    ): TVShowListResponse

    @GET("tv/{tv_id}")
    suspend fun getTVShowDetail(
        @Path("tv_id") tvId: Int,
        @Query("language") language: String = "es-ES"
    ): TVShowDetailResponse

    @GET("tv/{tv_id}/credits")
    suspend fun getTVShowCredits(
        @Path("tv_id") tvId: Int,
        @Query("language") language: String = "es-ES"
    ): CreditsResponse

    @GET("tv/{tv_id}/videos")
    suspend fun getTVShowVideos(
        @Path("tv_id") tvId: Int,
        @Query("language") language: String = "es-ES"
    ): VideosResponse

    @GET("genre/movie/list")
    suspend fun getMovieGenres(
        @Query("language") language: String = "es-ES"
    ): GenresResponse

    @GET("genre/tv/list")
    suspend fun getTVGenres(
        @Query("language") language: String = "es-ES"
    ): GenresResponse

    @GET("person/{person_id}")
    suspend fun getPersonDetail(
        @Path("person_id") personId: Int,
        @Query("language") language: String = "es-ES"
    ): PersonDetailResponse

    @GET("person/{person_id}/combined_credits")
    suspend fun getPersonCombinedCredits(
        @Path("person_id") personId: Int,
        @Query("language") language: String = "es-ES"
    ): CombinedCreditsResponse

    @GET("person/{person_id}/external_ids")
    suspend fun getPersonExternalIds(
        @Path("person_id") personId: Int
    ): ExternalIdsResponse

    @GET("trending/movie/{time_window}")
    suspend fun getTrendingMovies(
        @Path("time_window") timeWindow: String = "day",
        @Query("page") page: Int = 1,
        @Query("language") language: String = "es-ES"
    ): MovieListResponse

    @GET("trending/tv/{time_window}")
    suspend fun getTrendingTVShows(
        @Path("time_window") timeWindow: String = "day",
        @Query("page") page: Int = 1,
        @Query("language") language: String = "es-ES"
    ): TVShowListResponse

    @POST("authentication/guest_session/new")
    suspend fun createGuestSession(): GuestSessionResponse

    @POST("movie/{movie_id}/rating")
    suspend fun rateMovie(
        @Path("movie_id") movieId: Int,
        @Query("guest_session_id") guestSessionId: String? = null,
        @Query("session_id") sessionId: String? = null,
        @Body rating: RatingRequest
    ): retrofit2.Response<Unit>

    @DELETE("movie/{movie_id}/rating")
    suspend fun deleteMovieRating(
        @Path("movie_id") movieId: Int,
        @Query("guest_session_id") guestSessionId: String? = null,
        @Query("session_id") sessionId: String? = null
    ): retrofit2.Response<Unit>

    @POST("tv/{tv_id}/rating")
    suspend fun rateTVShow(
        @Path("tv_id") tvId: Int,
        @Query("guest_session_id") guestSessionId: String? = null,
        @Query("session_id") sessionId: String? = null,
        @Body rating: RatingRequest
    ): retrofit2.Response<Unit>

    @DELETE("tv/{tv_id}/rating")
    suspend fun deleteTVShowRating(
        @Path("tv_id") tvId: Int,
        @Query("guest_session_id") guestSessionId: String? = null,
        @Query("session_id") sessionId: String? = null
    ): retrofit2.Response<Unit>

    @GET("guest_session/{guest_session_id}/rated/movies")
    suspend fun getRatedMovies(
        @Path("guest_session_id") guestSessionId: String,
        @Query("page") page: Int = 1,
        @Query("language") language: String = "es-ES"
    ): RatedMoviesResponse

    @GET("guest_session/{guest_session_id}/rated/tv")
    suspend fun getRatedTVShows(
        @Path("guest_session_id") guestSessionId: String,
        @Query("page") page: Int = 1,
        @Query("language") language: String = "es-ES"
    ): RatedTVShowsResponse

    @GET("movie/{movie_id}/reviews")
    suspend fun getMovieReviews(
        @Path("movie_id") movieId: Int,
        @Query("page") page: Int = 1,
        @Query("language") language: String = "es-ES"
    ): ReviewsResponse

    @GET("tv/{tv_id}/reviews")
    suspend fun getTVShowReviews(
        @Path("tv_id") tvId: Int,
        @Query("page") page: Int = 1,
        @Query("language") language: String = "es-ES"
    ): ReviewsResponse

    @GET("movie/{movie_id}/watch/providers")
    suspend fun getMovieWatchProviders(
        @Path("movie_id") movieId: Int
    ): WatchProvidersResponse

    @GET("tv/{tv_id}/watch/providers")
    suspend fun getTVShowWatchProviders(
        @Path("tv_id") tvId: Int
    ): WatchProvidersResponse
}
