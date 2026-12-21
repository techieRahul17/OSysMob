package com.osysmob.feature.home

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osysmob.core.data.apps.AppRepository
import com.osysmob.core.data.apps.InstalledApp
import com.osysmob.core.data.dock.DockRepository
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

/** [pages] and [dock] are null until they have loaded. In [dock], null is an empty slot. */
internal data class HomeUiState(
    val isDefaultHome: Boolean,
    val pages: List<HomePage>?,
    val dock: List<InstalledApp?>? = null
)

@HiltViewModel
internal class HomeViewModel
@Inject
constructor(
    private val defaultHome: DefaultHome,
    private val layout: HomeLayoutRepository,
    private val dock: DockRepository,
    private val apps: AppRepository
) : ViewModel() {
    private val isDefaultHome = MutableStateFlow(defaultHome.isThisApp())

    val state: StateFlow<HomeUiState> =
        combine(isDefaultHome, layout.pages, dock.dock, ::HomeUiState)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                HomeUiState(isDefaultHome.value, pages = null)
            )

    /** Reads the setting again, because the user can change it outside the app. */
    fun refresh() {
        isDefaultHome.value = defaultHome.isThisApp()
    }

    suspend fun icon(app: InstalledApp): Bitmap? = apps.icon(app)

    fun open(app: InstalledApp): Boolean = apps.open(app)

    fun removeFromDock(app: InstalledApp) {
        viewModelScope.launch { dock.remove(app) }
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
