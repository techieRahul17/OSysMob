package com.osysmob.feature.home

import android.graphics.Bitmap
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.osysmob.core.data.apps.InstalledApp
import com.osysmob.core.design.Tokens

/**
 * Four apps and the way to all apps, in one panel at the bottom where a thumb reaches. The all apps button is the only
 * accent on the home screen.
 */
@Composable
internal fun Dock(
    apps: List<InstalledApp?>,
    actions: DockActions,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.fillMaxWidth(), shape = Tokens.shape.panel, color = Tokens.color.card) {
        Row(
            modifier = Modifier.padding(Tokens.spacing.s),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            apps.forEach { app ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    if (app == null) EmptySlot(onOpenDrawer) else DockApp(app, actions)
                }
            }
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                AllAppsButton(onOpenDrawer)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockApp(app: InstalledApp, actions: DockActions) {
    var menuOpen by remember { mutableStateOf(false) }
    val icon by produceState<Bitmap?>(initialValue = null, app) { value = actions.loadIcon(app) }
    Box {
        Box(
            modifier =
                Modifier
                    .size(Tokens.size.touchTarget)
                    .clip(CircleShape)
                    .combinedClickable(
                        role = Role.Button,
                        onLongClickLabel = stringResource(R.string.home_dock_options),
                        onLongClick = { menuOpen = true },
                        onClick = { actions.onOpenApp(app) }
                    )
                    .semantics { contentDescription = app.label },
            contentAlignment = Alignment.Center
        ) {
            icon?.let { Image(it.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxSize()) }
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.home_dock_remove)) },
                onClick = {
                    menuOpen = false
                    actions.onRemove(app)
                }
            )
        }
    }
}

/** An empty slot leads to all apps, where any app can be added to the dock. */
@Composable
private fun EmptySlot(onOpenDrawer: () -> Unit) {
    val description = stringResource(R.string.home_dock_empty)
    Box(
        modifier =
            Modifier
                .size(Tokens.size.touchTarget)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onOpenDrawer)
                .semantics { contentDescription = description }
                .padding(Tokens.spacing.s)
                .border(Tokens.size.line, Tokens.color.outline, CircleShape)
    )
}

@Composable
private fun AllAppsButton(onOpenDrawer: () -> Unit) {
    Box(
        modifier =
            Modifier
                .size(Tokens.size.touchTarget)
                .clip(CircleShape)
                .background(Tokens.color.accent)
                .clickable(role = Role.Button, onClick = onOpenDrawer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_apps),
            contentDescription = stringResource(R.string.home_open_drawer),
            tint = Tokens.color.onAccent
        )
    }
}
