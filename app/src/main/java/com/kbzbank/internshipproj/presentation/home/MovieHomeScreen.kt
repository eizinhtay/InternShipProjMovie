package com.kbzbank.internshipproj.presentation.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kbzbank.internshipproj.R
import com.kbzbank.internshipproj.presentation.theme.InternShipProjTheme

private val Background = Color(0xFF1D1F2C)
private val Surface = Color(0xFF262837)
private val Muted = Color(0xFF8D91A2)
private val White = Color(0xFFF8F8FB)
private val Accent = Color(0xFFF33232)

@Composable
fun MovieHomeScreen(viewModel: MovieHomeViewModel) {
    val state by viewModel.uiState.collectAsState()
    MovieHomeContent(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onCategorySelect = viewModel::onCategorySelect,
        onClearCategory = viewModel::onClearCategory,
        onFavoriteClick = viewModel::onFavoriteClick
    )
}

@Composable
private fun MovieHomeContent(
    state: MovieHomeUiState,
    onQueryChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onClearCategory: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    val artwork = ImageBitmap.imageResource(R.drawable.movie_artwork)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item {
                WelcomeHeader(state.userName, state.isFavorite, onFavoriteClick)
            }
            item {
                SearchBar(
                    query = state.query,
                    onQueryChange = onQueryChange,
                    onClearCategory = onClearCategory
                )
            }
            item {
                SectionTitle("Popular Movies", topPadding = 22.dp)
            }
            item {
                FeaturedCarousel(state.featuredMovies, artwork)
            }
            item {
                SectionTitle("Categories", topPadding = 23.dp)
            }
            item {
                CategoryFilters(state.categories, state.selectedCategory, onCategorySelect)
            }
            item {
                MovieGrid(state.movies, artwork)
            }
        }
        BottomNavigation()
    }
}

@Composable
private fun WelcomeHeader(userName: String, isFavorite: Boolean, onFavoriteClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 10.dp, bottom = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.profile_avatar),
            contentDescription = "$userName profile photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(42.dp).clip(CircleShape)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("Welcome Back", color = Muted, fontSize = 12.sp)
            Text(userName, color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Surface)
                .clickable(onClick = onFavoriteClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Favorite,
                contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                tint = if (isFavorite) Accent else Muted,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClearCategory: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .height(46.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Surface)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Search, contentDescription = null, tint = Muted, modifier = Modifier.size(23.dp))
        Spacer(Modifier.width(9.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 15.sp),
            cursorBrush = SolidColor(White),
            decorationBox = { innerTextField ->
                Box {
                    if (query.isEmpty()) Text("Search movie...", color = Muted, fontSize = 15.sp)
                    innerTextField()
                }
            },
            modifier = Modifier.weight(1f)
        )
        Box(Modifier.width(1.dp).height(24.dp).background(Muted.copy(alpha = 0.65f)))
        Spacer(Modifier.width(11.dp))
        Icon(
            Icons.Outlined.Tune,
            contentDescription = "Show all categories",
            tint = White,
            modifier = Modifier.size(23.dp).clickable(onClick = onClearCategory)
        )
    }
}

@Composable
private fun SectionTitle(title: String, topPadding: androidx.compose.ui.unit.Dp) {
    Text(
        text = title,
        color = White,
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 24.dp, top = topPadding, bottom = 15.dp)
    )
}

@Composable
private fun FeaturedCarousel(featuredMovies: List<MovieUiModel>, artwork: ImageBitmap) {
    if (featuredMovies.isEmpty()) return
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { featuredMovies.size })
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val posterWidth = maxWidth * 0.38f
        val sidePadding = (maxWidth - posterWidth) / 2
        HorizontalPager(
            state = pagerState,
            pageSize = PageSize.Fixed(posterWidth),
            contentPadding = PaddingValues(horizontal = sidePadding),
            pageSpacing = 18.dp,
            modifier = Modifier.fillMaxWidth().height(210.dp)
        ) { page ->
            Poster(
                movie = featuredMovies[page],
                artwork = artwork,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationZ = when {
                            page < pagerState.currentPage -> -5f
                            page > pagerState.currentPage -> 5f
                            else -> 0f
                        }
                    },
                titleSize = 17
            )
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 13.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(featuredMovies.size) { index ->
            Box(
                Modifier
                    .padding(horizontal = 3.dp)
                    .size(if (index == pagerState.currentPage) 6.dp else 5.dp)
                    .clip(CircleShape)
                    .background(if (index == pagerState.currentPage) White else Color(0xFF3D4050))
            )
        }
    }
}

@Composable
private fun CategoryFilters(categories: List<String>, selected: String?, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, bottom = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        categories.forEach { category ->
            val active = selected == category
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(25.dp))
                    .background(if (active) Color(0xFF303241) else Surface)
                    .clickable { onSelect(category) }
                    .padding(horizontal = 20.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(category, color = if (active) White else Muted, fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun MovieGrid(movies: List<MovieUiModel>, artwork: ImageBitmap) {
    if (movies.isEmpty()) {
        Text("No movies found", color = Muted, modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp))
        return
    }
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        movies.chunked(3).forEach { rowMovies ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                rowMovies.forEach { movie ->
                    Poster(movie, artwork, Modifier.weight(1f).height(132.dp), titleSize = 11)
                }
                repeat(3 - rowMovies.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Poster(movie: MovieUiModel, artwork: ImageBitmap, modifier: Modifier, titleSize: Int) {
    val column = movie.artworkIndex % 3
    val row = movie.artworkIndex / 3
    Box(modifier = modifier.clip(RoundedCornerShape(8.dp))) {
        Image(
            painter = BitmapPainter(
                image = artwork,
                srcOffset = IntOffset(column * artwork.width / 3, row * artwork.height / 2),
                srcSize = IntSize(artwork.width / 3, artwork.height / 2)
            ),
            contentDescription = movie.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 7.dp, vertical = 5.dp)
        ) {
            Text(
                movie.title.uppercase(),
                color = White,
                fontSize = titleSize.sp,
                fontWeight = FontWeight.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BottomNavigation() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(67.dp)
            .background(Color(0xFF252735))
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavigationItem(Icons.Outlined.Home, "Home")
        NavigationItem(Icons.Outlined.Search, "Images")
        Box(
            modifier = Modifier.size(51.dp).clip(CircleShape).background(Accent),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.PlayCircle, contentDescription = "Videos", tint = White, modifier = Modifier.size(28.dp))
        }
        NavigationItem(Icons.Outlined.Download, "Download")
        NavigationItem(Icons.Outlined.Person, "Profile")
    }
}

@Composable
private fun NavigationItem(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label, tint = White, modifier = Modifier.size(23.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, color = White, fontSize = 10.sp)
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 760)
@Composable
private fun MovieHomeScreenPreview() {
    val previewState = remember { MovieHomeViewModel().uiState.value }
    InternShipProjTheme(darkTheme = true, dynamicColor = false) {
        MovieHomeContent(previewState, {}, {}, {}, {})
    }
}
