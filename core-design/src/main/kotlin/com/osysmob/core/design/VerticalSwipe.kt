package com.osysmob.core.design

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity

/**
 * Reports a swipe up or down anywhere inside this element, so it works one-handed.
 *
 * A list inside scrolls first. Only the part of a swipe that the list cannot use counts, for example a swipe down
 * when the list is already at the top.
 */
@Composable
fun Modifier.verticalSwipe(onSwipeUp: (() -> Unit)? = null, onSwipeDown: (() -> Unit)? = null): Modifier {
    val up by rememberUpdatedState(onSwipeUp)
    val down by rememberUpdatedState(onSwipeDown)
    val distance = with(LocalDensity.current) { Tokens.size.swipe.toPx() }
    val speed = with(LocalDensity.current) { Tokens.size.swipe.toPx() * FLINGS_PER_SECOND }

    val swipe =
        remember(distance, speed) {
            object : NestedScrollConnection {
                var travelled = 0f

                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                    if (source == NestedScrollSource.UserInput) travelled += available.y
                    return Offset.Zero
                }

                // Called as the finger lifts, before any list starts to fling.
                override suspend fun onPreFling(available: Velocity): Velocity {
                    finish(available.y)
                    return Velocity.Zero
                }

                // A quick flick counts only if the list had already run out of room in that direction, so flicking
                // through a long list never leaves the screen.
                fun finish(velocity: Float) {
                    when {
                        travelled < -distance || (travelled < 0 && velocity < -speed) -> up?.invoke()
                        travelled > distance || (travelled > 0 && velocity > speed) -> down?.invoke()
                    }
                    travelled = 0f
                }
            }
        }

    // Swipes that start outside any list, for example on the dock.
    return nestedScroll(swipe).draggable(
        state = rememberDraggableState { delta -> swipe.travelled += delta },
        orientation = Orientation.Vertical,
        onDragStopped = { velocity -> swipe.finish(velocity) }
    )
}

/** A quick flick counts even when it is short. */
private const val FLINGS_PER_SECOND = 8f
