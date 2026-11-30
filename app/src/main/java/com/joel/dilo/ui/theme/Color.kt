package com.joel.dilo.ui.theme

import androidx.compose.ui.graphics.Color

val Pine = Color(0xFF1F5A4C)
val PineDeep = Color(0xFF0B2A22)
val PineContainer = Color(0xFFD5E9E0)
val Paper = Color(0xFFF6F4EF)
val PaperRaised = Color(0xFFFFFFFF)
val Mist = Color(0xFFEAE6DE)
val Ink = Color(0xFF181917)
val InkMuted = Color(0xFF55534E)
val Line = Color(0xFFBDB7AC)
val LineSoft = Color(0xFFDAD5CB)
val Sand = Color(0xFF9A6A1E)

val PineNight = Color(0xFF8FD0BA)
val PineNightDeep = Color(0xFF062219)
val PineNightContainer = Color(0xFF1C4136)
val PineNightOnContainer = Color(0xFFD3F0E4)
val Night = Color(0xFF111312)
val NightRaised = Color(0xFF1B1E1C)
val NightMist = Color(0xFF262A28)
val NightInk = Color(0xFFF0EEE9)
val NightInkMuted = Color(0xFFB4B9B5)
val NightLine = Color(0xFF4A514D)
val NightLineSoft = Color(0xFF323834)
val SandNight = Color(0xFFE6BD73)

data class TileColors(val container: Color, val accent: Color)

val LightTiles = mapOf(
    "social" to TileColors(Color(0xFFFFE3EC), Color(0xFFD6336C)),
    "personas" to TileColors(Color(0xFFFFF2C2), Color(0xFFC99400)),
    "acciones" to TileColors(Color(0xFFDDF4E0), Color(0xFF2F9E44)),
    "sentir" to TileColors(Color(0xFFDDEBFF), Color(0xFF1C7ED6)),
    "cuerpo" to TileColors(Color(0xFFFFE4D8), Color(0xFFE8590C)),
    "comida" to TileColors(Color(0xFFFFEDD1), Color(0xFFE67700)),
    "cosas" to TileColors(Color(0xFFEEE5FF), Color(0xFF7048E8)),
    "lugares" to TileColors(Color(0xFFD6F4EE), Color(0xFF0C8599)),
    "tiempo" to TileColors(Color(0xFFE3E7FF), Color(0xFF4263EB)),
    "preguntas" to TileColors(Color(0xFFEDEBE6), Color(0xFF5C5A55)),
)

val DarkTiles = mapOf(
    "social" to TileColors(Color(0xFF3B2029), Color(0xFFFF8FB3)),
    "personas" to TileColors(Color(0xFF37301A), Color(0xFFFFD966)),
    "acciones" to TileColors(Color(0xFF1D3322), Color(0xFF7EDC8E)),
    "sentir" to TileColors(Color(0xFF1C2B40), Color(0xFF8CC2FF)),
    "cuerpo" to TileColors(Color(0xFF3D261C), Color(0xFFFFA27A)),
    "comida" to TileColors(Color(0xFF3A2C17), Color(0xFFFFC266)),
    "cosas" to TileColors(Color(0xFF2B2440), Color(0xFFB9A2FF)),
    "lugares" to TileColors(Color(0xFF173533), Color(0xFF6FD6C8)),
    "tiempo" to TileColors(Color(0xFF20253F), Color(0xFF9DAEFF)),
    "preguntas" to TileColors(Color(0xFF2A2A28), Color(0xFFC8C5BE)),
)
