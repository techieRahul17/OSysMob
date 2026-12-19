package com.osysmob.core.design

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val Ink = Color(0xFF14213D)
private val Night = Color(0xFF0D1526)
private val NightRaised = Color(0xFF1B2740)
private val Paper = Color(0xFFF7F5F0)
private val PaperRaised = Color(0xFFFFFFFF)
private val Amber = Color(0xFFFCA311)
private val MutedOnPaper = Color(0xFF4A5468)
private val MutedOnNight = Color(0xFFB8C0D0)

internal val LightColors =
    lightColorScheme(
        primary = Ink,
        onPrimary = Paper,
        background = Paper,
        onBackground = Ink,
        surface = Paper,
        onSurface = Ink,
        onSurfaceVariant = MutedOnPaper,
        surfaceContainer = PaperRaised,
    )

internal val DarkColors =
    darkColorScheme(
        primary = Amber,
        onPrimary = Ink,
        background = Night,
        onBackground = Paper,
        surface = Night,
        onSurface = Paper,
        onSurfaceVariant = MutedOnNight,
        surfaceContainer = NightRaised,
    )
