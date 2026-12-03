package com.kbzbank.internshipproj.domain.repository

import com.kbzbank.internshipproj.domain.model.Movie
import com.kbzbank.internshipproj.domain.model.MovieCatalog

interface MovieRepository {
    suspend fun popularMovies(): MovieCatalog
    suspend fun searchMovies(query: String): List<Movie>
}
