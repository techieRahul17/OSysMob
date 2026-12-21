package com.osysmob.core.design

import android.content.Context
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
class OSysMobThemeTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var color: ColorTokens
    private lateinit var spacing: SpacingTokens
    private lateinit var materialColors: ColorScheme
    private lateinit var materialShapes: Shapes
    private lateinit var materialType: Typography

    @Test
    fun `changing a token restyles what is already on screen`() {
        var tokens by mutableStateOf(DesignTokens())
        compose.setContent { OSysMobTheme(tokens) { ReadTheme() } }
        compose.waitForIdle()
        val corner = RoundedCornerShape(2.dp)
        val action = TextStyle(fontSize = 30.sp)

        tokens =
            DesignTokens(
                color = ColorTokens.Light.copy(accent = Color.Red),
                type = TypeTokens(action = action),
                shape = ShapeTokens(card = corner),
                spacing = SpacingTokens(m = 99.dp)
            )
        compose.waitForIdle()

        assertThat(color.accent).isEqualTo(Color.Red)
        assertThat(spacing.m).isEqualTo(99.dp)
        // Material components follow as well.
        assertThat(materialColors.primary).isEqualTo(Color.Red)
        assertThat(materialShapes.medium).isEqualTo(corner)
        assertThat(materialType.labelLarge).isEqualTo(action)
    }

    @Test
    fun `uses its own colors by default`() {
        compose.setContent { OSysMobTheme(darkTheme = true) { ReadTheme() } }
        compose.waitForIdle()

        assertThat(color).isEqualTo(ColorTokens.Dark)
    }

    @Test
    fun `can follow the wallpaper on Android 12 and newer`() {
        compose.setContent { OSysMobTheme(darkTheme = false, ThemeStyle(wallpaperColors = true)) { ReadTheme() } }
        compose.waitForIdle()

        val context = ApplicationProvider.getApplicationContext<Context>()
        assertThat(color).isEqualTo(wallpaperColorTokens(context, darkTheme = false))
    }

    @Test
    @Config(sdk = [30])
    fun `uses its own colors on Android 11 even when asked to follow the wallpaper`() {
        compose.setContent { OSysMobTheme(darkTheme = false, ThemeStyle(wallpaperColors = true)) { ReadTheme() } }
        compose.waitForIdle()

        assertThat(color).isEqualTo(ColorTokens.Light)
    }

    @Test
    fun `applies the chosen accent, corners and spacing`() {
        var style by mutableStateOf(ThemeStyle())
        compose.setContent { OSysMobTheme(darkTheme = true, style) { ReadTheme() } }
        compose.waitForIdle()

        style = ThemeStyle(accent = Accents.Coral, cornerScale = 0.5f, spacingScale = 1.5f)
        compose.waitForIdle()

        assertThat(color.accent).isEqualTo(Accents.Coral.dark)
        assertThat(color.onAccent).isEqualTo(Accents.Coral.onDark)
        assertThat(materialShapes.medium).isEqualTo(RoundedCornerShape(12.dp))
        assertThat(spacing.m).isEqualTo(24.dp)
    }

    @Composable
    private fun ReadTheme() {
        color = Tokens.color
        spacing = Tokens.spacing
        materialColors = MaterialTheme.colorScheme
        materialShapes = MaterialTheme.shapes
        materialType = MaterialTheme.typography
    }
}
