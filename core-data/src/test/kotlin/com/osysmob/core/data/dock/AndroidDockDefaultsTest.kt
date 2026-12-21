package com.osysmob.core.data.dock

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
class AndroidDockDefaultsTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val defaults = AndroidDockDefaults(context)

    @Test
    fun `finds the phone app`() {
        install("com.example.dialer", IntentFilter(Intent.ACTION_DIAL))

        assertThat(defaults.packageFor(0)).isEqualTo("com.example.dialer")
    }

    @Test
    fun `has no default when no app can handle the slot`() {
        assertThat(defaults.packageFor(3)).isNull()
    }

    @Test
    fun `has no default beyond the last slot`() {
        assertThat(defaults.packageFor(DockRepository.SIZE)).isNull()
    }

    private fun install(packageName: String, filter: IntentFilter) {
        filter.addCategory(Intent.CATEGORY_DEFAULT)
        val component = ComponentName(packageName, "$packageName.Main")
        shadowOf(context.packageManager).apply {
            addActivityIfNotPresent(component)
            addIntentFilterForActivity(component, filter)
        }
    }
}
