package com.osysmob.feature.theme

import com.google.common.truth.Truth.assertThat
import com.osysmob.core.data.theme.AccentChoice
import com.osysmob.core.data.theme.CornerChoice
import com.osysmob.core.data.theme.DensityChoice
import com.osysmob.core.data.theme.ThemeSettings
import com.osysmob.core.design.Accents
import com.osysmob.core.design.ThemeStyle
import org.junit.Test

class ThemeStyleMappingTest {
    @Test
    fun `the default choices give the default style`() {
        assertThat(ThemeSettings().toStyle()).isEqualTo(ThemeStyle())
    }

    @Test
    fun `every accent has its own colors`() {
        val accents = AccentChoice.entries.map { it.toAccent() }

        assertThat(accents).containsExactlyElementsIn(Accents.all)
    }

    @Test
    fun `sharper corners and less spacing go in order`() {
        val corners = CornerChoice.entries.map { ThemeSettings(corners = it).toStyle().cornerScale }
        val spacing = DensityChoice.entries.map { ThemeSettings(density = it).toStyle().spacingScale }

        assertThat(corners).isInStrictOrder()
        assertThat(spacing).isInStrictOrder()
    }

    @Test
    fun `passes on the wallpaper choice`() {
        assertThat(ThemeSettings(wallpaperColors = true).toStyle().wallpaperColors).isTrue()
    }
}
