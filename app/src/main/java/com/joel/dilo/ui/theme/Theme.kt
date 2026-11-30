package com.joel.dilo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Pine,
    onPrimary = Color.White,
    primaryContainer = PineContainer,
    onPrimaryContainer = PineDeep,
    secondary = Sand,
    onSecondary = Color.White,
    secondaryContainer = PineContainer,
    onSecondaryContainer = PineDeep,
    tertiary = Sand,
    tertiaryContainer = Mist,
    onTertiaryContainer = Ink,
    background = Paper,
    onBackground = Ink,
    surface = PaperRaised,
    onSurface = Ink,
    surfaceVariant = Mist,
    onSurfaceVariant = InkMuted,
    surfaceContainer = Mist,
    surfaceContainerHigh = Mist,
    surfaceContainerLow = Paper,
    outline = Line,
    outlineVariant = LineSoft,
    inverseSurface = Ink,
    inverseOnSurface = Paper,
    inversePrimary = PineNight,
)

private val DarkColors = darkColorScheme(
    primary = PineNight,
    onPrimary = PineNightDeep,
    primaryContainer = PineNightContainer,
    onPrimaryContainer = PineNightOnContainer,
    secondary = SandNight,
    onSecondary = Night,
    secondaryContainer = PineNightContainer,
    onSecondaryContainer = PineNightOnContainer,
    tertiary = SandNight,
    tertiaryContainer = NightMist,
    onTertiaryContainer = NightInk,
    background = Night,
    onBackground = NightInk,
    surface = NightRaised,
    onSurface = NightInk,
    surfaceVariant = NightMist,
    onSurfaceVariant = NightInkMuted,
    surfaceContainer = NightMist,
    surfaceContainerHigh = NightMist,
    surfaceContainerLow = Night,
    outline = NightLine,
    outlineVariant = NightLineSoft,
    inverseSurface = NightInk,
    inverseOnSurface = Night,
    inversePrimary = Pine,
)

private val DiloShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

private val LocalTiles = staticCompositionLocalOf { LightTiles }

@Composable
@ReadOnlyComposable
fun tileColors(category: String?): TileColors {
    val tiles = LocalTiles.current
    return tiles[category] ?: TileColors(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.outline)
}

@Composable
fun DiloTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalTiles provides if (darkTheme) DarkTiles else LightTiles) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = DiloTypography,
            shapes = DiloShapes,
            content = content,
        )
    }
}
