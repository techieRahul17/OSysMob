package com.osysmob.feature.home

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.osysmob.core.design.OSysMobTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private var clicks = 0
    private var drawerOpened = 0

    @Test
    fun `offers setup while another app is the home screen`() {
        show(isDefaultHome = false)

        compose.onNodeWithText(SETUP_BUTTON).assertHeightIsAtLeast(48.dp).performClick()

        assertThat(clicks).isEqualTo(1)
    }

    @Test
    fun `hides setup once this app is the home screen`() {
        show(isDefaultHome = true)

        compose.onNodeWithText("OSysMob").assertIsDisplayed()
        compose.onNodeWithText(SETUP_BUTTON).assertDoesNotExist()
    }

    @Test
    fun `setup stays reachable at 200 percent font size`() {
        show(isDefaultHome = false, fontScale = 2f)

        compose.onNodeWithText(SETUP_BUTTON).performScrollTo().assertIsDisplayed().performClick()

        assertThat(clicks).isEqualTo(1)
    }

    @Test
    fun `All apps opens the drawer`() {
        show(isDefaultHome = true)

        compose.onNodeWithText("All apps").assertHeightIsAtLeast(48.dp).performClick()

        assertThat(drawerOpened).isEqualTo(1)
    }

    private fun show(isDefaultHome: Boolean, fontScale: Float = 1f) {
        compose.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale)) {
                OSysMobTheme {
                    HomeScreen(
                        state = HomeUiState(isDefaultHome),
                        onChooseHomeApp = { clicks++ },
                        onOpenDrawer = { drawerOpened++ }
                    )
                }
            }
        }
    }

    private companion object {
        const val SETUP_BUTTON = "Choose home app"
    }
}
