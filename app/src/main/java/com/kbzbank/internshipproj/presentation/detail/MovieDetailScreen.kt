package com.kbzbank.internshipproj.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.kbzbank.internshipproj.domain.model.MovieDetail
import com.kbzbank.internshipproj.presentation.home.MovieUiModel
import com.kbzbank.internshipproj.presentation.theme.AppFontSize
import com.kbzbank.internshipproj.presentation.theme.AppSpacing
import java.util.Locale

private val Background = Color(0xFF1D1F2C)
private val Muted = Color(0xFFACAFBD)
private val White = Color(0xFFF8F8FB)
private val Accent = Color(0xFFF33232)

@Composable
fun MovieDetailScreen(
    movie: MovieUiModel?,
    detail: MovieDetail?,
    isLoading: Boolean,
    error: String?,
    onBack: () -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Background).verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        Box(Modifier.fillMaxWidth().height(420.dp).background(Color(0xFF262837))) {
            val imagePath = detail?.backdropPath ?: detail?.posterPath
            val imageUrl = if (imagePath != null) "https://image.tmdb.org/t/p/w780$imagePath" else movie?.posterUrl
            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "${detail?.title ?: movie?.title ?: "Movie"} artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text("Artwork unavailable", color = Muted, modifier = Modifier.align(Alignment.Center))
            }
            Box(
                Modifier.fillMaxWidth().height(108.dp).align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.58f))
            )
            Icon(
                Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back to movies",
                tint = White,
                modifier = Modifier.statusBarsPadding().padding(AppSpacing.section).size(28.dp).clickable(onClick = onBack)
            )
        }

        Column(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screen, vertical = 22.dp)) {
            Text(detail?.title ?: movie?.title ?: "Movie", color = White, fontSize = AppFontSize.detailTitle, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(AppSpacing.medium))
            if (isLoading) {
                CircularProgressIndicator(color = Accent, modifier = Modifier.padding(top = AppSpacing.section).size(28.dp))
            } else if (error != null) {
                Text(error, color = Muted, fontSize = AppFontSize.compactBody)
                Text("Retry", color = Accent, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onRetry).padding(vertical = AppSpacing.large))
            } else if (detail != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.large), verticalAlignment = Alignment.CenterVertically) {
                    detail.rating?.let { rating ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Star, contentDescription = null, tint = Accent, modifier = Modifier.size(18.dp))
                            Text(" ${String.format(Locale.US, "%.1f", rating)}/10", color = White, fontSize = AppFontSize.metadata)
                        }
                    }
                    detail.releaseDate?.take(4)?.takeIf { it.isNotBlank() }?.let {
                        Text(it, color = Muted, fontSize = AppFontSize.metadata)
                    }
                    detail.runtimeMinutes?.takeIf { it > 0 }?.let {
                        Text("${it / 60}h ${it % 60}m", color = Muted, fontSize = AppFontSize.metadata)
                    }
                }
                if (detail.genres.isNotEmpty()) {
                    Spacer(Modifier.height(AppSpacing.large))
                    Text(detail.genres.joinToString("  •  "), color = Muted, fontSize = AppFontSize.metadata)
                }
                Spacer(Modifier.height(28.dp))
                Text("Overview", color = White, fontSize = AppFontSize.sectionTitle, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Text(detail.overview?.takeIf { it.isNotBlank() } ?: "No overview available.",
                    color = Muted, fontSize = AppFontSize.body, lineHeight = 25.sp)
            }
        }
    }
}
