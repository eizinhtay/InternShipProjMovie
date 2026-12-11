package com.kbzbank.internshipproj.di

import com.kbzbank.internshipproj.BuildConfig
import com.kbzbank.internshipproj.data.local.TokenStore
import com.kbzbank.internshipproj.data.remote.AuthApi
import com.kbzbank.internshipproj.data.remote.Api
import com.kbzbank.internshipproj.data.remote.TmdbApi
import com.kbzbank.internshipproj.data.repository.AuthRepositoryImpl
import com.kbzbank.internshipproj.data.repository.TmdbMovieRepository
import com.kbzbank.internshipproj.domain.repository.AuthRepository
import com.kbzbank.internshipproj.domain.repository.MovieRepository
import com.kbzbank.internshipproj.domain.usecase.GetMoviesUseCase
import com.kbzbank.internshipproj.presentation.auth.AuthViewModel
import com.kbzbank.internshipproj.presentation.home.MovieHomeViewModel
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

val appModule = module {
    single {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val url = chain.request().url.newBuilder()
                    .addQueryParameter("api_key", Api.key)
                    .addQueryParameter("language", Api.LANGUAGE)
                    .build()
                chain.proceed(chain.request().newBuilder().url(url).build())
            }
            .build()
    }
    single {
        Retrofit.Builder()
            .baseUrl(Api.BASE_URL)
            .client(get<OkHttpClient>())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    single<TmdbApi> { get<Retrofit>().create(TmdbApi::class.java) }
    single { TokenStore(androidContext()) }
    single<AuthApi> {
        Retrofit.Builder()
            .baseUrl(BuildConfig.AUTH_BASE_URL.takeIf { it.isNotBlank() }?.let {
                if (it.endsWith("/")) it else "$it/"
            } ?: "https://example.invalid/")
            .client(OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApi::class.java)
    }
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<MovieRepository> { TmdbMovieRepository(get()) }
    factory { GetMoviesUseCase(get()) }
    viewModelOf(::MovieHomeViewModel)
    viewModelOf(::AuthViewModel)
}
