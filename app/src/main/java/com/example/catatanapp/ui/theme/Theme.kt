package com.example.catatanapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PinkPrimary,
    onPrimary = Color.White,
    primaryContainer = PinkContainer,
    onPrimaryContainer = TextDark,
    secondary = PinkSecondary,
    onSecondary = Color.White,
    background = BackgroundWhite,
    onBackground = TextDark,
    surface = SurfaceWhite,
    onSurface = TextDark,
    surfaceVariant = PinkContainer,
    onSurfaceVariant = TextVariant
)

@Composable
fun CatatanHarianTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}

/**
 * Alias untuk kompatibilitas mundur dengan nama tema lama.
 */
@Composable
fun CatatanKuliahTheme(
    content: @Composable () -> Unit
) {
    CatatanHarianTheme(content = content)
}
