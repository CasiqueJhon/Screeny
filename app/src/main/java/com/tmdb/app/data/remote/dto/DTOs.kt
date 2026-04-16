package com.tmdb.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MovieListResponse(
    val page: Int,
    val results: List<MovieDto>,
    @SerializedName("total_pages") val totalPages: Int,
    @SerializedName("total_results") val totalResults: Int
)

data class MovieDto(
    val id: Int,
    val title: String,
    val overview: String,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("vote_average") val voteAverage: Double,
    @SerializedName("vote_count") val voteCount: Int,
    @SerializedName("release_date") val releaseDate: String?,
    val popularity: Double,
    @SerializedName("genre_ids") val genreIds: List<Int>
)

data class MovieDetailResponse(
    val id: Int,
    val title: String,
    val overview: String,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("vote_average") val voteAverage: Double,
    @SerializedName("vote_count") val voteCount: Int,
    @SerializedName("release_date") val releaseDate: String?,
    val runtime: Int?,
    val genres: List<GenreDto>,
    val status: String,
    val tagline: String?
)

data class GenreDto(val id: Int, val name: String)

data class GenresResponse(
    val genres: List<GenreDto>
)

data class CreditsResponse(
    val id: Int,
    val cast: List<CastDto>,
    val crew: List<CrewDto>
)

data class CastDto(
    val id: Int,
    val name: String,
    val character: String,
    @SerializedName("profile_path") val profilePath: String?,
    val order: Int
)

data class CrewDto(
    val id: Int,
    val name: String,
    val job: String,
    @SerializedName("profile_path") val profilePath: String?
)

data class VideosResponse(
    val id: Int,
    val results: List<VideoDto>
)

data class VideoDto(
    val id: String,
    val key: String,
    val name: String,
    val site: String,
    val type: String
)

data class AccountResponse(
    val id: Int,
    val name: String,
    val username: String,
    @SerializedName("avatar") val avatar: AvatarDto?
)

data class AvatarDto(
    val tmdb: TmdbAvatarDto?
)

data class TmdbAvatarDto(
    @SerializedName("avatar_path") val avatarPath: String?
)

data class TVShowListResponse(
    val page: Int,
    val results: List<TVShowDto>,
    @SerializedName("total_pages") val totalPages: Int,
    @SerializedName("total_results") val totalResults: Int
)

data class TVShowDto(
    val id: Int,
    val name: String,
    val overview: String,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("vote_average") val voteAverage: Double,
    @SerializedName("vote_count") val voteCount: Int,
    @SerializedName("first_air_date") val firstAirDate: String?,
    val popularity: Double,
    @SerializedName("genre_ids") val genreIds: List<Int>
)

data class TVShowDetailResponse(
    val id: Int,
    val name: String,
    val overview: String,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("vote_average") val voteAverage: Double,
    @SerializedName("vote_count") val voteCount: Int,
    @SerializedName("first_air_date") val firstAirDate: String?,
    @SerializedName("number_of_seasons") val numberOfSeasons: Int?,
    @SerializedName("number_of_episodes") val numberOfEpisodes: Int?,
    val genres: List<GenreDto>,
    val status: String,
    val tagline: String?
)

data class PersonDetailResponse(
    val id: Int,
    val name: String,
    val biography: String,
    @SerializedName("profile_path") val profilePath: String?,
    @SerializedName("birthday") val birthday: String?,
    @SerializedName("place_of_birth") val placeOfBirth: String?,
    val popularity: Double
)

data class CombinedCreditsResponse(
    val cast: List<CombinedCreditDto>,
    val crew: List<CombinedCreditDto>
)

data class CombinedCreditDto(
    val id: Int,
    val title: String?,
    val name: String?,
    @SerializedName("character") val character: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("first_air_date") val firstAirDate: String?,
    @SerializedName("media_type") val mediaType: String
)

data class ExternalIdsResponse(
    val id: Int,
    @SerializedName("facebook_id") val facebookId: String?,
    @SerializedName("instagram_id") val instagramId: String?,
    @SerializedName("twitter_id") val twitterId: String?,
    @SerializedName("tiktok_id") val tiktokId: String?,
    @SerializedName("youtube_id") val youtubeId: String?
)

data class GuestSessionResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("guest_session_id") val guestSessionId: String,
    @SerializedName("expires_at") val expiresAt: String
)

data class RatingRequest(
    @SerializedName("value") val value: Double
)

data class RatedMovieDto(
    val id: Int,
    val title: String,
    val overview: String,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("vote_average") val voteAverage: Double,
    @SerializedName("vote_count") val voteCount: Int,
    @SerializedName("release_date") val releaseDate: String?,
    val popularity: Double,
    @SerializedName("genre_ids") val genreIds: List<Int>,
    @SerializedName("rating") val rating: Double
)

data class RatedTVShowDto(
    val id: Int,
    val name: String,
    val overview: String,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("vote_average") val voteAverage: Double,
    @SerializedName("vote_count") val voteCount: Int,
    @SerializedName("first_air_date") val firstAirDate: String?,
    val popularity: Double,
    @SerializedName("genre_ids") val genreIds: List<Int>,
    @SerializedName("rating") val rating: Double
)

data class RatedMoviesResponse(
    val page: Int,
    val results: List<RatedMovieDto>,
    @SerializedName("total_pages") val totalPages: Int,
    @SerializedName("total_results") val totalResults: Int
)

data class RatedTVShowsResponse(
    val page: Int,
    val results: List<RatedTVShowDto>,
    @SerializedName("total_pages") val totalPages: Int,
    @SerializedName("total_results") val totalResults: Int
)

data class ReviewDto(
    val id: String,
    val author: String,
    @SerializedName("author_details") val authorDetails: AuthorDetailsDto,
    val content: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    val url: String
)

data class AuthorDetailsDto(
    val name: String,
    val username: String,
    @SerializedName("avatar_path") val avatarPath: String?,
    val rating: Double?
)

data class ReviewsResponse(
    val id: Int,
    val page: Int,
    val results: List<ReviewDto>,
    @SerializedName("total_pages") val totalPages: Int,
    @SerializedName("total_results") val totalResults: Int
)

data class WatchProviderDto(
    @SerializedName("logo_path") val logoPath: String?,
    @SerializedName("provider_id") val providerId: Int,
    @SerializedName("provider_name") val providerName: String,
    @SerializedName("display_priority") val displayPriority: Int
)

data class WatchProvidersByCountryDto(
    val link: String?,
    val flatrate: List<WatchProviderDto>?,
    val rent: List<WatchProviderDto>?,
    val buy: List<WatchProviderDto>?
)

data class WatchProvidersResponse(
    val id: Int,
    val results: Map<String, WatchProvidersByCountryDto>
)

