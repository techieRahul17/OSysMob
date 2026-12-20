package com.osysmob.core.data.apps

import android.content.ComponentName
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.os.Process
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowLooper

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class SystemAppRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val systemApps = shadowOf(context.getSystemService(LauncherApps::class.java))
    private val user = Process.myUserHandle()
    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = SystemAppRepository(context, dispatcher)

    @Test
    fun `lists apps by name and ignores upper and lower case`() = runTest(dispatcher) {
        install("Settings")
        install("chrome")
        install("Calendar")

        assertThat(repository.apps.first().map { it.label })
            .containsExactly("Calendar", "chrome", "Settings")
            .inOrder()
    }

    @Test
    fun `leaves itself out`() = runTest(dispatcher) {
        install("Settings")
        install("OSysMob", packageName = context.packageName)

        assertThat(repository.apps.first().map { it.label }).containsExactly("Settings")
    }

    @Test
    fun `updates the list when an app is installed`() = runTest(dispatcher) {
        install("Settings")
        var labels = emptyList<String>()
        repository.apps.onEach { apps -> labels = apps.map { it.label } }.launchIn(backgroundScope)

        install("Chrome")
        systemApps.notifyPackageAdded("com.example.chrome")
        ShadowLooper.idleMainLooper()

        assertThat(labels).containsExactly("Chrome", "Settings").inOrder()
    }

    @Test
    fun `reports failure for an app in a profile that no longer exists`() {
        val app = InstalledApp(AppId("com.example.gone", "Main", profile = 999), label = "Gone", revision = "1")

        assertThat(repository.open(app)).isFalse()
    }

    private fun install(label: String, packageName: String = "com.example.${label.lowercase()}") {
        val activity = mockk<LauncherActivityInfo>()
        every { activity.componentName } returns ComponentName(packageName, "$packageName.Main")
        every { activity.label } returns label
        every { activity.user } returns user
        every { activity.applicationInfo } returns ApplicationInfo().apply { sourceDir = "/data/app/$packageName" }
        systemApps.addActivity(user, activity)
    }
}
