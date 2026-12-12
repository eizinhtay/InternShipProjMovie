package com.kbzbank.internshipproj.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.toRoute
import com.kbzbank.internshipproj.presentation.auth.AuthAction
import com.kbzbank.internshipproj.presentation.auth.AuthMode
import com.kbzbank.internshipproj.presentation.auth.AuthScreen
import com.kbzbank.internshipproj.presentation.auth.AuthViewModel
import com.kbzbank.internshipproj.presentation.detail.MovieDetailScreen
import com.kbzbank.internshipproj.presentation.home.MovieHomeScreen
import com.kbzbank.internshipproj.presentation.home.MovieHomeViewModel
import kotlinx.serialization.Serializable

private sealed interface Route {
    @Serializable data object Loading : Route
    @Serializable data object Login : Route
    @Serializable data object Register : Route
    @Serializable data object Home : Route
    @Serializable data class Detail(val movieId: Int) : Route
}

@Composable
fun AppNavigation(authViewModel: AuthViewModel, movieViewModel: MovieHomeViewModel) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsState()
    val movieState by movieViewModel.uiState.collectAsState()

    LaunchedEffect(authState.isCheckingSession, authState.isAuthenticated) {
        if (authState.isCheckingSession) return@LaunchedEffect

        val currentDestination = navController.currentDestination
        val target = if (authState.isAuthenticated) Route.Home else Route.Login
        val isAuthRoute = currentDestination?.hasRoute<Route.Login>() == true ||
            currentDestination?.hasRoute<Route.Register>() == true
        val shouldReset = currentDestination == null ||
            currentDestination.hasRoute<Route.Loading>() ||
            (authState.isAuthenticated && isAuthRoute) ||
            (!authState.isAuthenticated && !isAuthRoute)
        if (shouldReset) {
            if (!authState.isAuthenticated) movieViewModel.closeMovie()
            navController.navigate(target) {
                popUpTo(navController.graph.id)
                launchSingleTop = true
            }
        }
    }

    NavHost(navController = navController, startDestination = Route.Loading) {
        composable<Route.Loading> { LoadingScreen() }
        composable<Route.Login> {
            if (!authState.isCheckingSession && !authState.isAuthenticated) {
                AuthScreen(authViewModel, mode = AuthMode.Login, onModeSwitch = {
                    authViewModel.onAction(AuthAction.ModeSelected(AuthMode.Register))
                    navController.navigate(Route.Register)
                })
            } else {
                LoadingScreen()
            }
        }
        composable<Route.Register> {
            if (!authState.isCheckingSession && !authState.isAuthenticated) {
                AuthScreen(authViewModel, mode = AuthMode.Register, onModeSwitch = {
                    authViewModel.onAction(AuthAction.ModeSelected(AuthMode.Login))
                    navController.popBackStack()
                })
            } else {
                LoadingScreen()
            }
        }
        composable<Route.Home> {
            if (!authState.isCheckingSession && authState.isAuthenticated) {
                MovieHomeScreen(
                    viewModel = movieViewModel,
                    onLogout = { authViewModel.onAction(AuthAction.Logout) },
                    onMovieClick = { movie ->
                        navController.navigate(Route.Detail(movie.id)) { launchSingleTop = true }
                    }
                )
            } else {
                LoadingScreen()
            }
        }
        composable<Route.Detail> { entry ->
            if (!authState.isCheckingSession && authState.isAuthenticated) {
                val movieId = entry.toRoute<Route.Detail>().movieId
                LaunchedEffect(movieId) { movieViewModel.showMovieDetail(movieId) }
                val selectedMovie = movieState.selectedMovie?.takeIf { it.id == movieId }
                MovieDetailScreen(
                    movie = selectedMovie,
                    detail = movieState.movieDetail?.takeIf { it.id == movieId },
                    isLoading = selectedMovie == null || movieState.isDetailLoading,
                    error = if (selectedMovie != null) movieState.detailError else null,
                    onBack = {
                        movieViewModel.closeMovie()
                        navController.popBackStack()
                    },
                    onRetry = movieViewModel::retryDetail
                )
            } else {
                LoadingScreen()
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}
