package com.kbzbank.internshipproj.data.mapper

import com.kbzbank.internshipproj.data.dto.GenreDto
import com.kbzbank.internshipproj.data.dto.MovieDto
import com.kbzbank.internshipproj.data.dto.MovieDetailDto
import com.kbzbank.internshipproj.domain.model.Genre
import com.kbzbank.internshipproj.domain.model.Movie
import com.kbzbank.internshipproj.domain.model.MovieDetail

fun MovieDto.toDomain() = Movie(
    id = id,
    title = title,
    posterPath = posterPath?.takeIf { it.startsWith("/") },
    genreIds = genreIds.toSet()
)

fun GenreDto.toDomain() = Genre(id = id, name = name)

fun MovieDetailDto.toDomain() = MovieDetail(
    id = id,
    title = title,
    overview = overview,
    posterPath = posterPath?.takeIf { it.startsWith("/") },
    backdropPath = backdropPath?.takeIf { it.startsWith("/") },
    releaseDate = releaseDate,
    rating = voteAverage,
    runtimeMinutes = runtime,
    genres = genres.orEmpty().map { it.name }
)
