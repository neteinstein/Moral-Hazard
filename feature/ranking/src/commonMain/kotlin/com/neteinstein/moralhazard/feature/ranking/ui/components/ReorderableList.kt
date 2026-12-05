package com.neteinstein.moralhazard.feature.ranking.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.neteinstein.moralhazard.core.designsystem.ui.components.MhIcons
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme
import kotlin.math.roundToInt

private val RowSpacing = 8.dp

/**
 * A column of rows the player reorders by dragging: grab the handle, or long-press anywhere on a row. Rows the
 * dragged one passes over slide out of its way; the arrows do the same one step at a time.
 *
 * @param keys stable identity of each row, in display order.
 * @param onMove moves the row at one place to another (both are display positions).
 */
@Composable
internal fun ReorderableList(
    labels: List<String>,
    keys: List<Int>,
    enabled: Boolean,
    accent: Color,
    moveUpLabel: String,
    moveDownLabel: String,
    onMove: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draggingKey by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var rowHeight by remember { mutableFloatStateOf(0f) }
    val spacingPx = with(LocalDensity.current) { RowSpacing.toPx() }
    val currentKeys by rememberUpdatedState(keys)
    val currentOnMove by rememberUpdatedState(onMove)

    fun dragBy(key: Int, amount: Float) {
        dragOffset += amount
        val step = rowHeight + spacingPx
        if (step <= 0f) return
        val from = currentKeys.indexOf(key)
        val to = (from + (dragOffset / step).roundToInt()).coerceIn(0, currentKeys.lastIndex)
        if (from >= 0 && to != from) {
            currentOnMove(from, to)
            dragOffset -= (to - from) * step
        }
    }

    suspend fun PointerInputScope.dragHandler(key: Int, afterLongPress: Boolean) {
        val start: (Offset) -> Unit = {
            draggingKey = key
            dragOffset = 0f
        }
        val stop: () -> Unit = {
            draggingKey = null
            dragOffset = 0f
        }
        if (afterLongPress) {
            detectDragGesturesAfterLongPress(onDragStart = start, onDragEnd = stop, onDragCancel = stop) { change, amount ->
                change.consume()
                dragBy(key, amount.y)
            }
        } else {
            detectDragGestures(onDragStart = start, onDragEnd = stop, onDragCancel = stop) { change, amount ->
                change.consume()
                dragBy(key, amount.y)
            }
        }
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(RowSpacing)) {
        keys.forEachIndexed { index, rowKey ->
            key(rowKey) {
                val dragging = draggingKey == rowKey
                // Slide from the old place to the new one whenever this row's place changes under it.
                val shift = remember { Animatable(0f) }
                var lastIndex by remember { mutableIntStateOf(index) }
                LaunchedEffect(index) {
                    if (index != lastIndex && !dragging) {
                        shift.snapTo((lastIndex - index) * (rowHeight + spacingPx))
                        lastIndex = index
                        shift.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
                    } else {
                        lastIndex = index
                    }
                }
                val lift by animateFloatAsState(if (dragging) 1f else 0f, spring(stiffness = Spring.StiffnessMedium), label = "lift")
                val rowModifier = Modifier
                    .zIndex(if (dragging) 1f else 0f)
                    .onSizeChanged { rowHeight = it.height.toFloat() }
                    .graphicsLayer {
                        translationY = if (dragging) dragOffset else shift.value
                        val scale = 1f + 0.04f * lift
                        scaleX = scale
                        scaleY = scale
                        rotationZ = -1.5f * lift
                        shadowElevation = 24f * lift
                    }
                    .then(if (enabled) Modifier.pointerInput(rowKey) { dragHandler(rowKey, afterLongPress = true) } else Modifier)
                RankRow(
                    place = index + 1,
                    total = keys.size,
                    label = labels[index],
                    accent = accent,
                    enabled = enabled,
                    highlighted = dragging,
                    handleModifier = if (enabled) {
                        Modifier.pointerInput(rowKey) {
                            dragHandler(rowKey, afterLongPress = false)
                        }
                    } else {
                        Modifier
                    },
                    canMoveUp = index > 0,
                    canMoveDown = index < keys.lastIndex,
                    moveUpLabel = moveUpLabel,
                    moveDownLabel = moveDownLabel,
                    onMoveUp = { onMove(index, index - 1) },
                    onMoveDown = { onMove(index, index + 1) },
                    modifier = rowModifier,
                )
            }
        }
    }
}

@Composable
private fun RankRow(
    place: Int,
    total: Int,
    label: String,
    accent: Color,
    enabled: Boolean,
    highlighted: Boolean,
    handleModifier: Modifier,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    moveUpLabel: String,
    moveDownLabel: String,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The badge fades from full accent (first place) to a ghost of it (last place).
    val weight = if (total <= 1) 1f else 1f - (place - 1).toFloat() / (total - 1) * 0.7f
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) {
                MaterialTheme.colorScheme.surfaceContainerHighest
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
        ),
        border = BorderStroke(if (highlighted) 2.dp else 1.dp, if (highlighted) accent else MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            Modifier.heightIn(min = 64.dp).padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.size(32.dp).background(accent.copy(alpha = weight), CircleShape), contentAlignment = Alignment.Center) {
                Text("$place", style = MaterialTheme.typography.titleSmall, color = MhTheme.accents.onAccent)
            }
            Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            if (enabled) {
                Column {
                    ArrowButton(moveUpLabel, rotation = 90f, enabled = canMoveUp, onClick = onMoveUp)
                    ArrowButton(moveDownLabel, rotation = -90f, enabled = canMoveDown, onClick = onMoveDown)
                }
                DragHandle(color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = handleModifier)
            }
        }
    }
}

@Composable
private fun ArrowButton(description: String, rotation: Float, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(28.dp)) {
        Icon(MhIcons.ChevronLeft, contentDescription = description, modifier = Modifier.size(20.dp).rotate(rotation))
    }
}

/** Three short bars: the universal "grab me" sign, drawn so the Web needs no icon font. */
@Composable
private fun DragHandle(color: Color, modifier: Modifier = Modifier) {
    Box(modifier.size(44.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(20.dp)) {
            val stroke = size.height * 0.12f
            listOf(0.25f, 0.5f, 0.75f).forEach { y ->
                drawLine(
                    color,
                    Offset(0f, size.height * y),
                    Offset(size.width, size.height * y),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
