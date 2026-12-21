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
import com.osysmob.feature.command.CommandBarScreen
import com.osysmob.feature.drawer.DrawerRoute
import com.osysmob.feature.home.HomeRoute
import com.osysmob.feature.home.OnHomePressed
import com.osysmob.feature.theme.ThemeEditorRoute

/** Switches between the home screen, the app drawer, the command bar and the theme editor. */
@Composable
internal fun Shell() {
    var place by rememberSaveable { mutableStateOf(Place.HOME) }
    val savedState = rememberSaveableStateHolder()
    val goHome = { place = Place.HOME }

    OnHomePressed(goHome)

    AnimatedContent(
        targetState = place,
        transitionSpec = {
            // Each place slides in from the side it lies on, so the motion matches the swipe that opened it.
            when {
                targetState == Place.DRAWER -> slideInVertically { it / 2 } + fadeIn() togetherWith fadeOut()
                targetState == Place.COMMAND_BAR -> slideInVertically { -it / 2 } + fadeIn() togetherWith fadeOut()
                targetState == Place.THEME || initialState == Place.THEME -> fadeIn() togetherWith fadeOut()
                initialState == Place.DRAWER -> fadeIn() togetherWith slideOutVertically { it / 2 } + fadeOut()
                else -> fadeIn() togetherWith slideOutVertically { -it / 2 } + fadeOut()
            }
        },
        label = "place"
    ) { shown ->
        when (shown) {
            Place.DRAWER -> DrawerRoute(onClose = goHome)

            Place.COMMAND_BAR -> CommandBarScreen(onClose = goHome)

            Place.THEME -> ThemeEditorRoute(onClose = goHome)

            // Closing the drawer or the command bar returns to the page the user was on.
            Place.HOME ->
                savedState.SaveableStateProvider("home") {
                    HomeRoute(
                        onOpenDrawer = { place = Place.DRAWER },
                        onOpenCommandBar = { place = Place.COMMAND_BAR },
                        onOpenThemeEditor = { place = Place.THEME }
                    )
                }
        }
    }
}
