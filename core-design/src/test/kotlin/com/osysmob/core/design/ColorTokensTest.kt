package com.osysmob.core.design

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import org.junit.runner.RunWith

/** Keeps text readable: at least 4.5 to 1 for text and 3 to 1 for borders, as WCAG AA asks. */
@RunWith(AndroidJUnit4::class)
class ColorTokensTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `light colors are readable`() = assertReadable(ColorTokens.Light)

    @Test
    fun `dark colors are readable`() = assertReadable(ColorTokens.Dark)

    @Test
    fun `every accent is readable in light and dark`() {
        Accents.all.forEach { accent ->
            assertReadable(ColorTokens.Light.withAccent(accent))
            assertReadable(ColorTokens.Dark.withAccent(accent))
        }
    }

    @Test
    fun `the default accent is sea glass`() {
        assertWithMessage("light").that(ColorTokens.Light.withAccent(Accents.SeaGlass)).isEqualTo(ColorTokens.Light)
        assertWithMessage("dark").that(ColorTokens.Dark.withAccent(Accents.SeaGlass)).isEqualTo(ColorTokens.Dark)
    }

    @Test
    fun `light wallpaper colors are readable`() = assertReadable(wallpaperColorTokens(context, darkTheme = false))

    @Test
    fun `dark wallpaper colors are readable`() = assertReadable(wallpaperColorTokens(context, darkTheme = true))

    private fun assertReadable(color: ColorTokens) = with(color) {
        assertContrast("text on background", text, background, TEXT)
        assertContrast("text on card", text, card, TEXT)
        assertContrast("muted text on background", mutedText, background, TEXT)
        assertContrast("muted text on card", mutedText, card, TEXT)
        assertContrast("accent text on background", accent, background, TEXT)
        assertContrast("text on accent", onAccent, accent, TEXT)
        assertContrast("outline on background", outline, background, BORDER)
    }

    private fun ColorTokens.assertContrast(name: String, first: Color, second: Color, minimum: Float) {
        val lighter = maxOf(first.luminance(), second.luminance())
        val darker = minOf(first.luminance(), second.luminance())
        assertWithMessage("$name, accent $accent").that((lighter + FLARE) / (darker + FLARE)).isAtLeast(minimum)
    }

    private companion object {
        const val TEXT = 4.5f
        const val BORDER = 3f
        const val FLARE = 0.05f
    }
}
