package com.osysmob.feature.drawer

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osysmob.core.data.apps.AppId
import com.osysmob.core.data.apps.AppRepository
import com.osysmob.core.data.apps.InstalledApp
import com.osysmob.core.data.dock.DockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** [apps] is null until the first list has loaded. [dock] holds the apps that are in the dock. */
internal data class DrawerUiState(val apps: List<InstalledApp>?, val dock: Set<AppId> = emptySet())

@HiltViewModel
internal class DrawerViewModel
@Inject
constructor(
    private val repository: AppRepository,
    private val dockRepository: DockRepository
) : ViewModel() {
    val state: StateFlow<DrawerUiState> =
        combine(repository.apps, dockRepository.dock) { apps, dock ->
            DrawerUiState(apps, dock.mapNotNull { it?.id }.toSet())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DrawerUiState(apps = null))

    suspend fun icon(app: InstalledApp): Bitmap? = repository.icon(app)

    fun open(app: InstalledApp): Boolean = repository.open(app)

    /** Adds the app to the dock, or removes it if it is there. Returns false when the dock is full. */
    suspend fun toggleDock(app: InstalledApp): Boolean = if (app.id in state.value.dock) {
        dockRepository.remove(app)
        true
    } else {
        dockRepository.add(app)
    }

    private companion object {
        /** Keeps the list alive while the screen rotates. */
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
