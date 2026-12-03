package com.kbzbank.internshipproj.data.repository

import com.kbzbank.internshipproj.data.dto.MovieDto
import com.kbzbank.internshipproj.data.remote.TmdbApi
import com.kbzbank.internshipproj.domain.model.Genre
import com.kbzbank.internshipproj.domain.model.Movie
import com.kbzbank.internshipproj.domain.model.MovieCatalog
import com.kbzbank.internshipproj.domain.repository.MovieRepository

class TmdbMovieRepository(private val api: TmdbApi) : MovieRepository {
    override suspend fun popularMovies(): MovieCatalog {
        val genres = api.movieGenres().genres.map { Genre(it.id, it.name) }
        val movies = api.popularMovies().results.map { it.toMovie() }
        return MovieCatalog(movies, genres)
    }

    override suspend fun searchMovies(query: String): List<Movie> =
        api.searchMovies(query).results.map { it.toMovie() }

    private fun MovieDto.toMovie() = Movie(
        id = id,
        title = title,
        posterPath = posterPath?.takeIf { it.startsWith("/") },
        genreIds = genreIds.toSet()
    )
}
