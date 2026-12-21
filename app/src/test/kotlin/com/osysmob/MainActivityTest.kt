package com.osysmob

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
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

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `first start shows the saved layout with a clock`() {
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            .onFirst()
            .performCustomAccessibilityActionWithLabel("Edit home")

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
        compose.onNodeWithContentDescription("All apps").assertIsDisplayed()
    }

    @Test
    fun `swiping up opens the drawer and swiping down the command bar`() {
        compose.onRoot().performTouchInput { swipeUp() }
        compose.onNode(hasSetTextAction()).assertIsDisplayed()

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onRoot().performTouchInput { swipeDown() }
        compose.onNodeWithText("Type a command").assertIsDisplayed()

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithContentDescription("All apps").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `a theme choice is saved and shown at once`() {
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            .onFirst()
            .performCustomAccessibilityActionWithLabel("Edit home")
        compose.onNodeWithText("Theme").performClick()
        waitForText("Accent color")

        compose.onNodeWithContentDescription("Moss").performClick()

        // The choice goes to the saved settings and comes back from them.
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodes(hasContentDescription("Moss") and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Done").performClick()
        compose.onNodeWithText("Add page").assertIsDisplayed()
    }

    @Test
    fun `Back closes the drawer`() {
        openDrawer()

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }

        compose.onNodeWithContentDescription("All apps").assertIsDisplayed()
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
        compose.onNodeWithContentDescription("All apps").performClick()
        compose.onNode(hasSetTextAction()).assertIsDisplayed()
    }
}
