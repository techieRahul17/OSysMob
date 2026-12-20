package com.osysmob

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.util.Consumer
import com.osysmob.feature.drawer.DrawerRoute
import com.osysmob.feature.home.HomeRoute

/** Switches between the home screen and the app drawer. */
@Composable
internal fun Shell() {
    var drawerOpen by rememberSaveable { mutableStateOf(false) }

    OnHomePressed { drawerOpen = false }

    AnimatedContent(
        targetState = drawerOpen,
        transitionSpec = {
            // The drawer rises from the bottom, where its button is, and returns there.
            if (targetState) {
                slideInVertically { it / 2 } + fadeIn() togetherWith fadeOut()
            } else {
                fadeIn() togetherWith slideOutVertically { it / 2 } + fadeOut()
            }
        },
        label = "drawer"
    ) { open ->
        if (open) {
            DrawerRoute(onClose = { drawerOpen = false })
        } else {
            HomeRoute(onOpenDrawer = { drawerOpen = true })
        }
    }
}

/** Android sends a new intent to the running home screen each time the user presses Home. */
@Composable
private fun OnHomePressed(action: () -> Unit) {
    val activity = LocalActivity.current as ComponentActivity
    DisposableEffect(activity) {
        val listener = Consumer<Intent> { action() }
        activity.addOnNewIntentListener(listener)
        onDispose { activity.removeOnNewIntentListener(listener) }
    }
}
