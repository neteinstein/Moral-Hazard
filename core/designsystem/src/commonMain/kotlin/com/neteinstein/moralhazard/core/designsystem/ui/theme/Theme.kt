package com.neteinstein.moralhazard.core.designsystem.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal val DarkColors: ColorScheme = darkColorScheme(
    primary = Palette.Chalk,
    onPrimary = Palette.Black,
    primaryContainer = Palette.Coal,
    onPrimaryContainer = Palette.Chalk,
    secondary = Palette.Yellow,
    onSecondary = Palette.Black,
    secondaryContainer = Palette.Iron,
    onSecondaryContainer = Palette.Chalk,
    tertiary = Palette.Teal,
    onTertiary = Palette.Black,
    tertiaryContainer = Palette.Iron,
    onTertiaryContainer = Palette.Chalk,
    error = Palette.Red,
    onError = Palette.Black,
    background = Palette.Black,
    onBackground = Palette.Chalk,
    surface = Palette.Black,
    onSurface = Palette.Chalk,
    surfaceVariant = Palette.Coal,
    onSurfaceVariant = Palette.Fog,
    surfaceContainerLowest = Palette.Black,
    surfaceContainerLow = Palette.Night,
    surfaceContainer = Palette.Graphite,
    surfaceContainerHigh = Palette.Coal,
    surfaceContainerHighest = Palette.Iron,
    outline = Palette.Steel,
    outlineVariant = Palette.Iron,
)

internal val LightColors: ColorScheme = lightColorScheme(
    primary = Palette.Ink,
    onPrimary = Palette.White,
    primaryContainer = Palette.Pebble,
    onPrimaryContainer = Palette.Ink,
    secondary = Palette.YellowDeep,
    onSecondary = Palette.White,
    secondaryContainer = Palette.Pebble,
    onSecondaryContainer = Palette.Ink,
    tertiary = Palette.TealDeep,
    onTertiary = Palette.White,
    tertiaryContainer = Palette.Pebble,
    onTertiaryContainer = Palette.Ink,
    error = Palette.RedDeep,
    onError = Palette.White,
    background = Palette.White,
    onBackground = Palette.Ink,
    surface = Palette.White,
    onSurface = Palette.Ink,
    surfaceVariant = Palette.Pebble,
    onSurfaceVariant = Palette.Slate,
    surfaceContainerLowest = Palette.White,
    surfaceContainerLow = Palette.Paper,
    surfaceContainer = Palette.Paper,
    surfaceContainerHigh = Palette.Pebble,
    surfaceContainerHighest = Palette.Concrete,
    outline = Palette.Slate,
    outlineVariant = Palette.Concrete,
)

private val MoralHazardShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

/**
 * App theme. Brand colours are deliberate (no dynamic colour): black (or white) surfaces with one strong
 * colour per card type, exposed as [MhTheme.accents].
 * Colour changes animate so light/dark switches cross-fade instead of snapping.
 */
@Composable
fun MoralHazardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val target = if (darkTheme) DarkColors else LightColors
    CompositionLocalProvider(LocalMhAccents provides if (darkTheme) DarkAccents else LightAccents) {
        MaterialTheme(
            colorScheme = target.animated(),
            typography = MoralHazardTypography,
            shapes = MoralHazardShapes,
            content = content,
        )
    }
}

@Composable
private fun ColorScheme.animated(): ColorScheme {
    val spec = tween<Color>(durationMillis = 450)
    val primary by animateColorAsState(primary, spec)
    val onPrimary by animateColorAsState(onPrimary, spec)
    val primaryContainer by animateColorAsState(primaryContainer, spec)
    val secondary by animateColorAsState(secondary, spec)
    val tertiary by animateColorAsState(tertiary, spec)
    val background by animateColorAsState(background, spec)
    val onBackground by animateColorAsState(onBackground, spec)
    val surface by animateColorAsState(surface, spec)
    val onSurface by animateColorAsState(onSurface, spec)
    val surfaceVariant by animateColorAsState(surfaceVariant, spec)
    val onSurfaceVariant by animateColorAsState(onSurfaceVariant, spec)
    val surfaceContainer by animateColorAsState(surfaceContainer, spec)
    val surfaceContainerHigh by animateColorAsState(surfaceContainerHigh, spec)
    return copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        secondary = secondary,
        tertiary = tertiary,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
    )
}
