package com.kbzbank.internshipproj.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kbzbank.internshipproj.data.remote.RetrofitClient
import com.kbzbank.internshipproj.data.repository.TmdbMovieRepository
import com.kbzbank.internshipproj.domain.model.Genre
import com.kbzbank.internshipproj.domain.model.Movie
import com.kbzbank.internshipproj.domain.usecase.GetMoviesUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MovieUiModel(
    val id: Int,
    val title: String,
    val posterPath: String?,
    val genreIds: Set<Int>
)

data class MovieHomeUiState(
    val userName: String = "Robert Fox",
    val query: String = "",
    val selectedCategory: String? = null,
    val isFavorite: Boolean = false,
    val categories: List<String> = emptyList(),
    val featuredMovies: List<MovieUiModel> = emptyList(),
    val movies: List<MovieUiModel> = emptyList(),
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
                        featuredMovies = popularMovies.take(5).map { it.toUi() }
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

    private fun updateVisibleMovies() {
        val selectedId = genres.firstOrNull { it.name == _uiState.value.selectedCategory }?.id
        _uiState.update { state ->
            state.copy(movies = resultMovies.filter { selectedId == null || selectedId in it.genreIds }.map { movie -> movie.toUi() })
        }
    }

    private fun Movie.toUi() = MovieUiModel(id, title, posterPath, genreIds)

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MovieHomeViewModel(GetMoviesUseCase(TmdbMovieRepository(RetrofitClient.tmdbApi))) as T
        }
    }
}
