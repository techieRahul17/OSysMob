package com.osysmob.feature.home

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject

/** Tells whether this app is the one Android opens when the user presses Home. */
internal fun interface DefaultHome {
    fun isThisApp(): Boolean
}

internal class AndroidDefaultHome
@Inject
constructor(@param:ApplicationContext private val context: Context) :
    DefaultHome {
    override fun isThisApp(): Boolean {
        val pressHome = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        // When no default is set, Android returns its own chooser here, so the packages differ.
        val current = context.packageManager.resolveActivity(pressHome, PackageManager.MATCH_DEFAULT_ONLY)
        return current?.activityInfo?.packageName == context.packageName
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal interface HomeModule {
    @Binds
    fun defaultHome(implementation: AndroidDefaultHome): DefaultHome
}
