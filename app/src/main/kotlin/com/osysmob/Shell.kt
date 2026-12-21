package com.osysmob

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import com.osysmob.feature.drawer.DrawerRoute
import com.osysmob.feature.home.HomeRoute
import com.osysmob.feature.home.OnHomePressed

/** Switches between the home screen and the app drawer. */
@Composable
internal fun Shell() {
    var drawerOpen by rememberSaveable { mutableStateOf(false) }
    val savedState = rememberSaveableStateHolder()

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
            // Closing the drawer returns to the page the user was on.
            savedState.SaveableStateProvider("home") {
                HomeRoute(onOpenDrawer = { drawerOpen = true })
            }
        }
    }
}
