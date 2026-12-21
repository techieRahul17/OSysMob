package com.osysmob.feature.theme

import com.google.common.truth.Truth.assertThat
import com.osysmob.core.data.theme.AccentChoice
import com.osysmob.core.data.theme.ThemeRepository
import com.osysmob.core.data.theme.ThemeSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class ThemeViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = FakeThemeRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `shows each saved change`() = runTest(dispatcher) {
        val viewModel = ThemeViewModel(repository)
        viewModel.settings.launchIn(backgroundScope)
        assertThat(viewModel.settings.value).isEqualTo(ThemeSettings())

        viewModel.update { it.copy(accent = AccentChoice.AMBER) }

        assertThat(viewModel.settings.value?.accent).isEqualTo(AccentChoice.AMBER)
        assertThat(repository.settings.value.accent).isEqualTo(AccentChoice.AMBER)
    }

    private class FakeThemeRepository : ThemeRepository {
        override val settings = MutableStateFlow(ThemeSettings())

        override suspend fun update(change: (ThemeSettings) -> ThemeSettings) {
            settings.value = change(settings.value)
        }
    }
}
