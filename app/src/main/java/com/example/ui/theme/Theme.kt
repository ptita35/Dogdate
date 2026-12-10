package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = DogCoralPrimary,
    onPrimary = Color.White,
    primaryContainer = DarkModeCoralContainer,
    onPrimaryContainer = Color(0xFFFFDADB),
    secondary = Color(0xFF66BB6A),
    onSecondary = Color(0xFF0A290D),
    secondaryContainer = DarkModeTealContainer,
    onSecondaryContainer = Color(0xFFC8E6C9),
    tertiary = DogAmberTertiary,
    onTertiary = Color(0xFF2B1600),
    tertiaryContainer = DarkModeAmberContainer,
    onTertiaryContainer = Color(0xFFFFE0B2),
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onBackground = Color(0xFFF5F7FA),
    onSurface = Color(0xFFF5F7FA),
    onSurfaceVariant = Color(0xFFD0D6DE),
    outline = Color(0xFF6B737E),
    outlineVariant = Color(0xFF3E454F),
    errorContainer = Color(0xFF631D20),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val LightColorScheme = lightColorScheme(
    primary = DogCoralPrimary,
    onPrimary = Color.White,
    primaryContainer = DogCoralLight,
    onPrimaryContainer = OnPastelCoral,
    secondary = DogTealSecondary,
    onSecondary = Color.White,
    secondaryContainer = DogTealContainer,
    onSecondaryContainer = OnPastelTeal,
    tertiary = DogAmberTertiary,
    onTertiary = Color.White,
    tertiaryContainer = DogAmberLight,
    onTertiaryContainer = OnPastelAmber,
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
