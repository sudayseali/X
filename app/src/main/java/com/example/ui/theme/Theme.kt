package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EmeraldLightColors = lightColorScheme(
    primary = EmeraldPrimaryLight,
    secondary = EmeraldSecondaryLight,
    background = EmeraldBackgroundLight,
    surface = EmeraldSurfaceLight,
    onBackground = EmeraldOnBackgroundLight,
    onSurface = EmeraldOnBackgroundLight
)

private val EmeraldDarkColors = darkColorScheme(
    primary = EmeraldPrimaryDark,
    secondary = EmeraldSecondaryDark,
    background = EmeraldBackgroundDark,
    surface = EmeraldSurfaceDark,
    onBackground = EmeraldOnBackgroundDark,
    onSurface = EmeraldOnBackgroundDark
)

private val OceanLightColors = lightColorScheme(
    primary = OceanPrimaryLight,
    secondary = OceanSecondaryLight,
    background = OceanBackgroundLight,
    surface = OceanSurfaceLight,
    onBackground = OceanOnBackgroundLight,
    onSurface = OceanOnBackgroundLight
)

private val OceanDarkColors = darkColorScheme(
    primary = OceanPrimaryDark,
    secondary = OceanSecondaryDark,
    background = OceanBackgroundDark,
    surface = OceanSurfaceDark,
    onBackground = OceanOnBackgroundDark,
    onSurface = OceanOnBackgroundDark
)

private val SandLightColors = lightColorScheme(
    primary = SandPrimaryLight,
    secondary = SandSecondaryLight,
    background = SandBackgroundLight,
    surface = SandSurfaceLight,
    onBackground = SandOnBackgroundLight,
    onSurface = SandOnBackgroundLight
)

private val SandDarkColors = darkColorScheme(
    primary = SandPrimaryDark,
    secondary = SandSecondaryDark,
    background = SandBackgroundDark,
    surface = SandSurfaceDark,
    onBackground = SandOnBackgroundDark,
    onSurface = SandOnBackgroundDark
)

private val SlateLightColors = lightColorScheme(
    primary = SlatePrimaryLight,
    secondary = SlateSecondaryLight,
    background = SlateBackgroundLight,
    surface = SlateSurfaceLight,
    onBackground = SlateOnBackgroundLight,
    onSurface = SlateOnBackgroundLight
)

private val SlateDarkColors = darkColorScheme(
    primary = SlatePrimaryDark,
    secondary = SlateSecondaryDark,
    background = SlateBackgroundDark,
    surface = SlateSurfaceDark,
    onBackground = SlateOnBackgroundDark,
    onSurface = SlateOnBackgroundDark
)

@Composable
fun XisnulMuslimTheme(
    themeName: String,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeName) {
        "DeepOcean" -> if (darkTheme) OceanDarkColors else OceanLightColors
        "WarmSand" -> if (darkTheme) SandDarkColors else SandLightColors
        "DarkSlate" -> if (darkTheme) SlateDarkColors else SlateLightColors
        else -> if (darkTheme) EmeraldDarkColors else EmeraldLightColors // Default Emerald
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
