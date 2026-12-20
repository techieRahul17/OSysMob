package com.osysmob.core.data.apps

/**
 * Identifies one launcher entry. An app can have several entries, and the same app can be installed in both the
 * personal and the work profile, which [profile] tells apart.
 */
data class AppId(val packageName: String, val activityName: String, val profile: Long)

/** An app the user can open. [revision] changes whenever the app is updated, because its icon may change too. */
data class InstalledApp(val id: AppId, val label: String, val revision: String)
