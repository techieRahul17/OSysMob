package com.osysmob.feature.drawer

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.osysmob.core.data.apps.AppId
import com.osysmob.core.data.apps.InstalledApp
import com.osysmob.core.design.OSysMobTheme
import com.osysmob.core.design.Tokens
import com.osysmob.core.design.verticalSwipe
import kotlinx.coroutines.launch

/** Connects the app drawer to Android. [DrawerScreen] holds the layout. */
@Composable
fun DrawerRoute(onClose: () -> Unit) {
    val viewModel = hiltViewModel<DrawerViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val toast = { message: String -> Toast.makeText(context, message, Toast.LENGTH_SHORT).show() }

    BackHandler(onBack = onClose)

    DrawerScreen(
        state = state,
        loadIcon = viewModel::icon,
        onOpen = { app ->
            if (viewModel.open(app)) {
                onClose()
            } else {
                toast(resources.getString(R.string.drawer_open_failed, app.label))
            }
        },
        onToggleDock = { app ->
            scope.launch {
                if (!viewModel.toggleDock(app)) toast(resources.getString(R.string.drawer_dock_full))
            }
        },
        // At the top of the list, swiping down returns to the home screen.
        modifier = Modifier.verticalSwipe(onSwipeDown = onClose)
    )
}

/** The search field is at the bottom, where the thumb and the keyboard are. Touch and hold an app for the dock. */
@Composable
internal fun DrawerScreen(
    state: DrawerUiState,
    loadIcon: suspend (InstalledApp) -> Bitmap?,
    onOpen: (InstalledApp) -> Unit,
    onToggleDock: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(state.apps, query) { state.apps?.matching(query) }

    Surface(modifier = modifier.fillMaxSize(), color = Tokens.color.background) {
        Column(modifier = Modifier.safeDrawingPadding()) {
            Box(modifier = Modifier.weight(1f)) {
                when {
                    results == null -> Unit
                    results.isEmpty() -> NoResults(query.trim())
                    else -> AppGrid(results, state.dock, loadIcon, onOpen, onToggleDock)
                }
            }
            SearchField(
                query = query,
                onQueryChange = { query = it },
                // Without a query the first app is arbitrary, so Go does nothing.
                onSubmit = { if (query.isNotBlank()) results?.firstOrNull()?.let(onOpen) }
            )
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit, onSubmit: () -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().padding(Tokens.spacing.m),
        placeholder = { Text(stringResource(R.string.drawer_search)) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(painterResource(R.drawable.ic_close), stringResource(R.string.drawer_clear_search))
                }
            }
        },
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Go),
        keyboardActions = KeyboardActions(onGo = { onSubmit() }),
        singleLine = true,
        shape = Tokens.shape.control,
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Tokens.color.card,
                unfocusedContainerColor = Tokens.color.card,
                unfocusedBorderColor = Tokens.color.card
            )
    )
}

@Composable
private fun NoResults(query: String) {
    val message =
        if (query.isEmpty()) {
            stringResource(R.string.drawer_empty)
        } else {
            stringResource(R.string.drawer_no_results, query)
        }
    Text(
        text = message,
        modifier = Modifier.fillMaxWidth().padding(Tokens.spacing.xl),
        color = Tokens.color.mutedText,
        textAlign = TextAlign.Center,
        style = Tokens.type.body
    )
}

@Composable
private fun AppGrid(
    apps: List<InstalledApp>,
    dock: Set<AppId>,
    loadIcon: suspend (InstalledApp) -> Bitmap?,
    onOpen: (InstalledApp) -> Unit,
    onToggleDock: (InstalledApp) -> Unit
) {
    // Larger text gets wider columns, so names stay readable.
    val columnWidth = Tokens.size.appColumn * LocalDensity.current.fontScale.coerceIn(1f, MAX_COLUMN_SCALE)
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = columnWidth),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(Tokens.spacing.s)
    ) {
        items(apps, key = { "${it.id.profile}/${it.id.packageName}/${it.id.activityName}" }) { app ->
            AppItem(
                app = app,
                inDock = app.id in dock,
                loadIcon = loadIcon,
                onClick = { onOpen(app) },
                onToggleDock = { onToggleDock(app) }
            )
        }
    }
}

@Composable
private fun AppItem(
    app: InstalledApp,
    inDock: Boolean,
    loadIcon: suspend (InstalledApp) -> Bitmap?,
    onClick: () -> Unit,
    onToggleDock: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val icon by produceState<Bitmap?>(initialValue = null, app) { value = loadIcon(app) }
    Box {
        AppTile(app, icon, onClick, onLongClick = { menuOpen = true })
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(if (inDock) R.string.drawer_dock_remove else R.string.drawer_dock_add)) },
                onClick = {
                    menuOpen = false
                    onToggleDock()
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppTile(app: InstalledApp, icon: Bitmap?, onClick: () -> Unit, onLongClick: () -> Unit) {
    Column(
        modifier =
            Modifier
                .clip(Tokens.shape.item)
                .combinedClickable(
                    role = Role.Button,
                    onLongClickLabel = stringResource(R.string.drawer_app_options),
                    onLongClick = onLongClick,
                    onClick = onClick
                )
                .padding(horizontal = Tokens.spacing.xs, vertical = Tokens.spacing.m),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Tokens.spacing.s)
    ) {
        Box(Modifier.size(Tokens.size.appIcon)) {
            icon?.let { Image(it.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxSize()) }
        }
        Text(
            text = app.label,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = Tokens.type.label
        )
    }
}

private const val MAX_COLUMN_SCALE = 1.5f

@PreviewLightDark
@PreviewFontScale
@Composable
private fun DrawerPreview() {
    val apps =
        listOf("Calendar", "Chrome", "Google Maps", "Settings").map {
            InstalledApp(AppId(it, it, profile = 0), label = it, revision = "1")
        }
    OSysMobTheme {
        DrawerScreen(state = DrawerUiState(apps), loadIcon = { null }, onOpen = {}, onToggleDock = {})
    }
}
