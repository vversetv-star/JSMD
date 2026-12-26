package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val JsmdColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = CosmicVoid,
    primaryContainer = DeepHeroBlue,
    onPrimaryContainer = TextPrimary,
    secondary = CrimsonRed,
    onSecondary = TextPrimary,
    secondaryContainer = DeepHeroRed,
    onSecondaryContainer = TextPrimary,
    tertiary = ShadowPurple,
    onTertiary = TextPrimary,
    tertiaryContainer = DeepShadowPurple,
    onTertiaryContainer = TextPrimary,
    background = CosmicBackground,
    onBackground = TextPrimary,
    surface = CosmicSurface,
    onSurface = TextPrimary,
    surfaceVariant = CosmicSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = CosmicVoid,
    surfaceContainerLow = CosmicBackground,
    surfaceContainer = CosmicSurface,
    surfaceContainerHigh = CosmicSurfaceElevated,
    surfaceContainerHighest = CosmicSurfaceHighlight,
    outline = CosmicBorder,
    outlineVariant = CosmicSurfaceHighlight
)

private val JsmdShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun JsmdTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JsmdColorScheme,
        typography = Typography,
        shapes = JsmdShapes,
        content = content
    )
}
