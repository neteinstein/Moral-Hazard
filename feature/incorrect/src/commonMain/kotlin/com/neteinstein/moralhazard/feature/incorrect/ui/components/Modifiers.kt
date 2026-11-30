package com.neteinstein.moralhazard.feature.incorrect.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/** Flips horizontally, e.g. to turn a back arrow into a forward one. */
internal fun Modifier.graphicsMirror(): Modifier = graphicsLayer { scaleX = -1f }
