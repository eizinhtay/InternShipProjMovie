package com.kbzbank.internshipproj.data.repository

import com.kbzbank.internshipproj.data.mapper.toDomain
import com.kbzbank.internshipproj.data.remote.TmdbApi
import com.kbzbank.internshipproj.domain.model.Movie
import com.kbzbank.internshipproj.domain.model.MovieCatalog
import com.kbzbank.internshipproj.domain.model.MovieDetail
import com.kbzbank.internshipproj.domain.repository.MovieRepository

class TmdbMovieRepository(private val api: TmdbApi) : MovieRepository {
    override suspend fun popularMovies(): MovieCatalog {
        val genres = api.movieGenres().genres.map { it.toDomain() }
        val movies = api.popularMovies().results.map { it.toDomain() }
        return MovieCatalog(movies, genres)
    }

    override suspend fun searchMovies(query: String): List<Movie> =
        api.searchMovies(query).results.map { it.toDomain() }

    override suspend fun movieDetail(movieId: Int): MovieDetail = api.movieDetail(movieId).toDomain()
}
