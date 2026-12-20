package com.osysmob.feature.home

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal data class HomeUiState(val isDefaultHome: Boolean)

@HiltViewModel
internal class HomeViewModel
@Inject
constructor(private val defaultHome: DefaultHome) : ViewModel() {
    private val mutableState = MutableStateFlow(readState())
    val state: StateFlow<HomeUiState> = mutableState.asStateFlow()

    /** Reads the setting again, because the user can change it outside the app. */
    fun refresh() {
        mutableState.value = readState()
    }

    private fun readState() = HomeUiState(isDefaultHome = defaultHome.isThisApp())
}
