package com.kbzbank.internshipproj

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kbzbank.internshipproj.presentation.auth.AuthViewModel
import com.kbzbank.internshipproj.presentation.home.MovieHomeViewModel
import com.kbzbank.internshipproj.presentation.navigation.AppNavigation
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
                AppNavigation(authViewModel, movieHomeViewModel)
            }
        }
    }
}
