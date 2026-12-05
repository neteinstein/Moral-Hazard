package com.neteinstein.moralhazard.core.designsystem.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The app icon (halo over two horns on a red glow), drawn in code with the same 108-unit geometry as the
 * launcher icon, favicon and iOS icon. The halo floats gently when [animated].
 */
@Composable
fun AppMark(modifier: Modifier = Modifier, size: Dp = 96.dp, animated: Boolean = true) {
    val float = rememberInfiniteTransition(label = "halo")
    val bob by float.animateFloat(
        initialValue = 0f,
        targetValue = if (animated) 1f else 0f,
        animationSpec = infiniteRepeatable(tween(HALO_MS), RepeatMode.Reverse),
        label = "bob",
    )
    Canvas(modifier.size(size)) {
        scale(this.size.width / VIEWPORT, pivot = Offset.Zero) {
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(Glow, Night),
                    center = Offset(VIEWPORT / 2, VIEWPORT * 0.85f),
                    radius = VIEWPORT * 0.83f,
                ),
                size = Size(VIEWPORT, VIEWPORT),
                cornerRadius = CornerRadius(24f),
            )
            val lift = -2.5f * bob
            drawOval(
                color = Halo,
                topLeft = Offset(34f, 23.5f + lift),
                size = Size(40f, 13f),
                style = Stroke(width = 4.5f),
            )
            drawPath(LeftHorn, Horn)
            drawPath(RightHorn, Horn)
        }
    }
}

private const val VIEWPORT = 108f
private const val HALO_MS = 1600
private val Glow = Color(0xFFB3121E)
private val Night = Color(0xFF0D0A10)
private val Halo = Color(0xFFFFB454)
private val Horn = Color(0xFFFF5A4E)

private val LeftHorn = Path().apply {
    moveTo(36f, 82f)
    cubicTo(24f, 70f, 25f, 54f, 34f, 46f)
    cubicTo(35f, 58f, 40f, 68f, 47f, 74f)
    close()
}

private val RightHorn = Path().apply {
    moveTo(72f, 82f)
    cubicTo(84f, 70f, 83f, 54f, 74f, 46f)
    cubicTo(73f, 58f, 68f, 68f, 61f, 74f)
    close()
}
