package com.osysmob.feature.home

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.osysmob.core.data.layout.CardType
import com.osysmob.core.data.layout.HomeCard
import com.osysmob.core.data.layout.HomePage
import com.osysmob.core.design.OSysMobTheme
import com.osysmob.core.design.Tokens
import kotlinx.coroutines.launch

/** Connects the home screen to the saved layout and to Android. [HomeScreen] draws it. */
@Composable
fun HomeRoute(onOpenDrawer: () -> Unit) {
    val context = LocalContext.current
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
                onAddPage = viewModel::addPage,
                onRemovePage = viewModel::removePage,
                onAddCard = viewModel::addCard,
                onRemoveCard = viewModel::removeCard
            )
    )
}

@Composable
internal fun HomeScreen(state: HomeUiState, actions: HomeActions, modifier: Modifier = Modifier) {
    var editing by rememberSaveable { mutableStateOf(false) }

    OnHomePressed { editing = false }
    BackHandler(enabled = editing) { editing = false }

    Surface(modifier = modifier.fillMaxSize(), color = Tokens.color.background) {
        Column(modifier = Modifier.safeDrawingPadding()) {
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                if (state.pages != null) {
                    val pageCount by rememberUpdatedState(state.pages.size)
                    val pagerState = rememberPagerState { pageCount }
                    FollowPages(pagerState, pageCount)
                    HomePages(
                        state = state,
                        editing = editing,
                        pagerState = pagerState,
                        actions = actions,
                        modifier = Modifier.weight(1f)
                    )
                    if (pageCount > 1) {
                        PageDots(pageCount, pagerState.currentPage, Modifier.padding(Tokens.spacing.s))
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = Tokens.spacing.m)) {
                if (editing) {
                    BarButton(R.string.home_add_page, actions.onAddPage, Modifier.weight(1f))
                    BarButton(R.string.home_done, { editing = false }, Modifier.weight(1f))
                } else {
                    BarButton(R.string.home_edit, { editing = true }, Modifier.weight(1f))
                    BarButton(R.string.home_open_drawer, actions.onOpenDrawer, Modifier.weight(1f))
                }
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

@Composable
private fun BarButton(label: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = Tokens.size.touchTarget),
        shape = Tokens.shape.control
    ) {
        Text(stringResource(label), textAlign = TextAlign.Center)
    }
}

@PreviewLightDark
@PreviewFontScale
@Composable
private fun HomePreview() {
    val clock = HomeCard(id = 1, CardType.CLOCK)
    val pages = listOf(HomePage(id = 1, cards = listOf(clock)), HomePage(id = 2, cards = emptyList()))
    OSysMobTheme {
        HomeScreen(state = HomeUiState(isDefaultHome = false, pages), actions = HomeActions())
    }
}
