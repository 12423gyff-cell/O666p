package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.ui.theme.AppWallpaper
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.LocalIsDarkTheme

@Composable
fun WallpaperBackdrop(
    wallpaper: AppWallpaper,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalAppPalette.current
    val isDark = LocalIsDarkTheme.current

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = wallpaper.drawableRes),
            contentDescription = wallpaper.arabicName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Refined glass scrim: keeps the 2K wallpaper vivid & recognizable while preserving crisp contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isDark) {
                        Brush.verticalGradient(
                            colors = listOf(
                                palette.scrimTintDark.copy(alpha = 0.52f),
                                palette.scrimTintDark.copy(alpha = 0.34f),
                                palette.scrimTintDark.copy(alpha = 0.62f)
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                palette.scrimTintLight.copy(alpha = 0.58f),
                                palette.scrimTintLight.copy(alpha = 0.42f),
                                palette.scrimTintLight.copy(alpha = 0.66f)
                            )
                        )
                    }
                )
        )
        content()
    }
}
