package com.kbzbank.internshipproj.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Text sizes used by the movie screens. Use sp so system font scaling is respected. */
object AppFontSize {
    val navigation = 10.sp
    val caption = 11.sp
    val eyebrow = 12.sp
    val metadata = 14.sp
    val compactBody = 15.sp
    val body = 16.sp
    val featuredPoster = 17.sp
    val sectionTitle = 20.sp
    val homeTitle = 22.sp
    val detailTitle = 28.sp
}

val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = AppFontSize.body,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = AppFontSize.body,
        lineHeight = 18.sp,
        letterSpacing = 0.5.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = AppFontSize.body,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)
