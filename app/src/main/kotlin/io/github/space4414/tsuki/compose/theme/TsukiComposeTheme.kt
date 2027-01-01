package io.github.space4414.tsuki.compose.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Compose counterpart to Tsuki's existing View-based themes.
 *
 * This is intentionally a small bridge: legacy Activities keep using the
 * current AppCompat theme while newly migrated Compose surfaces opt in here.
 */
@Composable
fun TsukiComposeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFFB79CFF),
            onPrimary = Color(0xFF21143D),
            secondary = Color(0xFF4ADE80),
            onSecondary = Color(0xFF062B16),
            background = Color(0xFF0D0B14),
            onBackground = Color(0xFFF3EFFA),
            surface = Color(0xFF1A1726),
            onSurface = Color(0xFFF3EFFA),
            surfaceVariant = Color(0xFF242033),
            onSurfaceVariant = Color(0xFFCAC3D8),
            outline = Color(0xFF514A63),
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF7250B5),
            onPrimary = Color.White,
            secondary = Color(0xFF267A49),
            onSecondary = Color.White,
            background = Color(0xFFFAF8FF),
            onBackground = Color(0xFF1B1724),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF1B1724),
            surfaceVariant = Color(0xFFEDE7F7),
            onSurfaceVariant = Color(0xFF4D4659),
            outline = Color(0xFF80778D),
        )
    }

    MaterialTheme(
        colorScheme = colors,
        content = content,
    )
}
