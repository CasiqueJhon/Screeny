package com.tmdb.app.domain.model

data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val voteCount: Int,
    val releaseDate: String?,
    val genreIds: List<Int>
)

data class MovieDetail(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val voteCount: Int,
    val releaseDate: String?,
    val runtime: Int?,
    val genres: List<String>,
    val status: String,
    val tagline: String?
)

data class CastMember(
    val id: Int,
    val name: String,
    val character: String,
    val profilePath: String?
)

data class Video(
    val id: String,
    val key: String,
    val name: String,
    val site: String,
    val type: String
)

data class UserAccount(
    val id: Int,
    val name: String,
    val username: String,
    val avatarPath: String?
)

data class Genre(
    val id: Int,
    val name: String
)

data class TVShow(
    val id: Int,
    val name: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val voteCount: Int,
    val firstAirDate: String?,
    val popularity: Double,
    val genreIds: List<Int>
)

data class TVShowDetail(
    val id: Int,
    val name: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val voteCount: Int,
    val firstAirDate: String?,
    val numberOfSeasons: Int?,
    val numberOfEpisodes: Int?,
    val genres: List<String>,
    val status: String,
    val tagline: String?
)

data class ActorDetail(
    val id: Int,
    val name: String,
    val biography: String,
    val profilePath: String?,
    val birthday: String?,
    val placeOfBirth: String?,
    val popularity: Double,
    val externalIds: Map<String, String?> = emptyMap()
)

data class ActorCredit(
    val id: Int,
    val title: String,
    val character: String?,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseDate: String?,
    val mediaType: String
)

data class Review(
    val id: String,
    val author: String,
    val authorName: String,
    val authorUsername: String,
    val authorAvatarPath: String?,
    val authorRating: Double?,
    val content: String,
    val createdAt: String,
    val updatedAt: String,
    val url: String
)

data class WatchProvider(
    val id: Int,
    val name: String,
    val logoPath: String?,
    val displayPriority: Int
)

data class WatchProviders(
    val streaming: List<WatchProvider>,
    val rent: List<WatchProvider>,
    val buy: List<WatchProvider>,
    val link: String?
)
