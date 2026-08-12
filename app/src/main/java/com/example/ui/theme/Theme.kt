package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FrostedColorScheme = darkColorScheme(
    primary = GlowBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0x333B82F6),
    onPrimaryContainer = Color.White,
    secondary = GlowCyan,
    onSecondary = Color.Black,
    secondaryContainer = Color(0x3306B6D4),
    onSecondaryContainer = Color.White,
    tertiary = GlowPurple,
    onTertiary = Color.White,
    background = FrostedDarkBg,
    onBackground = TextPrimary,
    surface = FrostedGlassCard,
    onSurface = TextPrimary,
    surfaceVariant = FrostedGlassSurface,
    onSurfaceVariant = TextSecondary,
    outline = FrostedGlassBorder,
    outlineVariant = FrostedGlassBorderBright,
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun ShopFlowTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FrostedColorScheme,
        typography = Typography,
        content = content
    )
}

