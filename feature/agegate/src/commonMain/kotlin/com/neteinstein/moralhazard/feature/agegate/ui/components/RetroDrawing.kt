package com.neteinstein.moralhazard.feature.agegate.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.neteinstein.moralhazard.feature.agegate.domain.model.RetroObject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The colours a drawing uses: the object's [body], its [ink] outlines and details, and [paper] for labels. */
internal data class RetroInk(val body: Color, val ink: Color, val paper: Color)

/**
 * A flat drawing of [item], in code like the game glyphs. [description] is what screen readers hear: it must
 * not give the answer away.
 */
@Composable
internal fun RetroDrawing(item: RetroObject, colors: RetroInk, description: String, modifier: Modifier = Modifier) {
    Canvas(modifier.semantics { contentDescription = description }) {
        // Every drawing is laid out on a square, centred in whatever space it gets.
        val side = size.minDimension
        val origin = Offset((size.width - side) / 2, (size.height - side) / 2)
        val scope = RetroCanvas(this, origin, side, colors)
        when (item) {
            RetroObject.FloppyDisk -> scope.floppyDisk()
            RetroObject.Cassette -> scope.cassette()
            RetroObject.Walkman -> scope.walkman()
            RetroObject.RotaryPhone -> scope.rotaryPhone()
            RetroObject.VhsTape -> scope.vhsTape()
        }
    }
}

/** Draws in fractions of a square of [side] at [origin]: (0, 0) is its top left, (1, 1) its bottom right. */
private class RetroCanvas(val scope: DrawScope, val origin: Offset, val side: Float, val colors: RetroInk) {
    val stroke = Stroke(width = side * 0.022f, cap = StrokeCap.Round)

    fun at(x: Float, y: Float) = Offset(origin.x + x * side, origin.y + y * side)

    fun rect(left: Float, top: Float, right: Float, bottom: Float, color: Color, radius: Float = 0f, outline: Boolean = true) {
        val topLeft = at(left, top)
        val size = Size((right - left) * side, (bottom - top) * side)
        val corner = CornerRadius(radius * side)
        scope.drawRoundRect(color, topLeft, size, corner)
        if (outline) scope.drawRoundRect(colors.ink, topLeft, size, corner, style = stroke)
    }

    fun circle(x: Float, y: Float, radius: Float, color: Color, outline: Boolean = true) {
        scope.drawCircle(color, radius * side, at(x, y))
        if (outline) scope.drawCircle(colors.ink, radius * side, at(x, y), style = stroke)
    }

    fun line(x1: Float, y1: Float, x2: Float, y2: Float) = scope.drawLine(colors.ink, at(x1, y1), at(x2, y2), stroke.width, StrokeCap.Round)

    /** A tape reel: hub and six teeth. */
    fun reel(x: Float, y: Float, radius: Float) {
        circle(x, y, radius, colors.paper)
        repeat(6) { tooth ->
            val angle = tooth * PI.toFloat() / 3
            line(x, y, x + cos(angle) * radius * 0.7f, y + sin(angle) * radius * 0.7f)
        }
    }
}

// The 3.5" kind: square body with a cut corner, metal shutter on top, label below.
private fun RetroCanvas.floppyDisk() {
    val body = Path().apply {
        moveTo(at(0.14f, 0.1f).x, at(0.14f, 0.1f).y)
        lineTo(at(0.8f, 0.1f).x, at(0.8f, 0.1f).y)
        lineTo(at(0.88f, 0.18f).x, at(0.88f, 0.18f).y)
        lineTo(at(0.88f, 0.9f).x, at(0.88f, 0.9f).y)
        lineTo(at(0.12f, 0.9f).x, at(0.12f, 0.9f).y)
        lineTo(at(0.12f, 0.12f).x, at(0.12f, 0.12f).y)
        close()
    }
    scope.drawPath(body, colors.body)
    scope.drawPath(body, colors.ink, style = stroke)
    rect(0.3f, 0.1f, 0.7f, 0.38f, colors.paper.copy(alpha = 0.75f), radius = 0.01f)
    rect(0.55f, 0.15f, 0.63f, 0.33f, colors.ink, outline = false)
    rect(0.22f, 0.5f, 0.78f, 0.9f, colors.paper, radius = 0.02f)
    line(0.3f, 0.62f, 0.7f, 0.62f)
    line(0.3f, 0.72f, 0.62f, 0.72f)
    rect(0.15f, 0.8f, 0.19f, 0.85f, colors.ink, outline = false)
}

// Audio cassette: label with two reels, and the trapezoid at the bottom where the tape shows.
private fun RetroCanvas.cassette() {
    rect(0.06f, 0.2f, 0.94f, 0.8f, colors.body, radius = 0.04f)
    rect(0.13f, 0.27f, 0.87f, 0.6f, colors.paper, radius = 0.02f)
    rect(0.3f, 0.36f, 0.7f, 0.52f, colors.ink.copy(alpha = 0.25f), radius = 0.06f)
    reel(0.37f, 0.44f, 0.06f)
    reel(0.63f, 0.44f, 0.06f)
    val bottom = Path().apply {
        moveTo(at(0.24f, 0.8f).x, at(0.24f, 0.8f).y)
        lineTo(at(0.3f, 0.66f).x, at(0.3f, 0.66f).y)
        lineTo(at(0.7f, 0.66f).x, at(0.7f, 0.66f).y)
        lineTo(at(0.76f, 0.8f).x, at(0.76f, 0.8f).y)
    }
    scope.drawPath(bottom, colors.ink, style = stroke)
    circle(0.4f, 0.73f, 0.018f, colors.ink, outline = false)
    circle(0.6f, 0.73f, 0.018f, colors.ink, outline = false)
    listOf(0.11f to 0.25f, 0.89f to 0.25f, 0.11f to 0.75f, 0.89f to 0.75f).forEach { (x, y) ->
        circle(x, y, 0.012f, colors.ink, outline = false)
    }
}

// Portable cassette player: a window onto the tape, buttons on top, headphones on a cable.
private fun RetroCanvas.walkman() {
    listOf(0.3f, 0.4f, 0.5f).forEach { x -> rect(x, 0.1f, x + 0.07f, 0.16f, colors.paper, radius = 0.01f) }
    rect(0.22f, 0.15f, 0.7f, 0.9f, colors.body, radius = 0.05f)
    rect(0.29f, 0.25f, 0.63f, 0.55f, colors.ink.copy(alpha = 0.3f), radius = 0.03f)
    reel(0.38f, 0.4f, 0.045f)
    reel(0.54f, 0.4f, 0.045f)
    rect(0.29f, 0.64f, 0.63f, 0.68f, colors.paper, outline = false)
    rect(0.29f, 0.74f, 0.5f, 0.78f, colors.paper, outline = false)
    // The headphone cable comes out of the side and up to a pair of cups.
    val cable = Path().apply {
        moveTo(at(0.7f, 0.3f).x, at(0.7f, 0.3f).y)
        cubicTo(at(0.85f, 0.32f).x, at(0.85f, 0.32f).y, at(0.76f, 0.55f).x, at(0.76f, 0.55f).y, at(0.86f, 0.62f).x, at(0.86f, 0.62f).y)
    }
    scope.drawPath(cable, colors.ink, style = stroke)
    scope.drawArc(
        color = colors.ink,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = at(0.74f, 0.62f),
        size = Size(0.22f * side, 0.2f * side),
        style = stroke,
    )
    circle(0.75f, 0.74f, 0.035f, colors.paper)
    circle(0.95f, 0.74f, 0.035f, colors.paper)
}

// Rotary phone: handset resting on top, dial with ten finger holes.
private fun RetroCanvas.rotaryPhone() {
    val base = Path().apply {
        moveTo(at(0.22f, 0.4f).x, at(0.22f, 0.4f).y)
        lineTo(at(0.78f, 0.4f).x, at(0.78f, 0.4f).y)
        lineTo(at(0.9f, 0.9f).x, at(0.9f, 0.9f).y)
        lineTo(at(0.1f, 0.9f).x, at(0.1f, 0.9f).y)
        close()
    }
    scope.drawPath(base, colors.body)
    scope.drawPath(base, colors.ink, style = stroke)
    rect(0.08f, 0.22f, 0.92f, 0.32f, colors.body, radius = 0.05f)
    rect(0.06f, 0.24f, 0.24f, 0.38f, colors.body, radius = 0.05f)
    rect(0.76f, 0.24f, 0.94f, 0.38f, colors.body, radius = 0.05f)
    circle(0.5f, 0.66f, 0.19f, colors.paper)
    repeat(10) { hole ->
        val angle = (hole * 28f + 120f) * PI.toFloat() / 180
        circle(0.5f + cos(angle) * 0.135f, 0.66f + sin(angle) * 0.135f, 0.024f, colors.body)
    }
    circle(0.5f, 0.66f, 0.05f, colors.body)
}

// VHS tape: big black brick, a window with the tape wound on one reel, label at the top.
private fun RetroCanvas.vhsTape() {
    rect(0.04f, 0.24f, 0.96f, 0.76f, colors.body, radius = 0.02f)
    rect(0.1f, 0.29f, 0.56f, 0.37f, colors.paper, radius = 0.01f)
    rect(0.28f, 0.43f, 0.72f, 0.67f, colors.ink.copy(alpha = 0.3f), radius = 0.02f)
    circle(0.39f, 0.55f, 0.1f, colors.ink.copy(alpha = 0.85f), outline = false)
    reel(0.39f, 0.55f, 0.04f)
    reel(0.61f, 0.55f, 0.04f)
    rect(0.08f, 0.7f, 0.92f, 0.72f, colors.ink, outline = false)
}
