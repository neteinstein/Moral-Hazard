package com.neteinstein.moralhazard.core.designsystem.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The strip colours: one per card type in Incorrect Questions, reused as each game's accent.
 * [onAccent] is the text colour that reads on any of them.
 */
@Immutable
data class MhAccents(
    val red: Color,
    val blue: Color,
    val violet: Color,
    val orange: Color,
    val teal: Color,
    val yellow: Color,
    val onAccent: Color,
) {
    /** Every accent in a stable order, for decorative multi-colour strips. */
    val all: List<Color> get() = listOf(red, blue, violet, orange, teal, yellow)
}

internal val DarkAccents = MhAccents(
    red = Palette.Red,
    blue = Palette.Blue,
    violet = Palette.Violet,
    orange = Palette.Orange,
    teal = Palette.Teal,
    yellow = Palette.Yellow,
    onAccent = Palette.Black,
)

internal val LightAccents = MhAccents(
    red = Palette.RedDeep,
    blue = Palette.BlueDeep,
    violet = Palette.VioletDeep,
    orange = Palette.OrangeDeep,
    teal = Palette.TealDeep,
    yellow = Palette.YellowDeep,
    onAccent = Palette.White,
)

internal val LocalMhAccents = staticCompositionLocalOf { DarkAccents }

/** Theme values Material 3 has no slot for. */
object MhTheme {
    val accents: MhAccents
        @Composable
        @ReadOnlyComposable
        get() = LocalMhAccents.current
}
