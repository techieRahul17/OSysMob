package com.osysmob.core.design

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** An accent color for light and for dark backgrounds, each with the color of text on top of it. */
@Immutable
data class Accent(val light: Color, val onLight: Color, val dark: Color, val onDark: Color)

/** The accents the user can choose. Each one is tested to be readable on the light and the dark background. */
object Accents {
    private val Foam = Color(0xFFF7FAFA)
    private val Night = Color(0xFF0E2226)

    val SeaGlass = Accent(light = Color(0xFF0B6B68), onLight = Foam, dark = Color(0xFF7ED6C8), onDark = Night)
    val Coral = Accent(light = Color(0xFFB23A2E), onLight = Foam, dark = Color(0xFFFF9E8A), onDark = Night)
    val Iris = Accent(light = Color(0xFF4B4FB8), onLight = Foam, dark = Color(0xFFAEB2FF), onDark = Night)
    val Moss = Accent(light = Color(0xFF3D6B1F), onLight = Foam, dark = Color(0xFFA8D67E), onDark = Night)
    val Amber = Accent(light = Color(0xFF8A5A00), onLight = Foam, dark = Color(0xFFF4B740), onDark = Night)

    val all = listOf(SeaGlass, Coral, Iris, Moss, Amber)
}

/** The choices of the theme editor. The defaults give the sea glass look. */
@Immutable
data class ThemeStyle(
    val accent: Accent = Accents.SeaGlass,
    /** Multiplies every corner radius. Smaller values make corners sharper. */
    val cornerScale: Float = 1f,
    /** Multiplies every distance between elements. Touch targets keep their size. */
    val spacingScale: Float = 1f,
    /** Takes the colors from the wallpaper instead, on Android 12 and newer. */
    val wallpaperColors: Boolean = false
)

/** The same colors with another accent. */
fun ColorTokens.withAccent(accent: Accent): ColorTokens = if (isDark) {
    copy(accent = accent.dark, onAccent = accent.onDark)
} else {
    copy(accent = accent.light, onAccent = accent.onLight)
}
