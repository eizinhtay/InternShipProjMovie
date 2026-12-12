package com.kbzbank.internshipproj.domain.model

data class Movie(
    val id: Int,
    val title: String,
    val posterPath: String?,
    val genreIds: Set<Int>
)

data class Genre(val id: Int, val name: String)

data class MovieDetail(
    val id: Int,
    val title: String,
    val overview: String?,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseDate: String?,
    val rating: Double?,
    val runtimeMinutes: Int?,
    val genres: List<String>
)

data class MovieCatalog(val movies: List<Movie>, val genres: List<Genre>)
