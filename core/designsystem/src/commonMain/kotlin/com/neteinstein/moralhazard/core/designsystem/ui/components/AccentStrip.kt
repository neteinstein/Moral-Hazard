package com.neteinstein.moralhazard.core.designsystem.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme

/** The brand mark: a short bar split into every card-type colour. Decorative. */
@Composable
fun AccentStrip(
    modifier: Modifier = Modifier,
    colors: List<Color> = MhTheme.accents.all,
    width: Dp = 180.dp,
    height: Dp = 6.dp,
) {
    Row(modifier.width(width).height(height).clip(RoundedCornerShape(height / 2))) {
        colors.forEach { color ->
            Box(Modifier.weight(1f).fillMaxHeight().background(color))
        }
    }
}
