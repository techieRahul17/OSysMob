package com.osysmob.feature.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class HomeUiState(val isDefaultHome: Boolean)

internal class HomeViewModel(private val defaultHome: DefaultHome) : ViewModel() {
    private val mutableState = MutableStateFlow(readState())
    val state: StateFlow<HomeUiState> = mutableState.asStateFlow()

    /** Reads the setting again, because the user can change it outside the app. */
    fun refresh() {
        mutableState.value = readState()
    }

    private fun readState() = HomeUiState(isDefaultHome = defaultHome.isThisApp())
}
