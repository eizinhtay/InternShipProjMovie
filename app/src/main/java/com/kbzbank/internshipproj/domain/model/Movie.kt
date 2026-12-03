package com.kbzbank.internshipproj.domain.model

data class Movie(
    val id: Int,
    val title: String,
    val posterPath: String?,
    val genreIds: Set<Int>
)

data class Genre(val id: Int, val name: String)

data class MovieCatalog(val movies: List<Movie>, val genres: List<Genre>)
