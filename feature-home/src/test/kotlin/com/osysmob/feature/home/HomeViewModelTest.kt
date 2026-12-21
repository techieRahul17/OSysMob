package com.osysmob.feature.home

import android.graphics.Bitmap
import com.google.common.truth.Truth.assertThat
import com.osysmob.core.data.apps.AppId
import com.osysmob.core.data.apps.AppRepository
import com.osysmob.core.data.apps.InstalledApp
import com.osysmob.core.data.dock.DockRepository
import com.osysmob.core.data.layout.CardType
import com.osysmob.core.data.layout.HomeCard
import com.osysmob.core.data.layout.HomeLayoutRepository
import com.osysmob.core.data.layout.HomePage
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
class HomeViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val layout = FakeLayout()
    private val dock = FakeDock()
    private val apps = FakeApps()
    private var isDefault = false

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `has no pages until the layout has loaded`() = runTest(dispatcher) {
        val viewModel = newViewModel()
        viewModel.state.launchIn(backgroundScope)
        assertThat(viewModel.state.value).isEqualTo(HomeUiState(isDefaultHome = false, pages = null))

        layout.pages.emit(PAGES)

        assertThat(viewModel.state.value).isEqualTo(HomeUiState(isDefaultHome = false, PAGES, DOCK))
    }

    @Test
    fun `refresh follows the home setting in both directions`() = runTest(dispatcher) {
        val viewModel = newViewModel()
        viewModel.state.launchIn(backgroundScope)
        layout.pages.emit(PAGES)

        isDefault = true
        viewModel.refresh()
        assertThat(viewModel.state.value.isDefaultHome).isTrue()

        isDefault = false
        viewModel.refresh()
        assertThat(viewModel.state.value.isDefaultHome).isFalse()
    }

    @Test
    fun `saves every change to the layout`() {
        val viewModel = newViewModel()

        viewModel.addPage()
        viewModel.addCard(pageId = 2, CardType.CLOCK)
        viewModel.removeCard(cardId = 1)
        viewModel.removePage(pageId = 1)

        assertThat(layout.changes)
            .containsExactly("add page", "add CLOCK to 2", "remove card 1", "remove page 1")
            .inOrder()
    }

    @Test
    fun `opens apps and removes them from the dock`() {
        val viewModel = newViewModel()
        val phone = DOCK.first()!!

        assertThat(viewModel.open(phone)).isTrue()
        viewModel.removeFromDock(phone)

        assertThat(apps.opened).containsExactly(phone)
        assertThat(dock.removed).containsExactly(phone)
    }

    private fun newViewModel() = HomeViewModel({ isDefault }, layout, dock, apps)

    private class FakeDock : DockRepository {
        override val dock = MutableStateFlow(DOCK)
        val removed = mutableListOf<InstalledApp>()

        override suspend fun add(app: InstalledApp) = false

        override suspend fun remove(app: InstalledApp) {
            removed += app
        }
    }

    private class FakeApps : AppRepository {
        override val apps = MutableStateFlow(DOCK.filterNotNull())
        val opened = mutableListOf<InstalledApp>()

        override suspend fun icon(app: InstalledApp): Bitmap? = null

        override fun open(app: InstalledApp): Boolean {
            opened += app
            return true
        }
    }

    private class FakeLayout : HomeLayoutRepository {
        override val pages = MutableSharedFlow<List<HomePage>>()
        val changes = mutableListOf<String>()

        override suspend fun addPage() {
            changes += "add page"
        }

        override suspend fun removePage(pageId: Long) {
            changes += "remove page $pageId"
        }

        override suspend fun addCard(pageId: Long, type: CardType) {
            changes += "add $type to $pageId"
        }

        override suspend fun removeCard(cardId: Long) {
            changes += "remove card $cardId"
        }
    }

    private companion object {
        val DOCK: List<InstalledApp?> = listOf(InstalledApp(AppId("phone", "Main", 0), "Phone", "1"), null, null, null)
        val PAGES = listOf(HomePage(id = 1, cards = listOf(HomeCard(id = 1, CardType.CLOCK))))
    }
}
