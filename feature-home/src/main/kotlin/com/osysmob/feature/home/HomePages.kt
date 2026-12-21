package com.osysmob.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.osysmob.core.data.layout.CardType
import com.osysmob.core.data.layout.HomePage
import com.osysmob.core.design.Tokens

/**
 * The swipeable pages. The first page also shows the setup card until this app is the home screen. Content is aligned
 * to the left, like text on a page.
 */
@Composable
internal fun HomePages(
    state: HomeUiState,
    editing: Boolean,
    pagerState: PagerState,
    actions: HomeActions,
    modifier: Modifier = Modifier
) {
    val pages = state.pages.orEmpty()
    HorizontalPager(
        state = pagerState,
        modifier = modifier,
        // A page can disappear between two frames.
        key = { index -> pages.getOrNull(index)?.id ?: -index }
    ) { index ->
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Tokens.spacing.l),
            verticalArrangement = Arrangement.spacedBy(Tokens.spacing.m)
        ) {
            if (!state.isDefaultHome && index == 0) {
                SetupCard(actions.onChooseHomeApp)
            }
            pages.getOrNull(index)?.let { page ->
                PageCards(page, editing, actions)
                if (editing) {
                    PageEditor(page, canRemove = pages.size > 1, actions)
                } else if (page.cards.isEmpty()) {
                    // An empty page says how to fill it.
                    Text(
                        text = stringResource(R.string.home_empty_page),
                        color = Tokens.color.mutedText,
                        style = Tokens.type.body
                    )
                }
            }
        }
    }
}

@Composable
private fun PageCards(page: HomePage, editing: Boolean, actions: HomeActions) {
    page.cards.forEach { card ->
        when (card.type) {
            CardType.CLOCK -> {
                ClockCard()
                if (editing) {
                    EditButton(R.string.home_remove_clock) { actions.edit.onRemoveCard(card.id) }
                }
            }
        }
    }
}

@Composable
private fun PageEditor(page: HomePage, canRemove: Boolean, actions: HomeActions) {
    if (page.cards.none { it.type == CardType.CLOCK }) {
        EditButton(R.string.home_add_clock) { actions.edit.onAddCard(page.id, CardType.CLOCK) }
    }
    if (canRemove) {
        EditButton(R.string.home_remove_page) { actions.edit.onRemovePage(page.id) }
    }
}

@Composable
private fun EditButton(label: Int, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = Tokens.size.touchTarget),
        shape = Tokens.shape.control
    ) {
        Text(stringResource(label))
    }
}

/** One dot for each page. The dot of the current page has the accent color. */
@Composable
internal fun PageDots(count: Int, current: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.home_page_position, current + 1, count)
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(Tokens.spacing.s)
    ) {
        repeat(count) { index ->
            val color = if (index == current) Tokens.color.accent else Tokens.color.outline.copy(alpha = FADED)
            Box(Modifier.size(Tokens.size.pageDot).background(color, CircleShape))
        }
    }
}

/** The surface of every card on the home screen. */
@Composable
internal fun HomeCardSurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = Tokens.shape.card,
        colors = CardDefaults.cardColors(containerColor = Tokens.color.card, contentColor = Tokens.color.text)
    ) {
        content()
    }
}

@Composable
private fun SetupCard(onChooseHomeApp: () -> Unit) {
    HomeCardSurface {
        Column(
            modifier = Modifier.padding(Tokens.spacing.l),
            verticalArrangement = Arrangement.spacedBy(Tokens.spacing.m)
        ) {
            Text(
                text = stringResource(R.string.home_setup_title),
                style = Tokens.type.heading
            )
            Text(
                text = stringResource(R.string.home_setup_body),
                color = Tokens.color.mutedText,
                style = Tokens.type.body
            )
            Button(
                onClick = onChooseHomeApp,
                modifier = Modifier.fillMaxWidth().heightIn(min = Tokens.size.touchTarget),
                shape = Tokens.shape.control
            ) {
                Text(stringResource(R.string.home_setup_action))
            }
        }
    }
}

private const val FADED = 0.5f
