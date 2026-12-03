package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = DogCoralPrimary,
    onPrimary = Color.White,
    primaryContainer = DogCoralDark,
    onPrimaryContainer = Color.White,
    secondary = DogTealSecondary,
    onSecondary = Color.White,
    secondaryContainer = DogTealDark,
    onSecondaryContainer = Color.White,
    tertiary = DogAmberTertiary,
    onTertiary = Color.White,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFC8C0BA),
    outline = Color(0xFF5C534E),
    outlineVariant = Color(0xFF3B3532),
    errorContainer = Color(0xFF5E1B1B),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val LightColorScheme = lightColorScheme(
    primary = DogCoralPrimary,
    onPrimary = Color.White,
    primaryContainer = DogCoralLight,
    onPrimaryContainer = DogCoralDark,
    secondary = DogTealSecondary,
    onSecondary = Color.White,
    secondaryContainer = DogTealContainer,
    onSecondaryContainer = DogTealDark,
    tertiary = DogAmberTertiary,
    onTertiary = Color.White,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    onBackground = NeutralDark,
    onSurface = NeutralDark,
    onSurfaceVariant = NeutralMedium,
    outline = NeutralMedium.copy(alpha = 0.45f),
    outlineVariant = CardBorder,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

val DogDateShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep distinctive brand identity vibrant
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = DogDateShapes,
        content = content
    )
}
