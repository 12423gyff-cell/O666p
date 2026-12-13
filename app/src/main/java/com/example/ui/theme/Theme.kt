package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

val LocalIsDarkTheme = staticCompositionLocalOf { true }
val LocalColorHarmony = staticCompositionLocalOf { AppColorHarmony.ROYAL_NAVY_GOLD }

@Composable
fun HisnAlMuslimTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorHarmony: AppColorHarmony = AppColorHarmony.ROYAL_NAVY_GOLD,
    fontOption: AppFontOption = AppFontOption.UTHMANI,
    content: @Composable () -> Unit
) {
    val colorScheme = remember(darkTheme, colorHarmony) {
        if (darkTheme) {
            darkColorScheme(
                primary = colorHarmony.primaryDark,
                onPrimary = DeepNavy,
                primaryContainer = NavyElevated,
                onPrimaryContainer = colorHarmony.primaryDark,
                secondary = EmeraldLight,
                onSecondary = DeepNavy,
                secondaryContainer = NavyCard,
                onSecondaryContainer = WarmGold,
                tertiary = colorHarmony.accent,
                onTertiary = DeepNavy,
                background = DeepNavy,
                onBackground = SoftCreamText,
                surface = NavySurface,
                onSurface = SoftCreamText,
                surfaceVariant = NavyCard,
                onSurfaceVariant = SoftSlateText,
                outline = colorHarmony.accent.copy(alpha = 0.42f),
                outlineVariant = NavyElevated
            )
        } else {
            lightColorScheme(
                primary = colorHarmony.primaryLight,
                onPrimary = Color.White,
                primaryContainer = Color(0xFFEAE1CE),
                onPrimaryContainer = colorHarmony.primaryLight,
                secondary = EmeraldAccent,
                onSecondary = Color.White,
                secondaryContainer = ParchmentSurface,
                onSecondaryContainer = InkEspresso,
                tertiary = colorHarmony.accent,
                onTertiary = Color.White,
                background = ParchmentCream,
                onBackground = InkEspresso,
                surface = ParchmentSurface,
                onSurface = InkEspresso,
                surfaceVariant = ParchmentCard,
                onSurfaceVariant = InkMuted,
                outline = colorHarmony.primaryLight.copy(alpha = 0.30f),
                outlineVariant = Color(0xFFE3D9C5)
            )
        }
    }

    val typography = remember(fontOption) { buildAppTypography(fontOption) }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalIsDarkTheme provides darkTheme,
        LocalColorHarmony provides colorHarmony
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
