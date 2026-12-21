package com.osysmob.core.data.dock

import android.content.Context
import android.graphics.Bitmap
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.osysmob.core.data.OSysMobDatabase
import com.osysmob.core.data.apps.AppId
import com.osysmob.core.data.apps.AppRepository
import com.osysmob.core.data.apps.InstalledApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomDockRepositoryTest {
    private val database =
        Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), OSysMobDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    private val installed = MutableStateFlow(listOf(PHONE, MESSAGES, BROWSER, CAMERA, NOTES, MAPS))
    private val defaultPackages = mutableListOf<String?>("phone", "messages", "browser", "camera")
    private val repository =
        RoomDockRepository(database, FakeApps(installed), DockDefaults { defaultPackages.getOrNull(it) })

    @After
    fun tearDown() = database.close()

    @Test
    fun `starts with the default apps`() = runTest {
        assertThat(dock()).containsExactly(PHONE, MESSAGES, BROWSER, CAMERA).inOrder()
    }

    @Test
    fun `leaves a slot empty when there is no default app`() = runTest {
        defaultPackages[1] = null
        defaultPackages[3] = "not.installed"

        assertThat(dock()).containsExactly(PHONE, null, BROWSER, null).inOrder()
    }

    @Test
    fun `removing an app empties its slot, and adding fills the first empty slot`() = runTest {
        repository.remove(MESSAGES)
        repository.remove(PHONE)
        assertThat(dock()).containsExactly(null, null, BROWSER, CAMERA).inOrder()

        assertThat(repository.add(NOTES)).isTrue()

        assertThat(dock()).containsExactly(NOTES, null, BROWSER, CAMERA).inOrder()
    }

    @Test
    fun `refuses an app when the dock is full`() = runTest {
        assertThat(repository.add(NOTES)).isFalse()

        assertThat(dock()).doesNotContain(NOTES)
    }

    @Test
    fun `adding an app that is already there changes nothing`() = runTest {
        assertThat(repository.add(BROWSER)).isTrue()

        assertThat(dock()).containsExactly(PHONE, MESSAGES, BROWSER, CAMERA).inOrder()
    }

    @Test
    fun `an emptied slot stays empty even if the default app changes`() = runTest {
        repository.remove(CAMERA)
        defaultPackages[3] = "maps"

        assertThat(dock()).containsExactly(PHONE, MESSAGES, BROWSER, null).inOrder()
    }

    @Test
    fun `a default app that the user also placed elsewhere shows only once`() = runTest {
        repository.remove(PHONE)
        repository.add(MAPS)

        defaultPackages[1] = "maps"

        assertThat(dock()).containsExactly(MAPS, null, BROWSER, CAMERA).inOrder()
    }

    @Test
    fun `an uninstalled app leaves an empty slot`() = runTest {
        repository.remove(PHONE)
        repository.add(NOTES)

        installed.value = installed.value - NOTES

        assertThat(dock()).containsExactly(null, MESSAGES, BROWSER, CAMERA).inOrder()
    }

    private suspend fun dock() = repository.dock.first()

    private class FakeApps(override val apps: MutableStateFlow<List<InstalledApp>>) : AppRepository {
        override suspend fun icon(app: InstalledApp): Bitmap? = null

        override fun open(app: InstalledApp) = true
    }

    private companion object {
        fun app(name: String) = InstalledApp(AppId(name, "$name.Main", profile = 0), name, revision = "1")

        val PHONE = app("phone")
        val MESSAGES = app("messages")
        val BROWSER = app("browser")
        val CAMERA = app("camera")
        val NOTES = app("notes")
        val MAPS = app("maps")
    }
}
