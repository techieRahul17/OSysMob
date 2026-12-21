package com.osysmob.feature.home

import com.osysmob.core.data.layout.CardType

/** Everything the user can do on the home screen. */
internal class HomeActions(
    val onChooseHomeApp: () -> Unit = {},
    val onOpenDrawer: () -> Unit = {},
    val onAddPage: () -> Unit = {},
    val onRemovePage: (pageId: Long) -> Unit = {},
    val onAddCard: (pageId: Long, type: CardType) -> Unit = { _, _ -> },
    val onRemoveCard: (cardId: Long) -> Unit = {}
)
