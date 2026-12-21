package com.osysmob.core.design

import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

private val LocalTokens = staticCompositionLocalOf { DesignTokens() }

/** The design tokens of the current theme. Screens take every color, text style, shape and distance from here. */
object Tokens {
    val color: ColorTokens
        @Composable @ReadOnlyComposable
        get() = LocalTokens.current.color

    val type: TypeTokens
        @Composable @ReadOnlyComposable
        get() = LocalTokens.current.type

    val shape: ShapeTokens
        @Composable @ReadOnlyComposable
        get() = LocalTokens.current.shape

    val spacing: SpacingTokens
        @Composable @ReadOnlyComposable
        get() = LocalTokens.current.spacing

    val size: SizeTokens
        @Composable @ReadOnlyComposable
        get() = LocalTokens.current.size
}

/**
 * The look of the whole shell. Every screen must be drawn inside this theme.
 *
 * The shell uses its own sea glass colors. With [dynamicColor], the colors follow the wallpaper instead, on Android 12
 * and newer.
 */
@Composable
fun OSysMobTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    // The configuration changes when the user picks a new wallpaper.
    val configuration = LocalConfiguration.current
    val tokens =
        remember(context, configuration, darkTheme, dynamicColor) {
            DesignTokens(color = colorTokens(context, darkTheme, dynamicColor))
        }
    OSysMobTheme(tokens, content)
}

/** Draws [content] with exactly these [tokens]. */
@Composable
fun OSysMobTheme(tokens: DesignTokens, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalTokens provides tokens) {
        MaterialTheme(
            colorScheme = remember(tokens.color) { tokens.color.toMaterial() },
            shapes = remember(tokens.shape) { tokens.shape.toMaterial() },
            typography = remember(tokens.type) { tokens.type.toMaterial() },
            content = content
        )
    }
}

private fun colorTokens(context: Context, darkTheme: Boolean, dynamicColor: Boolean): ColorTokens = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> wallpaperColorTokens(context, darkTheme)
    darkTheme -> ColorTokens.Dark
    else -> ColorTokens.Light
}
