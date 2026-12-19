package com.osysmob.feature.home

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

/** Tells whether this app is the one Android opens when the user presses Home. */
fun interface DefaultHome {
    fun isThisApp(): Boolean
}

internal class AndroidDefaultHome(private val context: Context) : DefaultHome {
    override fun isThisApp(): Boolean {
        val pressHome = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        // When no default is set, Android returns its own chooser here, so the packages differ.
        val current = context.packageManager.resolveActivity(pressHome, PackageManager.MATCH_DEFAULT_ONLY)
        return current?.activityInfo?.packageName == context.packageName
    }
}
