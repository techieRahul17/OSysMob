package com.osysmob.feature.command

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.osysmob.core.design.OSysMobTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CommandBarScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var closed = 0

    @Before
    fun setUp() {
        compose.setContent { OSysMobTheme { CommandBarScreen(onClose = { closed++ }) } }
    }

    @Test
    fun `says that commands are coming`() {
        compose.onNodeWithText("Type a command").assertIsDisplayed()
    }

    @Test
    fun `Close button closes`() {
        compose.onNodeWithText("Close").assertHeightIsAtLeast(48.dp).performClick()

        assertThat(closed).isEqualTo(1)
    }

    @Test
    fun `swiping up closes`() {
        compose.onRoot().performTouchInput { swipeUp() }

        assertThat(closed).isEqualTo(1)
    }

    @Test
    fun `Back closes`() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }

        assertThat(closed).isEqualTo(1)
    }
}
