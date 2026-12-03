package com.kbzbank.internshipproj.data.remote

import com.kbzbank.internshipproj.data.dto.GenreResponseDto
import com.kbzbank.internshipproj.data.dto.MovieResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface TmdbApi {
    @GET(Api.MOVIE_GENRES)
    suspend fun movieGenres(): GenreResponseDto

    @GET("movie/popular")
    suspend fun popularMovies(): MovieResponseDto

    @GET("search/movie")
    suspend fun searchMovies(@Query("query") query: String): MovieResponseDto
}
