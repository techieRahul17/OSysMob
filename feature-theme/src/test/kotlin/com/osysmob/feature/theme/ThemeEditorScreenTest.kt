package com.osysmob.feature.theme

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.osysmob.core.data.theme.AccentChoice
import com.osysmob.core.data.theme.CornerChoice
import com.osysmob.core.data.theme.DensityChoice
import com.osysmob.core.data.theme.ThemeSettings
import com.osysmob.core.design.OSysMobTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
class ThemeEditorScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private var settings by mutableStateOf(ThemeSettings())
    private var closed = false

    @Test
    fun `starts on the current choices`() {
        show()

        compose.onNodeWithContentDescription("Sea glass").assertIsSelected()
        compose.onNodeWithText("Round").assertIsSelected()
        compose.onNodeWithText("Comfortable").assertIsSelected()
    }

    @Test
    fun `each choice changes the theme at once`() {
        show()

        compose.onNodeWithContentDescription("Coral").assertHeightIsAtLeast(48.dp).performClick()
        compose.onNodeWithText("Sharp").performScrollTo().performClick()
        compose.onNodeWithText("Spacious").performScrollTo().performClick()

        assertThat(settings)
            .isEqualTo(ThemeSettings(AccentChoice.CORAL, CornerChoice.SHARP, DensityChoice.SPACIOUS))
        compose.onNodeWithContentDescription("Coral").assertIsSelected()
    }

    @Test
    fun `wallpaper colors replace the accent`() {
        show()

        compose.onNode(isToggleable()).performScrollTo().assertIsOff().performClick()

        assertThat(settings.wallpaperColors).isTrue()
        compose.onNode(isToggleable()).assertIsOn()
        compose.onNodeWithContentDescription("Coral").assertIsNotEnabled()
        compose.onNodeWithText("The accent comes from your wallpaper", substring = true).assertExists()
    }

    @Test
    @Config(sdk = [30])
    fun `wallpaper colors are not offered on Android 11`() {
        show()

        compose.onNode(isToggleable()).assertIsNotEnabled()
        compose.onNodeWithText("Needs Android 12 or newer.").assertExists()
        compose.onNodeWithContentDescription("Coral").assertIsEnabled()
    }

    @Test
    fun `Reset returns to the sea glass look, and Done closes`() {
        settings = ThemeSettings(AccentChoice.IRIS, CornerChoice.SOFT, DensityChoice.COMPACT, wallpaperColors = true)
        show()

        compose.onNodeWithText("Reset").performClick()
        compose.onNodeWithText("Done").performClick()

        assertThat(settings).isEqualTo(ThemeSettings())
        assertThat(closed).isTrue()
    }

    @Test
    fun `every option stays reachable at 200 percent font size`() {
        show(fontScale = 2f)

        compose.onNodeWithText("Spacious").performScrollTo().performClick()

        assertThat(settings.density).isEqualTo(DensityChoice.SPACIOUS)
    }

    private fun show(fontScale: Float = 1f) {
        compose.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale)) {
                OSysMobTheme(style = settings.toStyle()) {
                    ThemeEditorScreen(settings, onChange = { settings = it(settings) }, onClose = { closed = true })
                }
            }
        }
    }
}
