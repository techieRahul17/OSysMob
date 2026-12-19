package com.osysmob.feature.home

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class HomeViewModelTest {
    private var isDefault = false
    private val viewModel = HomeViewModel { isDefault }

    @Test
    fun `starts with the current home setting`() {
        assertThat(viewModel.state.value.isDefaultHome).isFalse()
    }

    @Test
    fun `refresh notices that the user chose this app`() {
        isDefault = true

        viewModel.refresh()

        assertThat(viewModel.state.value.isDefaultHome).isTrue()
    }

    @Test
    fun `refresh notices that the user switched to another app`() {
        isDefault = true
        viewModel.refresh()
        isDefault = false

        viewModel.refresh()

        assertThat(viewModel.state.value.isDefaultHome).isFalse()
    }
}
