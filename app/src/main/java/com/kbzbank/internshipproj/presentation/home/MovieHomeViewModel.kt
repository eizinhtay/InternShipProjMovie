package com.kbzbank.internshipproj.presentation.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MovieUiModel(
    val title: String,
    val categories: Set<String>,
    val artworkIndex: Int
)

data class MovieHomeUiState(
    val userName: String = "Robert Fox",
    val query: String = "",
    val selectedCategory: String? = "Action",
    val isFavorite: Boolean = true,
    val categories: List<String> = emptyList(),
    val featuredMovies: List<MovieUiModel> = emptyList(),
    val movies: List<MovieUiModel> = emptyList()
)

/** Supplies sample content until the domain repository and use cases are implemented. */
class MovieHomeViewModel : ViewModel() {
    private val allMovies = listOf(
        MovieUiModel("Uncharted", setOf("Action"), 3),
        MovieUiModel("Bullet Train", setOf("Action", "Comedy"), 4),
        MovieUiModel("Violent Night", setOf("Action", "Horror"), 5),
        MovieUiModel("Fall", setOf("Action"), 0),
        MovieUiModel("Avatar", setOf("Action", "Romance"), 1),
        MovieUiModel("My Name Is Vendetta", setOf("Action"), 2)
    )

    private val _uiState = MutableStateFlow(
        MovieHomeUiState(
            categories = listOf("Action", "Comedy", "Romance", "Horror"),
            featuredMovies = listOf(allMovies[3], allMovies[4], allMovies[5]),
            movies = allMovies
        )
    )
    val uiState = _uiState.asStateFlow()

    fun onQueryChange(query: String) {
        _uiState.update { current ->
            current.copy(query = query, movies = filterMovies(query, current.selectedCategory))
        }
    }

    fun onCategorySelect(category: String) {
        _uiState.update { current ->
            val selected = if (current.selectedCategory == category) null else category
            current.copy(selectedCategory = selected, movies = filterMovies(current.query, selected))
        }
    }

    fun onClearCategory() {
        _uiState.update { current ->
            current.copy(selectedCategory = null, movies = filterMovies(current.query, null))
        }
    }

    fun onFavoriteClick() {
        _uiState.update { current -> current.copy(isFavorite = !current.isFavorite) }
    }

    private fun filterMovies(query: String, category: String?): List<MovieUiModel> =
        allMovies.filter { movie ->
            (category == null || category in movie.categories) &&
                movie.title.contains(query, ignoreCase = true)
        }
}
