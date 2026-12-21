package com.osysmob.feature.home

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import com.osysmob.core.data.apps.AppId
import com.osysmob.core.data.apps.InstalledApp
import com.osysmob.core.data.layout.CardType
import com.osysmob.core.data.layout.HomeCard
import com.osysmob.core.data.layout.HomePage
import com.osysmob.core.design.OSysMobTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var pages by mutableStateOf<List<HomePage>?>(listOf(CLOCK_PAGE))
    private val done = mutableListOf<String>()

    @Test
    fun `offers setup while another app is the home screen`() {
        show(isDefaultHome = false)

        compose.onNodeWithText(SETUP_BUTTON).assertHeightIsAtLeast(48.dp).performClick()

        assertThat(done).containsExactly("choose home app")
    }

    @Test
    fun `hides setup once this app is the home screen`() {
        show()

        compose.onNodeWithText(SETUP_BUTTON).assertDoesNotExist()
    }

    @Test
    fun `setup stays reachable at 200 percent font size`() {
        show(isDefaultHome = false, fontScale = 2f)

        compose.onNodeWithText(SETUP_BUTTON).performScrollTo().assertIsDisplayed().performClick()

        assertThat(done).containsExactly("choose home app")
    }

    @Test
    fun `All apps opens the drawer, even before the layout has loaded`() {
        pages = null
        show()

        compose.onNodeWithContentDescription("All apps").assertHeightIsAtLeast(48.dp).performClick()

        assertThat(done).containsExactly("open drawer")
    }

    @Test
    fun `swiping up opens the drawer and swiping down the command bar`() {
        show()

        compose.onRoot().performTouchInput { swipeUp() }
        compose.onRoot().performTouchInput { swipeDown() }

        assertThat(done).containsExactly("open drawer", "open command bar").inOrder()
    }

    @Test
    fun `swipes still work at 200 percent font size, when the page scrolls`() {
        show(isDefaultHome = false, fontScale = 2f)

        compose.onRoot().performTouchInput { swipeDown() }

        assertThat(done).containsExactly("open command bar")
    }

    @Test
    fun `the dock opens its apps and offers to remove them`() {
        show()

        compose.onNodeWithContentDescription("Phone").assertHeightIsAtLeast(48.dp).performClick()
        compose.onNodeWithContentDescription("Phone").performTouchInput { longClick() }
        compose.onNodeWithText("Remove from dock").performClick()

        assertThat(done).containsExactly("open Phone", "remove Phone").inOrder()
    }

    @Test
    fun `an empty dock space leads to all apps`() {
        show()

        compose.onNodeWithContentDescription("Empty dock space", substring = true).performClick()

        assertThat(done).containsExactly("open drawer")
    }

    @Test
    fun `swiping between pages, and Home returns to the first`() {
        pages = listOf(CLOCK_PAGE, EMPTY_PAGE)
        show()
        compose.onNodeWithContentDescription("Page 1 of 2").assertIsDisplayed()

        compose.onRoot().performTouchInput { swipeLeft() }
        compose.onNodeWithContentDescription("Page 2 of 2").assertIsDisplayed()
        compose.onNodeWithText("Touch and hold", substring = true).assertIsDisplayed()

        pressHome()
        compose.onNodeWithContentDescription("Page 1 of 2").assertIsDisplayed()
    }

    @Test
    fun `touching and holding a page starts editing`() {
        show()

        compose.onRoot().performTouchInput { longClick(center) }

        compose.onNodeWithText("Remove clock").assertIsDisplayed()
    }

    @Test
    fun `editing replaces the dock and turns off the swipes`() {
        show()
        startEditing()

        compose.onNodeWithContentDescription("All apps").assertDoesNotExist()
        compose.onRoot().performTouchInput { swipeUp() }

        assertThat(done).isEmpty()
    }

    @Test
    fun `editing offers the theme editor`() {
        show()
        startEditing()

        compose.onNodeWithText("Theme").assertHeightIsAtLeast(48.dp).performClick()

        assertThat(done).containsExactly("open theme editor")
    }

    @Test
    fun `editing can add and remove a clock`() {
        show()
        compose.onNodeWithText("Remove clock").assertDoesNotExist()

        startEditing()
        compose.onNodeWithText("Remove clock").performClick()
        pages = listOf(EMPTY_PAGE)
        compose.onNodeWithText("Add clock").performClick()

        assertThat(done).containsExactly("remove card 7", "add CLOCK to 2").inOrder()
    }

    @Test
    fun `editing shows a page that was just added and can remove it`() {
        show()

        startEditing()
        compose.onNodeWithText("Remove page").assertDoesNotExist()
        compose.onNodeWithText("Add page").performClick()
        pages = listOf(CLOCK_PAGE, EMPTY_PAGE)
        compose.onNodeWithContentDescription("Page 2 of 2").assertIsDisplayed()
        compose.onNodeWithText("Remove page").performClick()

        assertThat(done).containsExactly("add page", "remove page 2").inOrder()
    }

    @Test
    fun `removing the page on screen shows the one before it`() {
        pages = listOf(CLOCK_PAGE, EMPTY_PAGE)
        show()
        compose.onRoot().performTouchInput { swipeLeft() }
        startEditing()

        pages = listOf(CLOCK_PAGE)

        compose.onNodeWithText("Remove clock").assertIsDisplayed()
    }

    @Test
    fun `Done ends editing`() = assertEndsEditing { compose.onNodeWithText("Done").performClick() }

    @Test
    fun `Back ends editing`() = assertEndsEditing {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
    }

    @Test
    fun `Home ends editing`() = assertEndsEditing { pressHome() }

    private fun assertEndsEditing(end: () -> Unit) {
        show()
        startEditing()
        compose.onNodeWithText("Done").assertIsDisplayed()

        end()

        compose.onNodeWithText("Done").assertDoesNotExist()
        compose.onNodeWithContentDescription("All apps").assertIsDisplayed()
    }

    /** The same action TalkBack offers. */
    @OptIn(ExperimentalTestApi::class)
    private fun startEditing() {
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            .onFirst()
            .performCustomAccessibilityActionWithLabel("Edit home")
    }

    private fun pressHome() = compose.runOnUiThread {
        InstrumentationRegistry.getInstrumentation().callActivityOnNewIntent(compose.activity, compose.activity.intent)
    }

    private fun show(isDefaultHome: Boolean = true, fontScale: Float = 1f) {
        val actions =
            HomeActions(
                onChooseHomeApp = { done += "choose home app" },
                onOpenDrawer = { done += "open drawer" },
                onOpenCommandBar = { done += "open command bar" },
                onOpenThemeEditor = { done += "open theme editor" },
                dock =
                    DockActions(
                        onOpenApp = { done += "open ${it.label}" },
                        onRemove = { done += "remove ${it.label}" }
                    ),
                edit =
                    EditActions(
                        onAddPage = { done += "add page" },
                        onRemovePage = { done += "remove page $it" },
                        onAddCard = { page, type -> done += "add $type to $page" },
                        onRemoveCard = { done += "remove card $it" }
                    )
            )
        compose.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale)) {
                OSysMobTheme { HomeScreen(HomeUiState(isDefaultHome, pages, DOCK), actions) }
            }
        }
    }

    private companion object {
        const val SETUP_BUTTON = "Choose home app"
        val CLOCK_PAGE = HomePage(id = 1, cards = listOf(HomeCard(id = 7, CardType.CLOCK)))
        val EMPTY_PAGE = HomePage(id = 2, cards = emptyList())
        val DOCK =
            listOf("Phone", "Messages", "Browser", null).map { label ->
                label?.let { InstalledApp(AppId(it, "$it.Main", profile = 0), it, revision = "1") }
            }
    }
}
