package com.osysmob.feature.home

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.osysmob.core.data.apps.AppId
import com.osysmob.core.data.apps.InstalledApp
import com.osysmob.core.data.layout.CardType
import com.osysmob.core.data.layout.HomeCard
import com.osysmob.core.data.layout.HomePage
import com.osysmob.core.design.OSysMobTheme
import com.osysmob.core.design.Tokens
import com.osysmob.core.design.verticalSwipe
import kotlinx.coroutines.launch

/** Connects the home screen to the saved layout and to Android. [HomeScreen] draws it. */
@Composable
fun HomeRoute(onOpenDrawer: () -> Unit, onOpenCommandBar: () -> Unit, onOpenThemeEditor: () -> Unit) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val viewModel = hiltViewModel<HomeViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()

    LifecycleResumeEffect(viewModel) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    // There is nothing behind a home screen. Until it is the default, Back still leaves the app.
    BackHandler(enabled = state.isDefaultHome) { }

    HomeScreen(
        state = state,
        actions =
            HomeActions(
                onChooseHomeApp = { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) },
                onOpenDrawer = onOpenDrawer,
                onOpenCommandBar = onOpenCommandBar,
                onOpenThemeEditor = onOpenThemeEditor,
                dock =
                    DockActions(
                        onOpenApp = { app ->
                            if (!viewModel.open(app)) {
                                val message = resources.getString(R.string.home_open_failed, app.label)
                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            }
                        },
                        onRemove = viewModel::removeFromDock,
                        loadIcon = viewModel::icon
                    ),
                edit =
                    EditActions(
                        onAddPage = viewModel::addPage,
                        onRemovePage = viewModel::removePage,
                        onAddCard = viewModel::addCard,
                        onRemoveCard = viewModel::removeCard
                    )
            )
    )
}

/**
 * Swipe up for all apps and down for the command bar, anywhere on the screen. Touch and hold a page to edit it.
 * TalkBack offers the same as actions.
 */
@Composable
internal fun HomeScreen(state: HomeUiState, actions: HomeActions, modifier: Modifier = Modifier) {
    var editing by rememberSaveable { mutableStateOf(false) }

    OnHomePressed { editing = false }
    BackHandler(enabled = editing) { editing = false }

    val editLabel = stringResource(R.string.home_edit)
    val commandLabel = stringResource(R.string.home_open_command_bar)
    Surface(modifier = modifier.fillMaxSize(), color = Tokens.color.background) {
        Column(
            modifier =
                Modifier
                    .safeDrawingPadding()
                    .verticalSwipe(
                        onSwipeUp = actions.onOpenDrawer.takeUnless { editing },
                        onSwipeDown = actions.onOpenCommandBar.takeUnless { editing }
                    )
                    .semantics {
                        customActions =
                            listOf(
                                CustomAccessibilityAction(editLabel) {
                                    editing = true
                                    true
                                },
                                CustomAccessibilityAction(commandLabel) {
                                    actions.onOpenCommandBar()
                                    true
                                }
                            )
                    }
        ) {
            PagesArea(state, editing, actions, onStartEditing = { editing = true }, modifier = Modifier.weight(1f))
            val bottom = Modifier.padding(start = Tokens.spacing.m, end = Tokens.spacing.m, bottom = Tokens.spacing.m)
            if (editing) {
                EditBar(actions, onDone = { editing = false }, modifier = bottom)
            } else {
                Dock(
                    apps = state.dock ?: emptyList(),
                    actions = actions.dock,
                    onOpenDrawer = actions.onOpenDrawer,
                    modifier = bottom
                )
            }
        }
    }
}

/** The pages with their dots. Touching and holding a page starts editing. */
@Composable
private fun PagesArea(
    state: HomeUiState,
    editing: Boolean,
    actions: HomeActions,
    onStartEditing: () -> Unit,
    modifier: Modifier = Modifier
) {
    val startEditing by rememberUpdatedState(onStartEditing)
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (state.pages == null) return@Column
        val pageCount by rememberUpdatedState(state.pages.size)
        val pagerState = rememberPagerState { pageCount }
        FollowPages(pagerState, pageCount)
        HomePages(
            state = state,
            editing = editing,
            pagerState = pagerState,
            actions = actions,
            modifier =
                Modifier.weight(1f).pointerInput(Unit) {
                    detectTapGestures(onLongPress = { startEditing() })
                }
        )
        if (pageCount > 1) {
            PageDots(pageCount, pagerState.currentPage, Modifier.padding(Tokens.spacing.m))
        }
    }
}

@Composable
private fun EditBar(actions: HomeActions, onDone: () -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxWidth(), shape = Tokens.shape.panel, color = Tokens.color.card) {
        Row(
            modifier = Modifier.padding(Tokens.spacing.s),
            horizontalArrangement = Arrangement.spacedBy(Tokens.spacing.s)
        ) {
            TextButton(
                onClick = actions.edit.onAddPage,
                modifier = Modifier.weight(1f).heightIn(min = Tokens.size.touchTarget),
                shape = Tokens.shape.control
            ) {
                Text(stringResource(R.string.home_add_page))
            }
            TextButton(
                onClick = actions.onOpenThemeEditor,
                modifier = Modifier.weight(1f).heightIn(min = Tokens.size.touchTarget),
                shape = Tokens.shape.control
            ) {
                Text(stringResource(R.string.home_theme))
            }
            Button(
                onClick = onDone,
                modifier = Modifier.weight(1f).heightIn(min = Tokens.size.touchTarget),
                shape = Tokens.shape.control
            ) {
                Text(stringResource(R.string.home_done))
            }
        }
    }
}

/** Goes to the first page when the user presses Home, and to a page that was just added. */
@Composable
private fun FollowPages(pagerState: PagerState, pageCount: Int) {
    val scope = rememberCoroutineScope()
    OnHomePressed { scope.launch { pagerState.animateScrollToPage(0) } }

    var previousCount by remember { mutableIntStateOf(pageCount) }
    LaunchedEffect(pageCount) {
        val added = pageCount > previousCount
        previousCount = pageCount
        if (added) pagerState.animateScrollToPage(pageCount - 1)
    }
}

@PreviewLightDark
@PreviewFontScale
@Composable
private fun HomePreview() {
    val clock = HomeCard(id = 1, CardType.CLOCK)
    val pages = listOf(HomePage(id = 1, cards = listOf(clock)), HomePage(id = 2, cards = emptyList()))
    val dock = listOf("Phone", "Messages", "Chrome", null).map { label ->
        label?.let { InstalledApp(AppId(it, it, profile = 0), it, revision = "1") }
    }
    OSysMobTheme {
        HomeScreen(state = HomeUiState(isDefaultHome = true, pages, dock), actions = HomeActions())
    }
}
