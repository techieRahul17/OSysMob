package com.osysmob.core.design

import android.content.Context
import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast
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
 * [style] holds the user's choices from the theme editor. By default the shell uses its own sea glass colors.
 */
@Composable
fun OSysMobTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    style: ThemeStyle = ThemeStyle(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    // The configuration changes when the user picks a new wallpaper.
    val configuration = LocalConfiguration.current
    val tokens =
        remember(context, configuration, darkTheme, style) {
            DesignTokens(
                color = colorTokens(context, darkTheme, style),
                shape = ShapeTokens.scaled(style.cornerScale),
                spacing = SpacingTokens().scaled(style.spacingScale)
            )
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

/** True on Android 12 and newer, which can take colors from the wallpaper. */
@get:ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
val canUseWallpaperColors: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

private fun colorTokens(context: Context, darkTheme: Boolean, style: ThemeStyle): ColorTokens = when {
    style.wallpaperColors && canUseWallpaperColors -> wallpaperColorTokens(context, darkTheme)
    darkTheme -> ColorTokens.Dark.withAccent(style.accent)
    else -> ColorTokens.Light.withAccent(style.accent)
}
