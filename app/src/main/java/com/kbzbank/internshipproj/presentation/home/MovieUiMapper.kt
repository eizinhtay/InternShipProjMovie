package com.kbzbank.internshipproj.presentation.home

import android.net.Uri
import com.kbzbank.internshipproj.domain.model.Movie

data class MovieUiModel(
    val id: Int,
    val title: String,
    val displayTitle: String,
    val posterUrl: String?,
    val fallbackPosterUrl: String?
)

fun Movie.toUiModel(): MovieUiModel {
    val imagePath = posterPath ?: return MovieUiModel(id, title, title.uppercase(), null, null)
    return MovieUiModel(
        id = id,
        title = title,
        displayTitle = title.uppercase(),
        posterUrl = "https://image.tmdb.org/t/p/w342$imagePath",
        fallbackPosterUrl = Uri.Builder().scheme("https").authority("wsrv.nl")
            .appendQueryParameter("url", "image.tmdb.org/t/p/w342$imagePath")
            .build().toString()
    )
}
