package com.osysmob.feature.drawer

import android.graphics.Bitmap
import com.google.common.truth.Truth.assertThat
import com.osysmob.core.data.apps.AppRepository
import com.osysmob.core.data.apps.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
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

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `has no list until apps are loaded, then follows changes`() = runTest(dispatcher) {
        val viewModel = DrawerViewModel(repository)
        viewModel.apps.launchIn(backgroundScope)
        assertThat(viewModel.apps.value).isNull()

        repository.apps.emit(apps("Chrome"))
        assertThat(viewModel.apps.value).isEqualTo(apps("Chrome"))

        repository.apps.emit(apps("Chrome", "Settings"))
        assertThat(viewModel.apps.value).isEqualTo(apps("Chrome", "Settings"))
    }

    @Test
    fun `passes on whether the app opened`() {
        val viewModel = DrawerViewModel(repository)
        val app = apps("Chrome").single()

        assertThat(viewModel.open(app)).isTrue()
        repository.canOpen = false
        assertThat(viewModel.open(app)).isFalse()
    }

    private class FakeAppRepository : AppRepository {
        override val apps = MutableSharedFlow<List<InstalledApp>>()
        var canOpen = true

        override suspend fun icon(app: InstalledApp): Bitmap? = null

        override fun open(app: InstalledApp) = canOpen
    }
}
