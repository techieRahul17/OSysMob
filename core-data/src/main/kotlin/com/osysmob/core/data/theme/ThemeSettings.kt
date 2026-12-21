package com.osysmob.core.data.theme

import kotlinx.coroutines.flow.Flow

/** The accents of the theme editor. The names are saved, so never rename or reuse one. */
enum class AccentChoice { SEA_GLASS, CORAL, IRIS, MOSS, AMBER }

/** How round corners are. The names are saved, so never rename or reuse one. */
enum class CornerChoice { SHARP, SOFT, ROUND }

/** How much room there is between elements. The names are saved, so never rename or reuse one. */
enum class DensityChoice { COMPACT, COMFORTABLE, SPACIOUS }

/** The user's choices in the theme editor. The defaults give the sea glass look. */
data class ThemeSettings(
    val accent: AccentChoice = AccentChoice.SEA_GLASS,
    val corners: CornerChoice = CornerChoice.ROUND,
    val density: DensityChoice = DensityChoice.COMFORTABLE,
    val wallpaperColors: Boolean = false
)

/** Saves the theme on the phone. Every change is saved at once. */
interface ThemeRepository {
    val settings: Flow<ThemeSettings>

    suspend fun update(change: (ThemeSettings) -> ThemeSettings)
}
