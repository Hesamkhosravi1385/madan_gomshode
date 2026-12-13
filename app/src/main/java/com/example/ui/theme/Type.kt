package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Authentic multi-weight Persian Vazirmatn font family downloaded from
 * https://github.com/rastikerdar/vazirmatn (full 811-glyph Persian/Arabic + Latin set).
 * Each FontWeight maps to its dedicated true static weight file.
 */
val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold)
)

private val PersianLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

@Suppress("DEPRECATION")
private val PersianPlatformStyle = PlatformTextStyle(
    includeFontPadding = true
)

private fun persianTextStyle(
    fontWeight: FontWeight,
    fontSizeSp: Float,
    lineHeightSp: Float
) = TextStyle(
    fontFamily = VazirmatnFontFamily,
    fontWeight = fontWeight,
    fontSize = fontSizeSp.sp,
    lineHeight = lineHeightSp.sp,
    letterSpacing = 0.sp,
    lineHeightStyle = PersianLineHeightStyle,
    platformStyle = PersianPlatformStyle
)

val TempleTypography = Typography(
    displayLarge = persianTextStyle(FontWeight.ExtraBold, 32f, 52f),
    displayMedium = persianTextStyle(FontWeight.ExtraBold, 26f, 44f),
    displaySmall = persianTextStyle(FontWeight.Bold, 23f, 38f),
    headlineLarge = persianTextStyle(FontWeight.Bold, 22f, 36f),
    headlineMedium = persianTextStyle(FontWeight.Bold, 19f, 32f),
    headlineSmall = persianTextStyle(FontWeight.Bold, 17f, 29f),
    titleLarge = persianTextStyle(FontWeight.Bold, 16f, 28f),
    titleMedium = persianTextStyle(FontWeight.SemiBold, 15f, 26f),
    titleSmall = persianTextStyle(FontWeight.Medium, 13.5f, 23f),
    bodyLarge = persianTextStyle(FontWeight.Normal, 15f, 27f),
    bodyMedium = persianTextStyle(FontWeight.Normal, 13.5f, 24f),
    bodySmall = persianTextStyle(FontWeight.Normal, 12f, 22f),
    labelLarge = persianTextStyle(FontWeight.Bold, 14f, 23f),
    labelMedium = persianTextStyle(FontWeight.SemiBold, 12f, 20f),
    labelSmall = persianTextStyle(FontWeight.Medium, 11f, 18f)
)
