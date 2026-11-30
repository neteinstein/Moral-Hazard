package com.neteinstein.moralhazard.core.designsystem.ui.theme

import androidx.compose.ui.graphics.Color

// "Black card" palette: near-monochrome surfaces plus one strong colour per card type.
// Raw tones live here; components read them through MaterialTheme.colorScheme or MhTheme.accents.
internal object Palette {
    val Black = Color(0xFF000000)
    val Night = Color(0xFF0D0D0D)
    val Graphite = Color(0xFF121212)
    val Coal = Color(0xFF1A1A1A)
    val Iron = Color(0xFF2A2A2A)
    val Steel = Color(0xFF3A3A3A)
    val Fog = Color(0xFF9A9A9A)
    val Mist = Color(0xFFD6D6D6)
    val Chalk = Color(0xFFF5F5F5)

    val White = Color(0xFFFFFFFF)
    val Paper = Color(0xFFF4F4F4)
    val Pebble = Color(0xFFE8E8E8)
    val Concrete = Color(0xFFC8C8C8)
    val Slate = Color(0xFF5C5C5C)
    val Ink = Color(0xFF0A0A0A)

    // Accents on black: bright. Accents on white: darkened so text on them and them on white stay legible.
    val Red = Color(0xFFFF4D5E)
    val Blue = Color(0xFF4C8DFF)
    val Violet = Color(0xFFA47BFF)
    val Orange = Color(0xFFFF8A3D)
    val Teal = Color(0xFF2ED1B5)
    val Yellow = Color(0xFFF5C531)

    val RedDeep = Color(0xFFC8102E)
    val BlueDeep = Color(0xFF1F5FD6)
    val VioletDeep = Color(0xFF6A3FD0)
    val OrangeDeep = Color(0xFFB8500C)
    val TealDeep = Color(0xFF0B7F6B)
    val YellowDeep = Color(0xFF8A6A00)
}
