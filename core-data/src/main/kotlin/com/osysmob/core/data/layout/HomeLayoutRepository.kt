package com.osysmob.core.data.layout

import kotlinx.coroutines.flow.Flow

/** The pages and cards of the home screen. Every change is saved at once. */
interface HomeLayoutRepository {
    /** All pages from first to last. There is always at least one. */
    val pages: Flow<List<HomePage>>

    /** Adds an empty page at the end. */
    suspend fun addPage()

    /** Removes a page with its cards. The last remaining page stays. */
    suspend fun removePage(pageId: Long)

    /** Adds a card at the bottom of a page. */
    suspend fun addCard(pageId: Long, type: CardType)

    suspend fun removeCard(cardId: Long)
}
