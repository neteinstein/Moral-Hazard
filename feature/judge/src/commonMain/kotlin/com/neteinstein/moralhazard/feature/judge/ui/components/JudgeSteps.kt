package com.neteinstein.moralhazard.feature.judge.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.components.AccentStrip
import com.neteinstein.moralhazard.core.designsystem.ui.components.ConfettiBurst
import com.neteinstein.moralhazard.core.designsystem.ui.components.HazardMeter
import com.neteinstein.moralhazard.core.designsystem.ui.components.ResultPanel
import com.neteinstein.moralhazard.core.designsystem.ui.components.Stamp
import com.neteinstein.moralhazard.core.designsystem.ui.components.popIn
import com.neteinstein.moralhazard.core.designsystem.ui.components.pressScale
import com.neteinstein.moralhazard.core.designsystem.ui.components.wiggle
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme
import com.neteinstein.moralhazard.feature.judge.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.judge.domain.model.Ruling
import com.neteinstein.moralhazard.feature.judge.domain.model.Side
import com.neteinstein.moralhazard.feature.judge.domain.model.Summary
import com.neteinstein.moralhazard.feature.judge.ui.JudgeStrings
import com.neteinstein.moralhazard.feature.judge.ui.screens.JudgeUiState

/**
 * The two rulings get two colours that carry no "good" or "bad" meaning: blue and yellow, never green and red.
 */
@Composable
internal fun Side.color(): Color = when (this) {
    Side.First -> MhTheme.accents.blue
    Side.Second -> MhTheme.accents.yellow
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SetupStep(state: JudgeUiState, onSelectLength: (RoundLength) -> Unit, onStart: () -> Unit) {
    StepColumn {
        Text(JudgeStrings.SetupHeadline.text(), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.popIn(Unit))
        AccentStrip()
        Text(
            JudgeStrings.SetupIntro.text(),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SectionLabel(JudgeStrings.LengthLabel.text())
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoundLength.entries.forEach { length ->
                FilterChip(
                    selected = state.roundLength == length,
                    onClick = { onSelectLength(length) },
                    label = { Text(JudgeStrings.roundLength(length).text()) },
                )
            }
        }
        PrimaryAction(
            "${JudgeStrings.Start.text()} (${JudgeStrings.caseCount(state.plannedSize).text()})",
            onClick = onStart,
            enabled = state.plannedSize > 0,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            JudgeStrings.Disclaimer.text(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun PlayStep(state: JudgeUiState, onRule: (Side) -> Unit, onRecuse: () -> Unit, onNext: () -> Unit) {
    val card = state.current ?: return
    val ruling = state.currentRuling
    val case = card.case
    Box {
        StepColumn {
            HazardMeter(
                label = JudgeStrings.Progress.text(),
                valueText = "${state.rulings.size}/${state.round.size}",
                fraction = state.progress,
                colors = listOf(MhTheme.accents.blue, MhTheme.accents.yellow),
            )
            Column(
                Modifier.popIn(case.id).wiggle(ruling?.let { case.id }),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                SectionLabel(JudgeStrings.caseOf(state.caseNumber, state.round.size).text(), color = MhTheme.accents.blue)
                Text(case.text.text(), style = MaterialTheme.typography.headlineSmall)
            }
            Side.entries.forEach { side ->
                RulingButton(
                    text = case.ruling(side).text(),
                    color = side.color(),
                    chosen = ruling?.side == side,
                    dimmed = ruling != null && ruling.side != side,
                    enabled = ruling == null,
                    onClick = { onRule(side) },
                    modifier = Modifier.popIn(case.id to side, delayMillis = 90 * (side.ordinal + 1)),
                )
            }
            if (ruling == null) {
                TextButton(onClick = onRecuse, modifier = Modifier.fillMaxWidth()) { Text(JudgeStrings.Recuse.text()) }
            }
            AnimatedVisibility(visible = ruling != null, enter = fadeIn() + expandVertically()) {
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    if (ruling?.recused == true) {
                        Stamp(
                            JudgeStrings.Recused.text(),
                            MaterialTheme.colorScheme.onSurfaceVariant,
                            Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                    Text(
                        (if (ruling?.recused == true) JudgeStrings.RecusedAftermath else card.aftermath).text(),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    PrimaryAction((if (state.isLast) JudgeStrings.SeeVerdict else JudgeStrings.NextCase).text(), onClick = onNext)
                }
            }
        }
        val side = ruling?.side
        ConfettiBurst(
            trigger = if (side != null) state.rulings.size else 0,
            colors = side?.let { listOf(it.color(), it.color().copy(alpha = 0.6f), MaterialTheme.colorScheme.onSurface) } ?: emptyList(),
            modifier = Modifier.matchParentSize(),
            origin = Offset(0.5f, 0.55f),
        )
    }
}

/** A huge, breathing ruling button. Once a side is picked it swells and gets stamped; the other one fades away. */
@Composable
private fun RulingButton(
    text: String,
    color: Color,
    chosen: Boolean,
    dimmed: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val breathing = rememberInfiniteTransition(label = "breathing")
    val pulse by breathing.animateFloat(
        initialValue = 1f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(tween(BREATH_MS), RepeatMode.Reverse),
        label = "pulse",
    )
    val scale by animateFloatAsState(
        targetValue = when {
            chosen -> 1.06f
            dimmed -> 0.9f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "scale",
    )
    val alpha by animateFloatAsState(if (dimmed) 0.3f else 1f, label = "alpha")
    Box(modifier.fillMaxWidth()) {
        Card(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interaction,
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = color,
                contentColor = MhTheme.accents.onAccent,
                disabledContainerColor = color,
                disabledContentColor = MhTheme.accents.onAccent,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 140.dp)
                .pressScale(interaction, pressedScale = 0.93f)
                .graphicsLayer {
                    val s = scale * if (enabled) pulse else 1f
                    scaleX = s
                    scaleY = s
                    this.alpha = alpha
                },
        ) {
            Box(Modifier.fillMaxWidth().heightIn(min = 140.dp).padding(20.dp), contentAlignment = Alignment.Center) {
                Text(text, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
        }
        if (chosen) {
            Stamp(JudgeStrings.SoRuled.text(), MhTheme.accents.onAccent, Modifier.align(Alignment.TopEnd).padding(12.dp), tilt = 10f)
        }
    }
}

@Composable
internal fun SummaryStep(summary: Summary, onPlayAgain: () -> Unit, onChangeLength: () -> Unit, onBack: () -> Unit) {
    Box {
        StepColumn {
            ResultPanel(
                kicker = JudgeStrings.VerdictKicker.text(),
                title = summary.verdict.title.text(),
                body = summary.verdict.description.text(),
                primaryAction = JudgeStrings.PlayAgain.text(),
                onPrimary = onPlayAgain,
                secondaryAction = JudgeStrings.BackToLobby.text(),
                onSecondary = onBack,
            )
            Text(JudgeStrings.tally(summary.ruled, summary.recused).text(), style = MaterialTheme.typography.titleMedium)
            SectionLabel(JudgeStrings.YourRulings.text())
            summary.rulings.forEachIndexed { index, ruling -> RulingLine(ruling, Modifier.popIn(ruling.case.id, delayMillis = 80 * index)) }
            SecondaryAction(JudgeStrings.ChangeLength.text(), onClick = onChangeLength)
        }
        ConfettiBurst(
            trigger = 1,
            colors = listOf(MhTheme.accents.blue, MhTheme.accents.yellow),
            modifier = Modifier.matchParentSize(),
            pieces = 70
        )
    }
}

@Composable
private fun RulingLine(ruling: Ruling, modifier: Modifier = Modifier) {
    val side = ruling.side
    StripCard(accent = side?.color() ?: MaterialTheme.colorScheme.outlineVariant, modifier = modifier) {
        Text(ruling.case.text.text(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            (side?.let { ruling.case.ruling(it) } ?: JudgeStrings.Recuse).text(),
            style = MaterialTheme.typography.titleMedium,
            color = side?.color() ?: MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private const val BREATH_MS = 1400
