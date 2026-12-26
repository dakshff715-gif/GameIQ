package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GameIQDarkColorScheme = darkColorScheme(
    primary = CyberCyan,
    onPrimary = Color(0xFF041418),
    primaryContainer = Color(0xFF093A40),
    onPrimaryContainer = CyberCyan,
    secondary = NeonPurple,
    onSecondary = Color(0xFF140524),
    secondaryContainer = Color(0xFF2B124C),
    onSecondaryContainer = Color(0xFFE9D5FF),
    tertiary = ElectricBlue,
    onTertiary = Color(0xFF051329),
    tertiaryContainer = Color(0xFF0F254A),
    onTertiaryContainer = Color(0xFFBFDBFE),
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = GlassCardSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = GlassCardSurface,
    surfaceContainerHigh = GlassCardElevated,
    outline = GlassBorderSubtle,
    outlineVariant = Color(0xFF232B45),
    error = CrimsonAlert,
    onError = Color.White
)

private val GameIQShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GameIQTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GameIQDarkColorScheme,
        typography = GameIQTypography,
        shapes = GameIQShapes,
        content = content
    )
}
