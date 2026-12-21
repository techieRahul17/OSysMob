package com.osysmob.core.design

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** Every visual value of the shell. Changing one value here restyles all screens. */
@Immutable
data class DesignTokens(
    val color: ColorTokens = ColorTokens.Light,
    val type: TypeTokens = TypeTokens(),
    val shape: ShapeTokens = ShapeTokens(),
    val spacing: SpacingTokens = SpacingTokens(),
    val size: SizeTokens = SizeTokens()
)

@Immutable
data class ColorTokens(
    val isDark: Boolean,
    val background: Color,
    val text: Color,
    /** Less important text and icons. */
    val mutedText: Color,
    /** The surface of a card on top of [background]. */
    val card: Color,
    /** The main action on a screen, and anything active. */
    val accent: Color,
    val onAccent: Color,
    /** Borders of input fields. */
    val outline: Color
) {
    companion object {
        val Light =
            ColorTokens(
                isDark = false,
                // Sea glass: cool, quiet tones that leave the accent for the one main action.
                background = Color(0xFFE6EDEE),
                text = Color(0xFF0D2B30),
                mutedText = Color(0xFF3F5A5E),
                card = Color(0xFFF7FAFA),
                accent = Color(0xFF0B6B68),
                onAccent = Color(0xFFF7FAFA),
                outline = Color(0xFF657F81)
            )

        val Dark =
            ColorTokens(
                isDark = true,
                // The same sea at night.
                background = Color(0xFF0E2226),
                text = Color(0xFFE4F0EF),
                mutedText = Color(0xFFA3BDBB),
                card = Color(0xFF17343A),
                accent = Color(0xFF7ED6C8),
                onAccent = Color(0xFF0E2226),
                outline = Color(0xFF7C9996)
            )
    }
}

@Immutable
data class TypeTokens(
    /** The time on the home screen: the one large element of the shell. */
    val display: TextStyle =
        TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Thin,
            fontSize = 120.sp,
            lineHeight = 112.sp,
            letterSpacing = (-0.04).em,
            // Digits of equal width, so the time does not shift when it changes.
            fontFeatureSettings = "tnum"
        ),
    /** The name of a screen. */
    val title: TextStyle = Defaults.headlineMedium.tight(),
    /** The name of a card or section. */
    val heading: TextStyle = Defaults.titleLarge.tight(),
    val body: TextStyle = Defaults.bodyLarge,
    /** Text on buttons. */
    val action: TextStyle = Defaults.titleMedium,
    /** App names. Narrow letters keep long names on one line. */
    val label: TextStyle =
        Defaults.labelLarge.copy(fontFamily = FontFamily(Font(DeviceFontFamilyName("sans-serif-condensed"))))
) {
    private companion object {
        val Defaults = Typography()

        fun TextStyle.tight() = copy(fontWeight = FontWeight.Medium, letterSpacing = (-0.01).em)
    }
}

@Immutable
data class ShapeTokens(
    /** Cards and dialogs. */
    val card: CornerBasedShape = RoundedCornerShape(CARD),
    /** Items in a list or grid. */
    val item: CornerBasedShape = RoundedCornerShape(ITEM),
    /** Buttons and input fields. */
    val control: CornerBasedShape = RoundedCornerShape(CONTROL),
    /** The dock and other panels at the edge of the screen. */
    val panel: CornerBasedShape = RoundedCornerShape(PANEL)
) {
    companion object {
        private val CARD = 24.dp
        private val ITEM = 16.dp
        private val CONTROL = 28.dp
        private val PANEL = 32.dp

        /** Every corner radius multiplied by [scale]. */
        fun scaled(scale: Float) = ShapeTokens(
            card = RoundedCornerShape(CARD * scale),
            item = RoundedCornerShape(ITEM * scale),
            control = RoundedCornerShape(CONTROL * scale),
            panel = RoundedCornerShape(PANEL * scale)
        )
    }
}

/** Distances between elements, from smallest to largest. */
@Immutable
data class SpacingTokens(
    val xs: Dp = 4.dp,
    val s: Dp = 8.dp,
    val m: Dp = 16.dp,
    val l: Dp = 24.dp,
    val xl: Dp = 32.dp
) {
    /** Every distance multiplied by [scale]. */
    fun scaled(scale: Float) = SpacingTokens(xs * scale, s * scale, m * scale, l * scale, xl * scale)
}

@Immutable
data class SizeTokens(
    /** The smallest size that is easy to tap. Do not go below 48 dp. */
    val touchTarget: Dp = 48.dp,
    val appIcon: Dp = 48.dp,
    /** A dot that stands for one home page. */
    val pageDot: Dp = 8.dp,
    /** Thin outlines, such as an empty space in the dock. */
    val line: Dp = 1.dp,
    /** The ring around a chosen option, such as the current accent. */
    val ring: Dp = 3.dp,
    /** How far a finger must travel to count as a swipe. */
    val swipe: Dp = 96.dp,
    /** The narrowest column in the app drawer at normal font size. */
    val appColumn: Dp = 80.dp
)
