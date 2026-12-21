package com.osysmob.core.data.layout

import com.osysmob.core.data.OSysMobDatabase
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomHomeLayoutRepository
@Inject
constructor(database: OSysMobDatabase) : HomeLayoutRepository {
    private val dao = database.homeLayout()

    override val pages: Flow<List<HomePage>> = dao.pages().map { pages -> pages.map { it.toHomePage() } }

    override suspend fun addPage() = dao.addPage()

    override suspend fun removePage(pageId: Long) = dao.removePage(pageId)

    override suspend fun addCard(pageId: Long, type: CardType) = dao.addCard(pageId, type.name)

    override suspend fun removeCard(cardId: Long) = dao.removeCard(cardId)

    private fun PageWithCards.toHomePage() = HomePage(
        id = page.id,
        cards = cards.sortedBy { it.position }.mapNotNull { it.toHomeCard() }
    )

    /** Null for a card type that this version does not know, for example after going back to an older version. */
    private fun CardEntity.toHomeCard() = CardType.entries.find { it.name == type }?.let { HomeCard(id, it) }
}
