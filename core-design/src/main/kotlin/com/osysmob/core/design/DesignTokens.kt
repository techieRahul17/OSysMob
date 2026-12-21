package com.osysmob.core.design

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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
                background = Color(0xFFF7F5F0),
                text = Color(0xFF14213D),
                mutedText = Color(0xFF4A5468),
                card = Color(0xFFFFFFFF),
                accent = Color(0xFF14213D),
                onAccent = Color(0xFFF7F5F0),
                outline = Color(0xFF6B7488)
            )

        val Dark =
            ColorTokens(
                isDark = true,
                background = Color(0xFF0D1526),
                text = Color(0xFFF7F5F0),
                mutedText = Color(0xFFB8C0D0),
                card = Color(0xFF1B2740),
                accent = Color(0xFFFCA311),
                onAccent = Color(0xFF14213D),
                outline = Color(0xFF8A94A8)
            )
    }
}

@Immutable
data class TypeTokens(
    /** Large figures, such as the time on the clock card. */
    val display: TextStyle = Defaults.displayLarge,
    /** The name of a screen. */
    val title: TextStyle = Defaults.headlineMedium,
    /** The name of a card or section. */
    val heading: TextStyle = Defaults.titleLarge,
    val body: TextStyle = Defaults.bodyLarge,
    /** Text on buttons. */
    val action: TextStyle = Defaults.titleMedium,
    /** Short text under an icon. */
    val label: TextStyle = Defaults.labelMedium
) {
    private companion object {
        val Defaults = Typography()
    }
}

@Immutable
data class ShapeTokens(
    /** Cards and dialogs. */
    val card: CornerBasedShape = RoundedCornerShape(12.dp),
    /** Items in a list or grid. */
    val item: CornerBasedShape = RoundedCornerShape(16.dp),
    /** Buttons and input fields. */
    val control: CornerBasedShape = RoundedCornerShape(28.dp)
)

/** Distances between elements, from smallest to largest. */
@Immutable
data class SpacingTokens(val xs: Dp = 4.dp, val s: Dp = 8.dp, val m: Dp = 16.dp, val l: Dp = 24.dp, val xl: Dp = 32.dp)

@Immutable
data class SizeTokens(
    /** The smallest size that is easy to tap. Do not go below 48 dp. */
    val touchTarget: Dp = 48.dp,
    val appIcon: Dp = 48.dp,
    /** A dot that stands for one home page. */
    val pageDot: Dp = 8.dp,
    /** The narrowest column in the app drawer at normal font size. */
    val appColumn: Dp = 80.dp
)
