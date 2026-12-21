package com.osysmob.core.data

import android.content.Context
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Updating the app must keep everything the user saved. */
@RunWith(AndroidJUnit4::class)
class MigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), OSysMobDatabase::class.java)

    @Test
    fun `version 2 keeps the home layout and adds the dock`() {
        helper.createDatabase(name, 1).apply {
            execSQL("INSERT INTO home_page (id, position) VALUES (5, 0)")
            execSQL("INSERT INTO home_card (page_id, position, type) VALUES (5, 0, 'CLOCK')")
            close()
        }

        val database = helper.runMigrationsAndValidate(name, 2, true)

        database.query("SELECT type FROM home_card WHERE page_id = 5").use { cards ->
            assertThat(cards.moveToFirst()).isTrue()
            assertThat(cards.getString(0)).isEqualTo("CLOCK")
        }
        database.query("SELECT COUNT(*) FROM dock_slot").use { slots ->
            slots.moveToFirst()
            assertThat(slots.getInt(0)).isEqualTo(0)
        }
    }

    // Room compares the full path of the file.
    private val name =
        ApplicationProvider.getApplicationContext<Context>().getDatabasePath("migration-test.db").absolutePath
}
