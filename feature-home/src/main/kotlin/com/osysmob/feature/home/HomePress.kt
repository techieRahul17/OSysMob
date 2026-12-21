package com.osysmob.feature.home

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.core.util.Consumer

/** Runs [action] when the user presses Home. Android then sends a new intent to the running home screen. */
@Composable
fun OnHomePressed(action: () -> Unit) {
    val activity = LocalActivity.current as? ComponentActivity ?: return
    val currentAction by rememberUpdatedState(action)
    DisposableEffect(activity) {
        val listener = Consumer<Intent> { currentAction() }
        activity.addOnNewIntentListener(listener)
        onDispose { activity.removeOnNewIntentListener(listener) }
    }
}
