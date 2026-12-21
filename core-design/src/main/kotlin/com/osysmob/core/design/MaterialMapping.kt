package com.osysmob.core.design

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme

// Material components such as buttons and text fields read the Material theme. These functions fill it from our
// tokens, so the components follow the tokens too.

internal fun ColorTokens.toMaterial(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = accent,
        onPrimary = onAccent,
        background = background,
        onBackground = text,
        surface = background,
        onSurface = text,
        onSurfaceVariant = mutedText,
        surfaceContainer = card,
        surfaceContainerHighest = card,
        surfaceTint = accent,
        outline = outline
    )
}

internal fun TypeTokens.toMaterial() = Typography(
    displayLarge = display,
    headlineMedium = title,
    titleLarge = heading,
    titleMedium = action,
    bodyLarge = body,
    labelLarge = action,
    labelMedium = label
)

internal fun ShapeTokens.toMaterial() = Shapes(
    extraSmall = item,
    small = item,
    medium = card,
    large = card,
    extraLarge = card
)

/** Colors that Android derives from the user's wallpaper. */
@RequiresApi(Build.VERSION_CODES.S)
internal fun wallpaperColorTokens(context: Context, darkTheme: Boolean): ColorTokens {
    val scheme = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    return ColorTokens(
        isDark = darkTheme,
        background = scheme.background,
        text = scheme.onBackground,
        mutedText = scheme.onSurfaceVariant,
        card = scheme.surfaceContainer,
        accent = scheme.primary,
        onAccent = scheme.onPrimary,
        outline = scheme.outline
    )
}
