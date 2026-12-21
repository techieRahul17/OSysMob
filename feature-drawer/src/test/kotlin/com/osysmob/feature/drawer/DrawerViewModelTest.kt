package com.osysmob.feature.drawer

import android.graphics.Bitmap
import com.google.common.truth.Truth.assertThat
import com.osysmob.core.data.apps.AppRepository
import com.osysmob.core.data.apps.InstalledApp
import com.osysmob.core.data.dock.DockRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DrawerViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = FakeAppRepository()
    private val dock = FakeDock()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `has no list until apps are loaded, then follows changes`() = runTest(dispatcher) {
        val viewModel = DrawerViewModel(repository, dock)
        viewModel.state.launchIn(backgroundScope)
        assertThat(viewModel.state.value.apps).isNull()

        repository.apps.emit(apps("Chrome"))
        assertThat(viewModel.state.value.apps).isEqualTo(apps("Chrome"))

        repository.apps.emit(apps("Chrome", "Settings"))
        assertThat(viewModel.state.value.apps).isEqualTo(apps("Chrome", "Settings"))
    }

    @Test
    fun `passes on whether the app opened`() {
        val viewModel = DrawerViewModel(repository, dock)
        val app = apps("Chrome").single()

        assertThat(viewModel.open(app)).isTrue()
        repository.canOpen = false
        assertThat(viewModel.open(app)).isFalse()
    }

    @Test
    fun `adds an app to the dock and removes it again`() = runTest(dispatcher) {
        val viewModel = DrawerViewModel(repository, dock)
        viewModel.state.launchIn(backgroundScope)
        repository.apps.emit(apps("Chrome"))
        val chrome = apps("Chrome").single()

        assertThat(viewModel.toggleDock(chrome)).isTrue()
        assertThat(viewModel.state.value.dock).containsExactly(chrome.id)

        assertThat(viewModel.toggleDock(chrome)).isTrue()
        assertThat(viewModel.state.value.dock).isEmpty()
    }

    @Test
    fun `reports a full dock`() = runTest(dispatcher) {
        val viewModel = DrawerViewModel(repository, dock)
        viewModel.state.launchIn(backgroundScope)
        repository.apps.emit(apps("Chrome"))
        dock.dock.value = apps("A", "B", "C", "D")

        assertThat(viewModel.toggleDock(apps("Chrome").single())).isFalse()
    }

    private class FakeAppRepository : AppRepository {
        override val apps = MutableSharedFlow<List<InstalledApp>>()
        var canOpen = true

        override suspend fun icon(app: InstalledApp): Bitmap? = null

        override fun open(app: InstalledApp) = canOpen
    }

    private class FakeDock : DockRepository {
        override val dock = MutableStateFlow<List<InstalledApp?>>(List(DockRepository.SIZE) { null })

        override suspend fun add(app: InstalledApp): Boolean {
            val slot = dock.value.indexOf(null)
            if (slot < 0) return false
            dock.value = dock.value.toMutableList().also { it[slot] = app }
            return true
        }

        override suspend fun remove(app: InstalledApp) {
            dock.value = dock.value.map { if (it == app) null else it }
        }
    }
}
