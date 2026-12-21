package com.osysmob.feature.drawer

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.osysmob.core.design.OSysMobTheme
import com.osysmob.core.design.verticalSwipe
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DrawerScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val opened = mutableListOf<String>()
    private val dockChanges = mutableListOf<String>()

    @Test
    fun `tapping an app opens it`() {
        show("Chrome", "Settings")

        compose.onNodeWithText("Settings").assertHeightIsAtLeast(48.dp).performClick()

        assertThat(opened).containsExactly("Settings")
    }

    @Test
    fun `typing narrows the list and clearing restores it`() {
        show("Chrome", "Settings")

        search("chr")
        compose.onNodeWithText("Chrome").assertIsDisplayed()
        compose.onNodeWithText("Settings").assertDoesNotExist()

        compose.onNodeWithContentDescription("Clear search").performClick()
        compose.onNodeWithText("Settings").assertIsDisplayed()
    }

    @Test
    fun `Go opens the best match`() {
        show("Google Maps", "Maps")

        search("map")
        compose.onNode(hasSetTextAction()).performImeAction()

        assertThat(opened).containsExactly("Maps")
    }

    @Test
    fun `Go without a search opens nothing`() {
        show("Chrome")

        compose.onNode(hasSetTextAction()).performImeAction()

        assertThat(opened).isEmpty()
    }

    @Test
    fun `says when nothing matches`() {
        show("Chrome")

        search("zzz")

        compose.onNodeWithText("No apps match “zzz”").assertIsDisplayed()
    }

    @Test
    fun `works at 200 percent font size`() {
        show("Chrome", "Settings", fontScale = 2f)

        compose.onNodeWithText("Settings").assertIsDisplayed().performClick()

        assertThat(opened).containsExactly("Settings")
    }

    @Test
    fun `touch and hold offers to add the app to the dock`() {
        show("Chrome")

        compose.onNodeWithText("Chrome").performTouchInput { longClick() }
        compose.onNodeWithText("Add to dock").performClick()

        assertThat(dockChanges).containsExactly("Chrome")
    }

    @Test
    fun `offers to remove an app that is in the dock`() {
        show("Chrome", inDock = true)

        compose.onNodeWithText("Chrome").performTouchInput { longClick() }

        compose.onNodeWithText("Remove from dock").assertIsDisplayed()
    }

    @Test
    fun `swiping down closes`() {
        var closed = false
        show("Chrome", onClose = { closed = true })

        compose.onRoot().performTouchInput { swipeDown() }

        assertThat(closed).isTrue()
    }

    private fun search(text: String) = compose.onNode(hasSetTextAction()).performTextInput(text)

    private fun show(vararg labels: String, fontScale: Float = 1f, inDock: Boolean = false, onClose: () -> Unit = {}) {
        val apps = apps(*labels)
        val dock = if (inDock) apps.map { it.id }.toSet() else emptySet()
        compose.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale)) {
                OSysMobTheme {
                    DrawerScreen(
                        state = DrawerUiState(apps, dock),
                        loadIcon = { null },
                        onOpen = { opened += it.label },
                        onToggleDock = { dockChanges += it.label },
                        modifier = Modifier.verticalSwipe(onSwipeDown = onClose)
                    )
                }
            }
        }
    }
}
