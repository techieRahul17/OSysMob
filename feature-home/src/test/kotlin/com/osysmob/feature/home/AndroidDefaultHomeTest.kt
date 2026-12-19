package com.osysmob.feature.home

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

@RunWith(AndroidJUnit4::class)
class AndroidDefaultHomeTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val defaultHome = AndroidDefaultHome(context)

    @Test
    fun `is false when no home app is installed`() {
        assertThat(defaultHome.isThisApp()).isFalse()
    }

    @Test
    fun `is false when another app is the home screen`() {
        installHomeApp(packageName = "com.example.otherlauncher")

        assertThat(defaultHome.isThisApp()).isFalse()
    }

    @Test
    fun `is true when this app is the home screen`() {
        installHomeApp(packageName = context.packageName)

        assertThat(defaultHome.isThisApp()).isTrue()
    }

    private fun installHomeApp(packageName: String) {
        val activity = ComponentName(packageName, "$packageName.Home")
        val homeFilter =
            IntentFilter(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addCategory(Intent.CATEGORY_DEFAULT)
            }
        shadowOf(context.packageManager).run {
            addActivityIfNotPresent(activity)
            addIntentFilterForActivity(activity, homeFilter)
        }
    }
}
