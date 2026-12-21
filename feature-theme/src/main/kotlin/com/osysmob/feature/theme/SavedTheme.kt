package com.osysmob.feature.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.osysmob.core.data.theme.ThemeSettings
import com.osysmob.core.design.OSysMobTheme

/**
 * Draws [content] with the theme the user saved, and redraws it as soon as the theme changes. Until the saved theme has
 * loaded, which takes a moment only when the app starts, the default theme is used.
 */
@Composable
fun SavedTheme(content: @Composable () -> Unit) {
    val viewModel = hiltViewModel<ThemeViewModel>()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    OSysMobTheme(style = (settings ?: ThemeSettings()).toStyle(), content = content)
}
