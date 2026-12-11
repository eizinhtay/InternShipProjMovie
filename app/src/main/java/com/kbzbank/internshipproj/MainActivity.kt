package com.kbzbank.internshipproj

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.koin.androidx.viewmodel.ext.android.viewModel
import com.kbzbank.internshipproj.presentation.home.MovieHomeScreen
import com.kbzbank.internshipproj.presentation.home.MovieHomeViewModel
import com.kbzbank.internshipproj.presentation.theme.InternShipProjTheme

class MainActivity : ComponentActivity() {
    private val movieHomeViewModel: MovieHomeViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            InternShipProjTheme(darkTheme = true, dynamicColor = false) {
                MovieHomeScreen(movieHomeViewModel)
            }
        }
    }
}
