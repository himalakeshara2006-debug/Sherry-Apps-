package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.localization.AppLanguage

val CinzelFontFamily = FontFamily(
    Font(R.font.cinzel, FontWeight.Normal),
    Font(R.font.cinzel, FontWeight.Medium),
    Font(R.font.cinzel, FontWeight.SemiBold),
    Font(R.font.cinzel, FontWeight.Bold)
)

val JakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

// Full-glyph Sinhala display font for topics & headings (closest Unicode counterpart to FM Arjun)
@OptIn(ExperimentalTextApi::class)
val SinhalaTopicFontFamily = FontFamily(
    Font(
        resId = R.font.gemunu_libre,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.gemunu_libre,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.gemunu_libre,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    ),
    Font(
        resId = R.font.gemunu_libre,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(800))
    )
)

// Abhaya Libre: Full-glyph official Unicode release of FM Abhaya for Sinhala sentences & body text
val SinhalaBodyFontFamily = FontFamily(
    Font(R.font.abhaya_libre_regular, FontWeight.Normal),
    Font(R.font.abhaya_libre_medium, FontWeight.Medium),
    Font(R.font.abhaya_libre_semibold, FontWeight.SemiBold),
    Font(R.font.abhaya_libre_bold, FontWeight.Bold)
)

fun jahutaTypography(language: AppLanguage): Typography {
    val isSinhala = language == AppLanguage.SI
    val displayFamily = if (isSinhala) SinhalaTopicFontFamily else CinzelFontFamily
    val titleFamily = if (isSinhala) SinhalaTopicFontFamily else JakartaSansFontFamily
    val bodyFamily = if (isSinhala) SinhalaBodyFontFamily else JakartaSansFontFamily

    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            lineHeight = if (isSinhala) 46.sp else 42.sp,
            letterSpacing = if (isSinhala) 0.sp else 0.5.sp
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            lineHeight = if (isSinhala) 38.sp else 34.sp,
            letterSpacing = if (isSinhala) 0.sp else 0.4.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            lineHeight = if (isSinhala) 32.sp else 30.sp,
            letterSpacing = if (isSinhala) 0.sp else 0.2.sp
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (isSinhala) 20.sp else 19.sp,
            lineHeight = if (isSinhala) 28.sp else 26.sp,
            letterSpacing = if (isSinhala) 0.sp else 0.15.sp
        ),
        titleMedium = TextStyle(
            fontFamily = titleFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (isSinhala) 17.sp else 16.sp,
            lineHeight = if (isSinhala) 25.sp else 22.sp,
            letterSpacing = if (isSinhala) 0.sp else 0.15.sp
        ),
        titleSmall = TextStyle(
            fontFamily = titleFamily,
            fontWeight = FontWeight.Medium,
            fontSize = if (isSinhala) 15.sp else 14.sp,
            lineHeight = if (isSinhala) 22.sp else 20.sp,
            letterSpacing = if (isSinhala) 0.sp else 0.1.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (isSinhala) 16.sp else 15.sp,
            lineHeight = if (isSinhala) 26.sp else 23.sp,
            letterSpacing = if (isSinhala) 0.sp else 0.2.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (isSinhala) 14.5.sp else 13.5.sp,
            lineHeight = if (isSinhala) 23.sp else 20.sp,
            letterSpacing = if (isSinhala) 0.sp else 0.2.sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (isSinhala) 13.sp else 12.sp,
            lineHeight = if (isSinhala) 20.sp else 18.sp,
            letterSpacing = if (isSinhala) 0.sp else 0.25.sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (isSinhala) 14.sp else 13.sp,
            lineHeight = if (isSinhala) 20.sp else 18.sp,
            letterSpacing = if (isSinhala) 0.sp else 0.3.sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = if (isSinhala) 12.sp else 11.sp,
            lineHeight = if (isSinhala) 17.sp else 15.sp,
            letterSpacing = if (isSinhala) 0.sp else 0.3.sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = if (isSinhala) 11.sp else 10.sp,
            lineHeight = if (isSinhala) 15.sp else 14.sp,
            letterSpacing = if (isSinhala) 0.sp else 0.3.sp
        )
    )
}
