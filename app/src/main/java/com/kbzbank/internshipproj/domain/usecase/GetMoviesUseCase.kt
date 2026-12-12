package com.kbzbank.internshipproj.domain.usecase

import com.kbzbank.internshipproj.domain.repository.MovieRepository

class GetMoviesUseCase(private val repository: MovieRepository) {
    suspend fun popular() = repository.popularMovies()
    suspend fun search(query: String) = repository.searchMovies(query)
    suspend fun detail(movieId: Int) = repository.movieDetail(movieId)
}
