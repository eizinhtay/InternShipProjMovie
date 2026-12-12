package com.kbzbank.internshipproj.data.dto

import com.google.gson.annotations.SerializedName

data class MovieResponseDto(val results: List<MovieDto>)

data class MovieDto(
    val id: Int,
    val title: String,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("genre_ids") val genreIds: List<Int>
)

data class MovieDetailDto(
    val id: Int,
    val title: String,
    val overview: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("vote_average") val voteAverage: Double?,
    val runtime: Int?,
    val genres: List<GenreDto>?
)

data class GenreResponseDto(val genres: List<GenreDto>)

data class GenreDto(val id: Int, val name: String)
