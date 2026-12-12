package com.kbzbank.internshipproj

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.kbzbank.internshipproj.presentation.auth.AuthAction
import com.kbzbank.internshipproj.presentation.auth.AuthScreen
import com.kbzbank.internshipproj.presentation.auth.AuthViewModel
import com.kbzbank.internshipproj.presentation.detail.MovieDetailScreen
import com.kbzbank.internshipproj.presentation.home.MovieHomeScreen
import com.kbzbank.internshipproj.presentation.home.MovieHomeViewModel
import com.kbzbank.internshipproj.presentation.theme.InternShipProjTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val movieHomeViewModel: MovieHomeViewModel by viewModel()
    private val authViewModel: AuthViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            InternShipProjTheme(darkTheme = true, dynamicColor = false) {
                val authState by authViewModel.uiState.collectAsState()
                val movieState by movieHomeViewModel.uiState.collectAsState()
                val selectedMovie = movieState.selectedMovie
                BackHandler(enabled = authState.isAuthenticated && selectedMovie != null) {
                    movieHomeViewModel.closeMovie()
                }
                when {
                    authState.isCheckingSession -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    !authState.isAuthenticated -> AuthScreen(authViewModel)
                    selectedMovie != null -> MovieDetailScreen(
                        movie = selectedMovie,
                        detail = movieState.movieDetail,
                        isLoading = movieState.isDetailLoading,
                        error = movieState.detailError,
                        onBack = movieHomeViewModel::closeMovie,
                        onRetry = movieHomeViewModel::retryDetail
                    )
                    else -> MovieHomeScreen(
                        viewModel = movieHomeViewModel,
                        onLogout = {
                            movieHomeViewModel.closeMovie()
                            authViewModel.onAction(AuthAction.Logout)
                        },
                        onMovieClick = {}
                    )
                }
            }
        }
    }
}
