package com.osysmob.core.data.dock

import com.osysmob.core.data.apps.InstalledApp
import kotlinx.coroutines.flow.Flow

/** The apps at the bottom of the home screen, always within reach of a thumb. */
interface DockRepository {
    /** The slots from left to right. Null is an empty slot. */
    val dock: Flow<List<InstalledApp?>>

    /** Puts the app in the first empty slot. Returns false when the dock is full. */
    suspend fun add(app: InstalledApp): Boolean

    /** Empties every slot that holds the app. */
    suspend fun remove(app: InstalledApp)

    companion object {
        const val SIZE = 4
    }
}
