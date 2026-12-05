package com.neteinstein.moralhazard.core.designsystem.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier

/**
 * Full-bleed screen backdrop: the theme background, edge to edge. Content is drawn on top, with the matching
 * content colour so un-styled text stays readable in dark mode (a transparent Scaffold inherits it).
 */
@Composable
fun MhBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
        Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), content = content)
    }
}
