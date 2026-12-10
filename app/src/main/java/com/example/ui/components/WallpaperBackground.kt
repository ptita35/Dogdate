package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R

enum class AppWallpaperStyle(
    val title: String,
    val emoji: String,
    val subtitle: String,
    @DrawableRes val drawableResId: Int?
) {
    PARC_ENSOLEILLE(
        title = "Parc ensoleillé",
        emoji = "🌳",
        subtitle = "Parc arboré lumineux (ambiance par défaut)",
        drawableResId = R.drawable.img_app_wallpaper
    ),
    FORET_BRETONNE(
        title = "Forêt bretonne",
        emoji = "🌲",
        subtitle = "Sous-bois doré, fougères et sentier calme",
        drawableResId = R.drawable.img_wallpaper_forest
    ),
    PLAGE(
        title = "Plage",
        emoji = "🏖️",
        subtitle = "Dunes bretonnes ensoleillées et bord de mer",
        drawableResId = R.drawable.img_wallpaper_beach
    ),
    MODE_EPURE(
        title = "Mode épuré",
        emoji = "✨",
        subtitle = "Dégradé doux sans image de fond",
        drawableResId = null
    );

    companion object {
        fun fromStorageKey(key: String?): AppWallpaperStyle {
            return entries.firstOrNull { it.name == key } ?: PARC_ENSOLEILLE
        }
    }
}

/**
 * Fond d'écran illustré Dogdate - France (4 ambiances au choix) avec voile adaptatif
 * pour garantir la lisibilité sans jamais afficher un fond noir uni.
 */
@Composable
fun DogDateWallpaperBackground(
    isDark: Boolean,
    wallpaperStyle: AppWallpaperStyle = AppWallpaperStyle.PARC_ENSOLEILLE,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        val resId = wallpaperStyle.drawableResId
        if (resId != null) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (isDark) {
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF1A2229).copy(alpha = 0.72f),
                                    Color(0xFF1E252D).copy(alpha = 0.78f),
                                    Color(0xFF181E24).copy(alpha = 0.84f)
                                )
                            )
                        } else {
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFFFCF8F4).copy(alpha = 0.72f),
                                    Color(0xFFFAF3EC).copy(alpha = 0.78f),
                                    Color(0xFFF5ECE3).copy(alpha = 0.82f)
                                )
                            )
                        }
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (isDark) {
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF1A232B),
                                    Color(0xFF1E2A32),
                                    Color(0xFF172026)
                                )
                            )
                        } else {
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFFFFF8F2),
                                    Color(0xFFF3F8F6),
                                    Color(0xFFFCF2EA)
                                )
                            )
                        }
                    )
            )
        }
        content()
    }
}
