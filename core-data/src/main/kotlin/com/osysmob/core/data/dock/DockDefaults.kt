package com.osysmob.core.data.dock

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.MediaStore
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** The app that a slot shows until the user changes it. */
internal fun interface DockDefaults {
    /** The package name of the default app for this slot, or null if there is none. */
    fun packageFor(slot: Int): String?
}

/** Phone, messages, browser and camera, as chosen in Android's default apps settings. */
internal class AndroidDockDefaults
@Inject
constructor(@param:ApplicationContext private val context: Context) :
    DockDefaults {
    override fun packageFor(slot: Int): String? {
        val intent = SLOT_INTENTS.getOrNull(slot)?.invoke() ?: return null
        val packageManager = context.packageManager
        val preferred = packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo
        // Without a default app, Android answers with its own chooser, so take the first app that can do it.
        return preferred?.packageName?.takeUnless { it == ANDROID }
            ?: packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
                .firstOrNull()
                ?.activityInfo
                ?.packageName
    }

    private companion object {
        const val ANDROID = "android"

        // Each of these intents is listed under <queries> in the manifest, so Android lets the app see them.
        val SLOT_INTENTS =
            listOf(
                { Intent(Intent.ACTION_DIAL) },
                { Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING) },
                { Intent(Intent.ACTION_VIEW, "https://".toUri()).addCategory(Intent.CATEGORY_BROWSABLE) },
                { Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA) }
            )
    }
}
