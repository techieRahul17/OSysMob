package com.osysmob.feature.home

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.osysmob.core.design.OSysMobTheme

/** Connects the home screen to Android. [HomeScreen] holds the layout and stays free of system calls. */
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
        onChooseHomeApp = { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) },
        onOpenDrawer = onOpenDrawer
    )
}

@Composable
internal fun HomeScreen(
    state: HomeUiState,
    onChooseHomeApp: () -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.safeDrawingPadding()) {
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                Text(
                    text = stringResource(R.string.home_title),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineMedium
                )
                if (!state.isDefaultHome) {
                    SetupCard(onChooseHomeApp)
                }
            }
            TextButton(onClick = onOpenDrawer, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                Text(stringResource(R.string.home_open_drawer), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun SetupCard(onChooseHomeApp: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = stringResource(R.string.home_setup_title),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = stringResource(R.string.home_setup_body),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge
            )
            Button(onClick = onChooseHomeApp, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(stringResource(R.string.home_setup_action))
            }
        }
    }
}

@PreviewLightDark
@PreviewFontScale
@Composable
private fun SetupPreview() {
    OSysMobTheme {
        HomeScreen(state = HomeUiState(isDefaultHome = false), onChooseHomeApp = {}, onOpenDrawer = {})
    }
}
