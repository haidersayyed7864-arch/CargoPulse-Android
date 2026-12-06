package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavyContainer,
    onPrimaryContainer = OnNavyContainer,
    secondary = SaffronAccent,
    onSecondary = Color.White,
    secondaryContainer = SaffronSoft,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = EmeraldSuccess,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldSoft,
    onTertiaryContainer = Color(0xFF073B2A),
    background = CanvasLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceMutedLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight,
    outlineVariant = OutlineLight,
    error = CrimsonAlert,
    onError = Color.White,
    errorContainer = CrimsonSoft,
    onErrorContainer = Color(0xFF69120D)
)

private val DarkColorScheme = darkColorScheme(
    primary = NavyLightAccent,
    onPrimary = NavyDeep,
    primaryContainer = NavyDarkContainer,
    onPrimaryContainer = Color(0xFFD6E8FF),
    secondary = SaffronDarkAccent,
    onSecondary = Color(0xFF3E1800),
    secondaryContainer = SaffronDarkContainer,
    onSecondaryContainer = Color(0xFFFFDBC5),
    tertiary = Color(0xFF4CD4A5),
    onTertiary = Color(0xFF003827),
    tertiaryContainer = Color(0xFF0D4D38),
    onTertiaryContainer = Color(0xFFB7F6DF),
    background = CanvasDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceMutedDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = OutlineDark,
    outlineVariant = OutlineDark,
    error = Color(0xFFFF7A72),
    onError = Color(0xFF5B0B06),
    errorContainer = Color(0xFF5D1B17),
    onErrorContainer = Color(0xFFFFDAD6)
)

val CargoPulseShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun CargoPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CargoPulseTypography,
        shapes = CargoPulseShapes,
        content = content
    )
}
