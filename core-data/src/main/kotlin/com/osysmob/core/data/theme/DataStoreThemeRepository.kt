package com.osysmob.core.data.theme

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class DataStoreThemeRepository
@Inject
constructor(private val store: DataStore<Preferences>) :
    ThemeRepository {
    override val settings: Flow<ThemeSettings> = store.data.map { it.toSettings() }.distinctUntilChanged()

    override suspend fun update(change: (ThemeSettings) -> ThemeSettings) {
        store.edit { preferences ->
            val next = change(preferences.toSettings())
            preferences[ACCENT] = next.accent.name
            preferences[CORNERS] = next.corners.name
            preferences[DENSITY] = next.density.name
            preferences[WALLPAPER_COLORS] = next.wallpaperColors
        }
    }

    private fun Preferences.toSettings(): ThemeSettings {
        val defaults = ThemeSettings()
        return ThemeSettings(
            accent = this[ACCENT].toChoice(defaults.accent),
            corners = this[CORNERS].toChoice(defaults.corners),
            density = this[DENSITY].toChoice(defaults.density),
            wallpaperColors = this[WALLPAPER_COLORS] ?: defaults.wallpaperColors
        )
    }

    /** A value that this version does not know, for example after going back to an older version, gives the default. */
    private inline fun <reified T : Enum<T>> String?.toChoice(default: T): T =
        enumValues<T>().find { it.name == this } ?: default

    private companion object {
        val ACCENT = stringPreferencesKey("accent")
        val CORNERS = stringPreferencesKey("corners")
        val DENSITY = stringPreferencesKey("density")
        val WALLPAPER_COLORS = booleanPreferencesKey("wallpaper_colors")
    }
}
