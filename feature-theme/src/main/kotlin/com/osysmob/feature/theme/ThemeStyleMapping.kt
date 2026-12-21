package com.osysmob.feature.theme

import com.osysmob.core.data.theme.AccentChoice
import com.osysmob.core.data.theme.CornerChoice
import com.osysmob.core.data.theme.DensityChoice
import com.osysmob.core.data.theme.ThemeSettings
import com.osysmob.core.design.Accent
import com.osysmob.core.design.Accents
import com.osysmob.core.design.ThemeStyle

/** Turns the saved choices into design values. */
internal fun ThemeSettings.toStyle() = ThemeStyle(
    accent = accent.toAccent(),
    cornerScale =
        when (corners) {
            CornerChoice.SHARP -> SHARP_CORNERS
            CornerChoice.SOFT -> SOFT_CORNERS
            CornerChoice.ROUND -> 1f
        },
    spacingScale =
        when (density) {
            DensityChoice.COMPACT -> COMPACT_SPACING
            DensityChoice.COMFORTABLE -> 1f
            DensityChoice.SPACIOUS -> SPACIOUS_SPACING
        },
    wallpaperColors = wallpaperColors
)

internal fun AccentChoice.toAccent(): Accent = when (this) {
    AccentChoice.SEA_GLASS -> Accents.SeaGlass
    AccentChoice.CORAL -> Accents.Coral
    AccentChoice.IRIS -> Accents.Iris
    AccentChoice.MOSS -> Accents.Moss
    AccentChoice.AMBER -> Accents.Amber
}

private const val SHARP_CORNERS = 0.25f
private const val SOFT_CORNERS = 0.6f
private const val COMPACT_SPACING = 0.75f
private const val SPACIOUS_SPACING = 1.25f
