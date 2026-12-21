package com.osysmob.feature.home

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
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

        compose.onNodeWithText("All apps").assertHeightIsAtLeast(48.dp).performClick()

        assertThat(done).containsExactly("open drawer")
    }

    @Test
    fun `swiping shows the next page and Home returns to the first`() {
        pages = listOf(CLOCK_PAGE, EMPTY_PAGE)
        show()
        compose.onNodeWithContentDescription("Page 1 of 2").assertIsDisplayed()

        compose.onRoot().performTouchInput { swipeLeft() }
        compose.onNodeWithContentDescription("Page 2 of 2").assertIsDisplayed()

        pressHome()
        compose.onNodeWithContentDescription("Page 1 of 2").assertIsDisplayed()
    }

    @Test
    fun `editing can add and remove a clock`() {
        show()
        compose.onNodeWithText("Remove clock").assertDoesNotExist()

        compose.onNodeWithText("Edit home").performClick()
        compose.onNodeWithText("Remove clock").performClick()
        pages = listOf(EMPTY_PAGE)
        compose.onNodeWithText("Add clock").performClick()

        assertThat(done).containsExactly("remove card 7", "add CLOCK to 2").inOrder()
    }

    @Test
    fun `editing shows a page that was just added and can remove it`() {
        show()

        compose.onNodeWithText("Edit home").performClick()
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
        compose.onNodeWithText("Edit home").performClick()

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
        compose.onNodeWithText("Edit home").performClick()
        compose.onNodeWithText("Done").assertIsDisplayed()

        end()

        compose.onNodeWithText("Edit home").assertIsDisplayed()
    }

    private fun pressHome() = compose.runOnUiThread {
        InstrumentationRegistry.getInstrumentation().callActivityOnNewIntent(compose.activity, compose.activity.intent)
    }

    private fun show(isDefaultHome: Boolean = true, fontScale: Float = 1f) {
        val actions =
            HomeActions(
                onChooseHomeApp = { done += "choose home app" },
                onOpenDrawer = { done += "open drawer" },
                onAddPage = { done += "add page" },
                onRemovePage = { done += "remove page $it" },
                onAddCard = { page, type -> done += "add $type to $page" },
                onRemoveCard = { done += "remove card $it" }
            )
        compose.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale)) {
                OSysMobTheme { HomeScreen(HomeUiState(isDefaultHome, pages), actions) }
            }
        }
    }

    private companion object {
        const val SETUP_BUTTON = "Choose home app"
        val CLOCK_PAGE = HomePage(id = 1, cards = listOf(HomeCard(id = 7, CardType.CLOCK)))
        val EMPTY_PAGE = HomePage(id = 2, cards = emptyList())
    }
}
