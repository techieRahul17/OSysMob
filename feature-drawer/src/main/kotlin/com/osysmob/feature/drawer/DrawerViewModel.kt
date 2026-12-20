package com.osysmob.feature.drawer

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osysmob.core.data.apps.AppRepository
import com.osysmob.core.data.apps.InstalledApp
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
internal class DrawerViewModel
@Inject
constructor(private val repository: AppRepository) : ViewModel() {
    /** Null until the first list has loaded. */
    val apps: StateFlow<List<InstalledApp>?> =
        repository.apps.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    suspend fun icon(app: InstalledApp): Bitmap? = repository.icon(app)

    fun open(app: InstalledApp): Boolean = repository.open(app)

    private companion object {
        /** Keeps the list alive while the screen rotates. */
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
