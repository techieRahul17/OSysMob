package com.osysmob.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osysmob.core.data.layout.CardType
import com.osysmob.core.data.layout.HomeLayoutRepository
import com.osysmob.core.data.layout.HomePage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** [pages] is null until the saved layout has loaded. */
internal data class HomeUiState(val isDefaultHome: Boolean, val pages: List<HomePage>?)

@HiltViewModel
internal class HomeViewModel
@Inject
constructor(
    private val defaultHome: DefaultHome,
    private val layout: HomeLayoutRepository
) : ViewModel() {
    private val isDefaultHome = MutableStateFlow(defaultHome.isThisApp())

    val state: StateFlow<HomeUiState> =
        combine(isDefaultHome, layout.pages, ::HomeUiState)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                HomeUiState(isDefaultHome.value, pages = null)
            )

    /** Reads the setting again, because the user can change it outside the app. */
    fun refresh() {
        isDefaultHome.value = defaultHome.isThisApp()
    }

    fun addPage() {
        viewModelScope.launch { layout.addPage() }
    }

    fun removePage(pageId: Long) {
        viewModelScope.launch { layout.removePage(pageId) }
    }

    fun addCard(pageId: Long, type: CardType) {
        viewModelScope.launch { layout.addCard(pageId, type) }
    }

    fun removeCard(cardId: Long) {
        viewModelScope.launch { layout.removeCard(cardId) }
    }

    private companion object {
        /** Keeps the layout loaded while the screen rotates. */
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
