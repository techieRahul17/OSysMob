package com.osysmob.feature.drawer

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.osysmob.core.data.apps.AppId
import com.osysmob.core.data.apps.InstalledApp
import com.osysmob.core.design.OSysMobTheme

/** Connects the app drawer to Android. [DrawerScreen] holds the layout. */
@Composable
fun DrawerRoute(onClose: () -> Unit) {
    val viewModel = hiltViewModel<DrawerViewModel>()
    val apps by viewModel.apps.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current

    BackHandler(onBack = onClose)

    DrawerScreen(
        apps = apps,
        loadIcon = viewModel::icon,
        onOpen = { app ->
            if (viewModel.open(app)) {
                onClose()
            } else {
                val message = resources.getString(R.string.drawer_open_failed, app.label)
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    )
}

@Composable
internal fun DrawerScreen(
    apps: List<InstalledApp>?,
    loadIcon: suspend (InstalledApp) -> Bitmap?,
    onOpen: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(apps, query) { apps?.matching(query) }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.safeDrawingPadding()) {
            SearchField(
                query = query,
                onQueryChange = { query = it },
                // Without a query the first app is arbitrary, so Go does nothing.
                onSubmit = { if (query.isNotBlank()) results?.firstOrNull()?.let(onOpen) }
            )
            when {
                results == null -> Unit
                results.isEmpty() -> NoResults(query.trim())
                else -> AppGrid(results, loadIcon, onOpen)
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit, onSubmit: () -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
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
        shape = MaterialTheme.shapes.extraLarge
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
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyLarge
    )
}

@Composable
private fun AppGrid(
    apps: List<InstalledApp>,
    loadIcon: suspend (InstalledApp) -> Bitmap?,
    onOpen: (InstalledApp) -> Unit
) {
    // Larger text gets wider columns, so names stay readable.
    val columnWidth = 80.dp * LocalDensity.current.fontScale.coerceIn(1f, MAX_COLUMN_SCALE)
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = columnWidth),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp)
    ) {
        items(apps, key = { "${it.id.profile}/${it.id.packageName}/${it.id.activityName}" }) { app ->
            AppItem(app, loadIcon, onClick = { onOpen(app) })
        }
    }
}

@Composable
private fun AppItem(app: InstalledApp, loadIcon: suspend (InstalledApp) -> Bitmap?, onClick: () -> Unit) {
    val icon by produceState<Bitmap?>(initialValue = null, app) { value = loadIcon(app) }
    Column(
        modifier =
            Modifier
                .clip(MaterialTheme.shapes.large)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 4.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.size(48.dp)) {
            icon?.let { Image(it.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxSize()) }
        }
        Text(
            text = app.label,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelMedium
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
        DrawerScreen(apps = apps, loadIcon = { null }, onOpen = {})
    }
}
