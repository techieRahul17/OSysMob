package com.osysmob

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

/** Protects what Android needs to accept the app as a home screen. */
@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val packageManager = context.packageManager

    @Test
    fun `pressing Home can open the app`() {
        val pressHome = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)

        val candidates = packageManager.queryIntentActivities(pressHome, PackageManager.MATCH_DEFAULT_ONLY)

        assertThat(candidates.map { it.activityInfo.name }).contains(MainActivity::class.java.name)
    }

    @Test
    fun `Home always returns to the same instance`() {
        val activity = packageManager.getActivityInfo(ComponentName(context, MainActivity::class.java), 0)

        assertThat(activity.launchMode).isEqualTo(ActivityInfo.LAUNCH_SINGLE_TASK)
    }

    @Test
    fun `app cannot use the network`() {
        val info = packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)

        assertThat(info.requestedPermissions.orEmpty().toList()).doesNotContain(Manifest.permission.INTERNET)
    }

    @Test
    fun `first start shows the saved layout with a clock`() {
        compose.onNodeWithText("Edit home").performClick()

        waitForText("Remove clock")
    }

    @Test
    fun `pressing Home closes the drawer`() {
        openDrawer()

        val pressHome = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        compose.runOnUiThread {
            InstrumentationRegistry.getInstrumentation().callActivityOnNewIntent(compose.activity, pressHome)
        }

        compose.onNode(hasSetTextAction()).assertDoesNotExist()
        compose.onNodeWithText("All apps").assertIsDisplayed()
    }

    @Test
    fun `Back closes the drawer`() {
        openDrawer()

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }

        compose.onNodeWithText("All apps").assertIsDisplayed()
        assertThat(compose.activity.isFinishing).isFalse()
    }

    @Test
    fun `setup button opens the home app setting`() {
        // Another launcher being the default is simulated by removing this app's home filter.
        shadowOf(packageManager).clearIntentFilterForActivity(ComponentName(context, MainActivity::class.java))
        compose.activityRule.scenario.recreate()

        waitForText("Choose home app")
        compose.onNodeWithText("Choose home app").performClick()

        val started = shadowOf(compose.activity).nextStartedActivity
        assertThat(started.action).isEqualTo(Settings.ACTION_HOME_SETTINGS)
    }

    /** The layout is read from the database in the background. */
    private fun waitForText(text: String) = compose.waitUntil(timeoutMillis = 10_000) {
        compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }

    private fun openDrawer() {
        compose.onNodeWithText("All apps").performClick()
        compose.onNode(hasSetTextAction()).assertIsDisplayed()
    }
}
