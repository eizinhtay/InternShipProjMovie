package com.kbzbank.internshipproj.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kbzbank.internshipproj.domain.model.Genre
import com.kbzbank.internshipproj.domain.model.Movie
import com.kbzbank.internshipproj.domain.model.MovieDetail
import com.kbzbank.internshipproj.domain.usecase.GetMoviesUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MovieHomeUiState(
    val userName: String = "Movie fan",
    val query: String = "",
    val selectedCategory: String? = null,
    val isFavorite: Boolean = false,
    val categories: List<String> = emptyList(),
    val featuredMovies: List<MovieUiModel> = emptyList(),
    val movies: List<MovieUiModel> = emptyList(),
    val selectedMovie: MovieUiModel? = null,
    val movieDetail: MovieDetail? = null,
    val isDetailLoading: Boolean = false,
    val detailError: String? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

class MovieHomeViewModel(private val getMovies: GetMoviesUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow(MovieHomeUiState())
    val uiState = _uiState.asStateFlow()
    private var popularMovies = emptyList<Movie>()
    private var resultMovies = emptyList<Movie>()
    private var genres = emptyList<Genre>()
    private var searchJob: Job? = null
    private var detailJob: Job? = null

    init {
        loadPopular()
    }

    fun retry() {
        if (popularMovies.isEmpty()) loadPopular() else search(_uiState.value.query, immediate = true)
    }

    private fun loadPopular() {
        searchJob?.cancel()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val catalog = getMovies.popular()
                popularMovies = catalog.movies
                genres = catalog.genres
                _uiState.update {
                    it.copy(
                        categories = genres.map(Genre::name),
                        featuredMovies = popularMovies.take(5).map { it.toUiModel() }
                    )
                }
                search(_uiState.value.query, immediate = true)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Couldn't load movies. Check your connection and try again.") }
            }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        if (popularMovies.isNotEmpty()) search(query)
    }

    private fun search(query: String, immediate: Boolean = false) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            if (!immediate && query.isNotBlank()) delay(350)
            try {
                resultMovies = if (query.isBlank()) popularMovies else getMovies.search(query.trim())
                updateVisibleMovies()
                _uiState.update { it.copy(isLoading = false) }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Couldn't load movies. Check your connection and try again.") }
            }
        }
    }

    fun onCategorySelect(category: String) {
        _uiState.update { it.copy(selectedCategory = if (it.selectedCategory == category) null else category) }
        updateVisibleMovies()
    }

    fun onClearCategory() {
        _uiState.update { it.copy(selectedCategory = null) }
        updateVisibleMovies()
    }

    fun onFavoriteClick() {
        _uiState.update { it.copy(isFavorite = !it.isFavorite) }
    }

    fun openMovie(movie: MovieUiModel) {
        detailJob?.cancel()
        _uiState.update {
            it.copy(selectedMovie = movie, movieDetail = null, isDetailLoading = true, detailError = null)
        }
        loadDetail(movie.id)
    }

    fun showMovieDetail(movieId: Int) {
        if (_uiState.value.selectedMovie?.id == movieId) return
        detailJob?.cancel()
        _uiState.update {
            it.copy(selectedMovie = MovieUiModel(movieId, "Movie", "MOVIE", null, null),
                movieDetail = null, isDetailLoading = true, detailError = null)
        }
        loadDetail(movieId)
    }

    fun closeMovie() {
        detailJob?.cancel()
        _uiState.update {
            it.copy(selectedMovie = null, movieDetail = null, isDetailLoading = false, detailError = null)
        }
    }

    fun retryDetail() {
        _uiState.value.selectedMovie?.let { loadDetail(it.id) }
    }

    private fun loadDetail(movieId: Int) {
        detailJob?.cancel()
        detailJob = viewModelScope.launch {
            _uiState.update { it.copy(isDetailLoading = true, detailError = null) }
            try {
                val detail = getMovies.detail(movieId)
                _uiState.update { state ->
                    if (state.selectedMovie?.id == movieId) state.copy(movieDetail = detail, isDetailLoading = false)
                    else state
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.update { state ->
                    if (state.selectedMovie?.id == movieId) state.copy(
                        isDetailLoading = false,
                        detailError = "Couldn't load movie details. Check your connection and try again."
                    ) else state
                }
            }
        }
    }

    private fun updateVisibleMovies() {
        val selectedId = genres.firstOrNull { it.name == _uiState.value.selectedCategory }?.id
        _uiState.update { state ->
            state.copy(movies = resultMovies.filter { selectedId == null || selectedId in it.genreIds }.map { movie -> movie.toUiModel() })
        }
    }
}
