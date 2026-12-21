package com.osysmob.feature.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osysmob.core.data.theme.ThemeRepository
import com.osysmob.core.data.theme.ThemeSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
internal class ThemeViewModel
@Inject
constructor(private val repository: ThemeRepository) : ViewModel() {
    /** Null until the saved choices have loaded. */
    val settings: StateFlow<ThemeSettings?> =
        repository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    /** Saves the change. Every screen shows it as soon as it is saved. */
    fun update(change: (ThemeSettings) -> ThemeSettings) {
        viewModelScope.launch { repository.update(change) }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
