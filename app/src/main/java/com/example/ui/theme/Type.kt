package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

enum class AppFontOption(
    val id: String,
    val arabicName: String,
    val previewSample: String
) {
    UTHMANI("uthmani", "الخط العثماني (الافتراضي)", "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"),
    AMIRI("amiri", "أميري الأصيل", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ"),
    KHALID_ART("khalid_art", "خالد آرت", "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ");

    companion object {
        fun fromId(id: String): AppFontOption = entries.firstOrNull { it.id == id } ?: UTHMANI
    }
}

val QuranUthmaniFontFamily = FontFamily(
    Font(R.font.quran_font, FontWeight.Light),
    Font(R.font.quran_font, FontWeight.Normal),
    Font(R.font.quran_font, FontWeight.Medium),
    Font(R.font.quran_font, FontWeight.SemiBold),
    Font(R.font.quran_font, FontWeight.Bold),
    Font(R.font.quran_font, FontWeight.ExtraBold)
)

val AmiriFontFamily = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_regular, FontWeight.Medium),
    Font(R.font.amiri_bold, FontWeight.SemiBold),
    Font(R.font.amiri_bold, FontWeight.Bold)
)

val KhalidArtFontFamily = FontFamily(
    Font(R.font.khalid_art_bold, FontWeight.Normal),
    Font(R.font.khalid_art_bold, FontWeight.Medium),
    Font(R.font.khalid_art_bold, FontWeight.SemiBold),
    Font(R.font.khalid_art_bold, FontWeight.Bold)
)

fun resolveFontPair(option: AppFontOption): Pair<FontFamily, FontFamily> = when (option) {
    AppFontOption.UTHMANI -> QuranUthmaniFontFamily to QuranUthmaniFontFamily
    AppFontOption.AMIRI -> AmiriFontFamily to AmiriFontFamily
    AppFontOption.KHALID_ART -> KhalidArtFontFamily to AmiriFontFamily
}

fun buildAppTypography(option: AppFontOption): Typography {
    val (displayFamily, bodyFamily) = resolveFontPair(option)
    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 38.sp,
            lineHeight = 52.sp
        ),
        displayMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = 42.sp
        ),
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 25.sp,
            lineHeight = 36.sp
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 23.sp,
            lineHeight = 34.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 31.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 29.sp
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            lineHeight = 29.sp
        ),
        titleMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 25.sp
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 22.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp,
            lineHeight = 33.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 26.sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 21.sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 21.sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 18.sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
    )
}
