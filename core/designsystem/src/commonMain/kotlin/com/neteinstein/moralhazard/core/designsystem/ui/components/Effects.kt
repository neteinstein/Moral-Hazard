package com.neteinstein.moralhazard.core.designsystem.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay

/**
 * Springs the content in (scale + fade + a slight tilt) every time [key] changes. Cheap eye candy for cards
 * that appear one after another.
 */
@Composable
fun Modifier.popIn(key: Any?, delayMillis: Int = 0, fromScale: Float = 0.8f, fromRotation: Float = -3f): Modifier {
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        progress.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    return graphicsLayer {
        val p = progress.value
        alpha = p.coerceIn(0f, 1f)
        val scale = fromScale + (1f - fromScale) * p
        scaleX = scale
        scaleY = scale
        rotationZ = fromRotation * (1f - p)
    }
}

/** A quick horizontal shake every time [trigger] changes (skipped for the first value). */
@Composable
fun Modifier.wiggle(trigger: Any?): Modifier {
    val offset = remember { Animatable(0f) }
    val first = remember { mutableFirst() }
    LaunchedEffect(trigger) {
        if (first.consume()) return@LaunchedEffect
        offset.animateTo(
            0f,
            keyframes {
                durationMillis = WIGGLE_MS
                -14f at 60
                12f at 130
                -8f at 200
                5f at 270
                0f at WIGGLE_MS
            },
        )
    }
    return graphicsLayer { translationX = offset.value }
}

/**
 * Confetti that bursts from [origin] (fractions of the canvas, default centre) every time [trigger] changes.
 * Draws nothing while idle, so it can sit on top of anything. [trigger] of 0 never bursts.
 */
@Composable
fun ConfettiBurst(trigger: Int, colors: List<Color>, modifier: Modifier = Modifier, origin: Offset = Offset(0.5f, 0.4f), pieces: Int = 42) {
    val progress = remember { Animatable(1f) }
    val particles = remember(trigger) { particles(trigger, pieces, colors) }
    LaunchedEffect(trigger) {
        if (trigger == 0) return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(1f, tween(BURST_MS, easing = FastOutLinearInEasing))
    }
    Canvas(modifier) {
        val t = progress.value
        if (t >= 1f || trigger == 0) return@Canvas
        val start = Offset(size.width * origin.x, size.height * origin.y)
        val reach = size.minDimension * 0.6f
        particles.forEach { p ->
            val distance = reach * p.speed * t
            val gravity = size.height * 0.45f * t * t
            val position = start + Offset(cos(p.angle) * distance, sin(p.angle) * distance + gravity)
            rotate(p.spin * t * 360f, pivot = position) {
                drawRect(
                    color = p.color.copy(alpha = (1f - t).coerceIn(0f, 1f)),
                    topLeft = position - Offset(p.size / 2, p.size / 4),
                    size = Size(p.size, p.size / 2),
                )
            }
        }
    }
}

private class Particle(val angle: Float, val speed: Float, val spin: Float, val size: Float, val color: Color)

private fun particles(seed: Int, count: Int, colors: List<Color>): List<Particle> {
    if (colors.isEmpty()) return emptyList()
    val random = Random(seed)
    return List(count) {
        Particle(
            angle = (random.nextFloat() * 2f * PI.toFloat()),
            speed = 0.35f + random.nextFloat() * 0.65f,
            spin = random.nextFloat() * 2f - 1f,
            size = 10f + random.nextFloat() * 14f,
            color = colors[random.nextInt(colors.size)],
        )
    }
}

private class FirstFlag {
    private var first = true

    fun consume(): Boolean = first.also { first = false }
}

private fun mutableFirst() = FirstFlag()

private const val WIGGLE_MS = 340
private const val BURST_MS = 1100

/** A rubber stamp that slams onto whatever is under it: big, tilted, bordered text that springs down to size. */
@Composable
fun Stamp(text: String, color: Color, modifier: Modifier = Modifier, tilt: Float = -12f) {
    val slam = remember(text) { Animatable(0f) }
    LaunchedEffect(text) {
        slam.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
    }
    Box(
        modifier
            .graphicsLayer {
                val p = slam.value
                val scale = STAMP_FROM_SCALE + (1f - STAMP_FROM_SCALE) * p
                scaleX = scale
                scaleY = scale
                alpha = p.coerceIn(0f, 1f)
                rotationZ = tilt
            }
            .border(BorderStroke(3.dp, color), RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Text(text, color = color, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
    }
}

private const val STAMP_FROM_SCALE = 2.4f
