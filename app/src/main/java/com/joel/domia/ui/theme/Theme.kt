package com.joel.domia.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.joel.domia.suggestion.WordKind

@Immutable
data class WordKindPalette(val noun: Color, val adjective: Color, val verb: Color, val link: Color) {
    fun colorFor(kind: WordKind): Color = when (kind) {
        WordKind.NOUN -> noun
        WordKind.ADJECTIVE -> adjective
        WordKind.VERB -> verb
        WordKind.LINK -> link
    }
}

private val LightPalette = WordKindPalette(noun = Pine, adjective = Sand, verb = Color(0xFF5865B8), link = Color(0xFFB3AEA4))
private val DarkPalette = WordKindPalette(noun = PineNight, adjective = SandNight, verb = Color(0xFF9EA8E8), link = Color(0xFF5D635F))

val LocalWordKindPalette = staticCompositionLocalOf { LightPalette }

private val LightColors = lightColorScheme(
    primary = Pine,
    onPrimary = Color.White,
    primaryContainer = PineContainer,
    onPrimaryContainer = PineDeep,
    secondary = Sand,
    onSecondary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = PaperRaised,
    onSurface = Ink,
    surfaceVariant = Mist,
    onSurfaceVariant = InkMuted,
    surfaceContainer = Mist,
    surfaceContainerHigh = Mist,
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
    background = Night,
    onBackground = NightInk,
    surface = NightRaised,
    onSurface = NightInk,
    surfaceVariant = NightMist,
    onSurfaceVariant = NightInkMuted,
    surfaceContainer = NightMist,
    surfaceContainerHigh = NightMist,
    outline = NightLine,
    outlineVariant = NightLineSoft,
    inverseSurface = NightInk,
    inverseOnSurface = Night,
    inversePrimary = Pine,
)

private val DomiaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(22.dp),
)

@Composable
fun DomiaTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalWordKindPalette provides if (darkTheme) DarkPalette else LightPalette) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = DomiaTypography,
            shapes = DomiaShapes,
            content = content,
        )
    }
}
