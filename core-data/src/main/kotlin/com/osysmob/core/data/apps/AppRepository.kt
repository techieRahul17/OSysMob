package com.osysmob.core.data.apps

import android.graphics.Bitmap
import kotlinx.coroutines.flow.Flow

/** The apps installed on this phone. */
interface AppRepository {
    /** All apps sorted by name. Emits again when an app is installed, updated or removed. */
    val apps: Flow<List<InstalledApp>>

    /** The app's icon, or null if the app was removed in the meantime. */
    suspend fun icon(app: InstalledApp): Bitmap?

    /** Opens the app. Returns false if Android could not open it. */
    fun open(app: InstalledApp): Boolean
}
