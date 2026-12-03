package com.kbzbank.internshipproj.data.remote

import com.kbzbank.internshipproj.BuildConfig

internal object Api {
    const val BASE_URL = "https://api.themoviedb.org/3/"
    const val LANGUAGE = "en-US"
    val key: String get() = BuildConfig.TMDB_API_KEY

    const val MOVIE_GENRES = "genre/movie/list"
}
