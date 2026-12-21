package com.osysmob.feature.theme

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.osysmob.core.data.theme.AccentChoice
import com.osysmob.core.data.theme.CornerChoice
import com.osysmob.core.data.theme.DensityChoice
import com.osysmob.core.data.theme.ThemeSettings
import com.osysmob.core.design.OSysMobTheme
import com.osysmob.core.design.Tokens
import com.osysmob.core.design.canUseWallpaperColors

/** Connects the theme editor to the saved theme. [ThemeEditorScreen] draws it. */
@Composable
fun ThemeEditorRoute(onClose: () -> Unit) {
    val viewModel = hiltViewModel<ThemeViewModel>()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    BackHandler(onBack = onClose)

    settings?.let { ThemeEditorScreen(it, onChange = viewModel::update, onClose = onClose) }
}

/** Every choice applies at once to the whole shell, so this screen is its own preview. */
@Composable
internal fun ThemeEditorScreen(
    settings: ThemeSettings,
    onChange: ((ThemeSettings) -> ThemeSettings) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.fillMaxSize(), color = Tokens.color.background) {
        Column(modifier = Modifier.safeDrawingPadding()) {
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(Tokens.spacing.l),
                verticalArrangement = Arrangement.spacedBy(Tokens.spacing.l)
            ) {
                Text(stringResource(R.string.theme_title), style = Tokens.type.title)
                Sample()
                AccentSection(settings, onChange)
                ChoiceSection(
                    title = R.string.theme_corners,
                    options = CORNER_LABELS,
                    selected = settings.corners,
                    onSelect = { choice -> onChange { it.copy(corners = choice) } }
                )
                ChoiceSection(
                    title = R.string.theme_density,
                    options = DENSITY_LABELS,
                    selected = settings.density,
                    onSelect = { choice -> onChange { it.copy(density = choice) } }
                )
                WallpaperSection(settings, onChange)
            }
            BottomBar(onReset = { onChange { ThemeSettings() } }, onDone = onClose)
        }
    }
}

/** A card and a button, to show the accent, the corners and the spacing together. */
@Composable
private fun Sample() {
    Surface(modifier = Modifier.fillMaxWidth(), shape = Tokens.shape.card, color = Tokens.color.card) {
        Column(
            modifier = Modifier.padding(Tokens.spacing.l),
            verticalArrangement = Arrangement.spacedBy(Tokens.spacing.m)
        ) {
            Text(stringResource(R.string.theme_preview), color = Tokens.color.mutedText, style = Tokens.type.body)
            Button(
                onClick = {},
                modifier = Modifier.heightIn(min = Tokens.size.touchTarget),
                shape = Tokens.shape.control
            ) {
                Text(stringResource(R.string.theme_preview_action))
            }
        }
    }
}

@Composable
private fun AccentSection(settings: ThemeSettings, onChange: ((ThemeSettings) -> ThemeSettings) -> Unit) {
    val fromWallpaper = settings.wallpaperColors && canUseWallpaperColors
    Section(R.string.theme_accent) {
        Row(
            modifier = Modifier.fillMaxWidth().selectableGroup().alpha(if (fromWallpaper) DISABLED else 1f),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AccentChoice.entries.forEach { choice ->
                Swatch(
                    choice = choice,
                    selected = choice == settings.accent,
                    enabled = !fromWallpaper,
                    onSelect = { onChange { it.copy(accent = choice) } }
                )
            }
        }
        if (fromWallpaper) {
            Text(
                stringResource(R.string.theme_accent_from_wallpaper),
                color = Tokens.color.mutedText,
                style = Tokens.type.body
            )
        }
    }
}

@Composable
private fun WallpaperSection(settings: ThemeSettings, onChange: ((ThemeSettings) -> ThemeSettings) -> Unit) {
    val available = canUseWallpaperColors
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = Tokens.size.touchTarget)
                .toggleable(
                    value = settings.wallpaperColors && available,
                    enabled = available,
                    role = Role.Switch,
                    onValueChange = { on -> onChange { it.copy(wallpaperColors = on) } }
                ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Tokens.spacing.m)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.theme_wallpaper), style = Tokens.type.heading)
            Text(
                text =
                    stringResource(
                        if (available) R.string.theme_wallpaper_body else R.string.theme_wallpaper_unavailable
                    ),
                color = Tokens.color.mutedText,
                style = Tokens.type.body
            )
        }
        // The whole row is the switch, so the switch itself takes no touches.
        Switch(checked = settings.wallpaperColors && available, onCheckedChange = null, enabled = available)
    }
}

@Composable
private fun BottomBar(onReset: () -> Unit, onDone: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(Tokens.spacing.m),
        shape = Tokens.shape.panel,
        color = Tokens.color.card
    ) {
        Row(
            modifier = Modifier.padding(Tokens.spacing.s),
            horizontalArrangement = Arrangement.spacedBy(Tokens.spacing.s)
        ) {
            TextButton(
                onClick = onReset,
                modifier = Modifier.weight(1f).heightIn(min = Tokens.size.touchTarget),
                shape = Tokens.shape.control
            ) {
                Text(stringResource(R.string.theme_reset))
            }
            Button(
                onClick = onDone,
                modifier = Modifier.weight(1f).heightIn(min = Tokens.size.touchTarget),
                shape = Tokens.shape.control
            ) {
                Text(stringResource(R.string.theme_done))
            }
        }
    }
}

private val CORNER_LABELS =
    mapOf(
        CornerChoice.SHARP to R.string.theme_corners_sharp,
        CornerChoice.SOFT to R.string.theme_corners_soft,
        CornerChoice.ROUND to R.string.theme_corners_round
    )

private val DENSITY_LABELS =
    mapOf(
        DensityChoice.COMPACT to R.string.theme_density_compact,
        DensityChoice.COMFORTABLE to R.string.theme_density_comfortable,
        DensityChoice.SPACIOUS to R.string.theme_density_spacious
    )

private const val DISABLED = 0.4f

@PreviewLightDark
@PreviewFontScale
@Composable
private fun ThemeEditorPreview() {
    OSysMobTheme {
        ThemeEditorScreen(ThemeSettings(), onChange = {}, onClose = {})
    }
}
