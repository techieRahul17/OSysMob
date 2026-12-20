package com.osysmob.feature.drawer

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AppSearchTest {
    @Test
    fun `empty search shows every app in its original order`() {
        assertThat(search("  ", "Calendar", "Chrome")).containsExactly("Calendar", "Chrome").inOrder()
    }

    @Test
    fun `best matches come first`() {
        assertThat(search("ma", "Gmail", "Google Maps", "Maps", "My Account", "Settings"))
            .containsExactly("Maps", "Google Maps", "My Account", "Gmail")
            .inOrder()
    }

    @Test
    fun `equally good matches stay in alphabetical order`() {
        assertThat(search("c", "Calendar", "Camera", "Chrome"))
            .containsExactly("Calendar", "Camera", "Chrome")
            .inOrder()
    }

    @Test
    fun `ignores case, accents and surrounding spaces`() {
        assertThat(search(" POKEMON ", "Pokémon GO")).containsExactly("Pokémon GO")
        assertThat(search("pokémon", "Pokemon GO")).containsExactly("Pokemon GO")
    }

    @Test
    fun `finds several words and initials`() {
        assertThat(search("google ma", "Google Maps", "Google Play")).containsExactly("Google Maps")
        assertThat(search("gm", "Google Maps", "Chrome")).containsExactly("Google Maps")
        assertThat(search("play st", "Google Play Store")).containsExactly("Google Play Store")
    }

    @Test
    fun `keeps Tamil vowel signs that change the meaning`() {
        assertThat(search("கே", "கடிகாரம்", "கேமரா")).containsExactly("கேமரா")
    }

    @Test
    fun `shows nothing when no app matches`() {
        assertThat(search("zzz", "Chrome")).isEmpty()
    }

    private fun search(query: String, vararg labels: String) = apps(*labels).matching(query).map { it.label }
}
