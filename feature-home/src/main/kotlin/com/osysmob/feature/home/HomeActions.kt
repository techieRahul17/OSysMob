package com.osysmob.feature.home

import android.graphics.Bitmap
import com.osysmob.core.data.apps.InstalledApp
import com.osysmob.core.data.layout.CardType

/** Everything the user can do on the home screen. */
internal class HomeActions(
    val onChooseHomeApp: () -> Unit = {},
    val onOpenDrawer: () -> Unit = {},
    val onOpenCommandBar: () -> Unit = {},
    val onOpenThemeEditor: () -> Unit = {},
    val dock: DockActions = DockActions(),
    val edit: EditActions = EditActions()
)

/** What the dock does with its apps. */
internal class DockActions(
    val onOpenApp: (InstalledApp) -> Unit = {},
    val onRemove: (InstalledApp) -> Unit = {},
    val loadIcon: suspend (InstalledApp) -> Bitmap? = { null }
)

/** Changes to the layout while editing. */
internal class EditActions(
    val onAddPage: () -> Unit = {},
    val onRemovePage: (pageId: Long) -> Unit = {},
    val onAddCard: (pageId: Long, type: CardType) -> Unit = { _, _ -> },
    val onRemoveCard: (cardId: Long) -> Unit = {}
)
