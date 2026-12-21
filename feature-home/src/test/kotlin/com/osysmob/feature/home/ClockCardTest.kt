package com.osysmob.feature.home

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.osysmob.core.design.OSysMobTheme
import java.util.Locale
import java.util.TimeZone
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ClockCardTest {
    @get:Rule
    val compose = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val originalZone = TimeZone.getDefault()

    @Before
    fun setUp() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        useHours("24")
    }

    @After
    fun tearDown() = TimeZone.setDefault(originalZone)

    @Test
    fun `follows the 12 or 24 hour setting`() {
        assertThat(formatTime(context, AFTERNOON)).isEqualTo("13:05")

        useHours("12")

        assertThat(formatTime(context, AFTERNOON)).startsWith("1:05")
    }

    @Test
    fun `splits the time into hours and minutes`() {
        assertThat(clockFace(AFTERNOON, use24Hours = true, Locale.US)).isEqualTo(ClockFace("13", "05", period = null))
        assertThat(clockFace(AFTERNOON, use24Hours = false, Locale.US)).isEqualTo(ClockFace("01", "05", period = "PM"))
    }

    @Test
    fun `writes the date in the language of the user`() {
        assertThat(formatDate(Locale.US, AFTERNOON)).isEqualTo("Thursday, January 1")
        assertThat(formatDate(Locale.GERMANY, AFTERNOON)).isEqualTo("Donnerstag, 1. Januar")
    }

    @Test
    fun `moves on when Android announces a new minute`() {
        var time = AFTERNOON
        compose.setContent { OSysMobTheme { ClockCard(readTime = { time }) } }
        compose.onNodeWithText("05").assertDoesNotExist()
        compose.onNodeWithContentDescription("13:05", substring = true).assertIsDisplayed()

        time += ONE_MINUTE
        context.sendBroadcast(Intent(Intent.ACTION_TIME_TICK))

        compose.onNodeWithContentDescription("13:06, Thursday, January 1").assertIsDisplayed()
    }

    private fun useHours(value: String) {
        Settings.System.putString(context.contentResolver, Settings.System.TIME_12_24, value)
    }

    private companion object {
        const val ONE_MINUTE = 60_000L

        /** 13:05 on 1 January 1970. */
        const val AFTERNOON = (13 * 60 + 5) * ONE_MINUTE
    }
}
