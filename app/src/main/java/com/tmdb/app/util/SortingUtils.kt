package com.tmdb.app.util

fun <T> List<T>.sortByRating(selector: (T) -> Double): List<T> {
    return sortedWith(
        compareByDescending<T> { selector(it) > 0.0 }
            .thenByDescending { selector(it) }
    )
}

fun <T> List<T>.sortByPopularity(selector: (T) -> Double): List<T> {
    return sortedWith(
        compareByDescending<T> { selector(it) > 0.0 }
            .thenByDescending { selector(it) }
    )
}

fun <T> List<T>.sortByReleaseDate(selector: (T) -> String?): List<T> {
    return sortedByDescending { selector(it) ?: "" }
}
