package com.osysmob.core.data.layout

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.osysmob.core.data.DataModule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

/** Uses the real database file, so these tests also prove that the layout is saved. */
@RunWith(AndroidJUnit4::class)
class RoomHomeLayoutRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private var database = DataModule.database(context)
    private var repository = RoomHomeLayoutRepository(database)

    @After
    fun tearDown() = database.close()

    @Test
    fun `starts with one page that shows the clock`() = runTest {
        assertThat(cardTypes()).containsExactly(listOf(CardType.CLOCK))
    }

    @Test
    fun `the layout survives a restart`() = runTest {
        repository.addPage()
        val (first, second) = pages()
        repository.removeCard(first.cards.single().id)
        repository.addCard(second.id, CardType.CLOCK)
        val before = pages()

        restart()

        assertThat(pages()).isEqualTo(before)
        assertThat(cardTypes()).containsExactly(emptyList<CardType>(), listOf(CardType.CLOCK)).inOrder()
    }

    @Test
    fun `removing a page keeps the others in order`() = runTest {
        repository.addPage()
        repository.addPage()
        val (first, second, third) = pages().map { it.id }

        repository.removePage(second)
        repository.addPage()

        val ids = pages().map { it.id }
        assertThat(ids).hasSize(3)
        assertThat(ids.take(2)).containsExactly(first, third).inOrder()
    }

    @Test
    fun `the last page cannot be removed`() = runTest {
        repository.removePage(pages().single().id)

        assertThat(cardTypes()).containsExactly(listOf(CardType.CLOCK))
    }

    @Test
    fun `adding a card to a removed page does nothing`() = runTest {
        repository.addCard(pageId = 999, CardType.CLOCK)

        assertThat(cardTypes()).containsExactly(listOf(CardType.CLOCK))
    }

    @Test
    fun `skips cards that this version does not know`() = runTest {
        database.homeLayout().addCard(pages().single().id, type = "FROM_THE_FUTURE")

        assertThat(cardTypes()).containsExactly(listOf(CardType.CLOCK))
    }

    private suspend fun pages() = repository.pages.first()

    private suspend fun cardTypes() = pages().map { page -> page.cards.map { it.type } }

    private fun restart() {
        database.close()
        database = DataModule.database(context)
        repository = RoomHomeLayoutRepository(database)
    }
}
