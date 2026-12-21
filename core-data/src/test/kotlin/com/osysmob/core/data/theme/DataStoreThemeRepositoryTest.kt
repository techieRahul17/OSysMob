package com.osysmob.core.data.theme

import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.PreferencesSerializer
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.common.truth.Truth.assertThat
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreThemeRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file by lazy { File(folder.root, "theme.preferences_pb") }
    private var scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var store = open()
    private var repository = DataStoreThemeRepository(store)

    @After
    fun tearDown() = scope.cancel()

    @Test
    fun `starts with the sea glass look`() = runTest {
        assertThat(repository.settings.first()).isEqualTo(ThemeSettings())
    }

    @Test
    fun `choices survive a restart`() = runTest {
        val chosen =
            ThemeSettings(AccentChoice.CORAL, CornerChoice.SHARP, DensityChoice.SPACIOUS, wallpaperColors = true)
        repository.update { chosen }

        restart()

        assertThat(repository.settings.first()).isEqualTo(chosen)
    }

    @Test
    fun `an update changes only what it names`() = runTest {
        repository.update { it.copy(accent = AccentChoice.MOSS) }
        repository.update { it.copy(density = DensityChoice.COMPACT) }

        assertThat(repository.settings.first())
            .isEqualTo(ThemeSettings(accent = AccentChoice.MOSS, density = DensityChoice.COMPACT))
    }

    @Test
    fun `an unknown saved value gives the default`() = runTest {
        store.edit { it[stringPreferencesKey("accent")] = "FROM_THE_FUTURE" }

        assertThat(repository.settings.first().accent).isEqualTo(AccentChoice.SEA_GLASS)
    }

    // Okio storage replaces the file safely on every system. The file storage used on phones cannot replace a file on
    // Windows, where these tests may run.
    private fun open() = PreferenceDataStoreFactory.create(
        storage = OkioStorage(FileSystem.SYSTEM, PreferencesSerializer) { file.toOkioPath() },
        scope = scope
    )

    /** Only one store may use a file at a time, so the old one stops first. */
    private fun restart() {
        scope.cancel()
        scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        store = open()
        repository = DataStoreThemeRepository(store)
    }
}
