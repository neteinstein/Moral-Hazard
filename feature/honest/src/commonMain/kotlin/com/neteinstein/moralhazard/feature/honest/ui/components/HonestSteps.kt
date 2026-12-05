package com.neteinstein.moralhazard.feature.honest.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.components.AccentStrip
import com.neteinstein.moralhazard.core.designsystem.ui.components.ConfettiBurst
import com.neteinstein.moralhazard.core.designsystem.ui.components.HazardMeter
import com.neteinstein.moralhazard.core.designsystem.ui.components.ResultPanel
import com.neteinstein.moralhazard.core.designsystem.ui.components.Stamp
import com.neteinstein.moralhazard.core.designsystem.ui.components.popIn
import com.neteinstein.moralhazard.core.designsystem.ui.components.wiggle
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme
import com.neteinstein.moralhazard.feature.honest.domain.model.DealtConfession
import com.neteinstein.moralhazard.feature.honest.domain.model.Reaction
import com.neteinstein.moralhazard.feature.honest.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.honest.domain.model.Summary
import com.neteinstein.moralhazard.feature.honest.ui.HonestStrings
import com.neteinstein.moralhazard.feature.honest.ui.screens.HonestUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SetupStep(state: HonestUiState, onSelectLength: (RoundLength) -> Unit, onStart: () -> Unit) {
    StepColumn {
        Text(HonestStrings.SetupHeadline.text(), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.popIn(Unit))
        AccentStrip()
        Text(
            HonestStrings.SetupIntro.text(),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SectionLabel(HonestStrings.LengthLabel.text())
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoundLength.entries.forEach { length ->
                FilterChip(
                    selected = state.roundLength == length,
                    onClick = { onSelectLength(length) },
                    label = { Text(HonestStrings.roundLength(length).text()) },
                )
            }
        }
        PrimaryAction(
            "${HonestStrings.Start.text()} (${HonestStrings.cardCount(state.plannedSize).text()})",
            onClick = onStart,
            enabled = state.plannedSize > 0,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            HonestStrings.Disclaimer.text(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun PlayStep(state: HonestUiState, onReact: (Reaction) -> Unit, onNext: () -> Unit) {
    val card = state.current ?: return
    val reaction = state.currentReaction
    Box {
        StepColumn {
            HazardMeter(
                label = HonestStrings.Progress.text(),
                valueText = "${state.responses.size}/${state.round.size}",
                fraction = state.progress,
                colors = listOf(MhTheme.accents.violet, MhTheme.accents.blue),
            )
            AnimatedContent(
                targetState = card,
                transitionSpec = {
                    (slideInHorizontally { it / 2 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 2 } + fadeOut())
                },
                contentKey = { it.confession.id },
                label = "confession",
            ) { shown ->
                ConfessionCard(card = shown, number = state.cardNumber, total = state.round.size, reaction = reaction)
            }
            if (reaction == null) {
                Text(
                    HonestStrings.ConfessHint.text(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    VerdictButton(HonestStrings.Believed.text(), MhTheme.accents.blue, Modifier.weight(1f)) { onReact(Reaction.Believed) }
                    VerdictButton(HonestStrings.Doubted.text(), MhTheme.accents.violet, Modifier.weight(1f)) { onReact(Reaction.Doubted) }
                }
                TextButton(onClick = { onReact(Reaction.Passed) }, modifier = Modifier.fillMaxWidth()) {
                    Text(HonestStrings.PleadTheFifth.text())
                }
            }
            AnimatedVisibility(visible = reaction != null, enter = fadeIn() + expandVertically()) {
                PrimaryAction((if (state.isLast) HonestStrings.SeeVerdict else HonestStrings.NextCard).text(), onClick = onNext)
            }
        }
        ConfettiBurst(
            trigger = if (reaction == Reaction.Believed) state.responses.size else 0,
            colors = listOf(MhTheme.accents.blue, MhTheme.accents.violet, MhTheme.accents.yellow),
            modifier = Modifier.matchParentSize(),
        )
    }
}

@Composable
private fun ConfessionCard(card: DealtConfession, number: Int, total: Int, reaction: Reaction?) {
    val accent = MhTheme.accents.violet
    Box(Modifier.wiggle(if (reaction == Reaction.Doubted) card.confession.id else null)) {
        StripCard(accent = accent, modifier = Modifier.popIn(card.confession.id)) {
            SectionLabel(HonestStrings.cardOf(number, total).text(), color = accent)
            Text(card.confession.text.text(), style = MaterialTheme.typography.headlineSmall)
            if (reaction != null) {
                Text(
                    card.roomPrompt.text(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (reaction != null) {
            Stamp(
                text = HonestStrings.stamp(reaction).text(),
                color = reaction.color(),
                modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
            )
        }
    }
}

@Composable
private fun Reaction.color(): Color = when (this) {
    Reaction.Believed -> MhTheme.accents.blue
    Reaction.Doubted -> MhTheme.accents.violet
    Reaction.Passed -> MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
private fun VerdictButton(text: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 72.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = MhTheme.accents.onAccent),
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun SummaryStep(summary: Summary, onPlayAgain: () -> Unit, onChangeLength: () -> Unit, onBack: () -> Unit) {
    Box {
        StepColumn {
            ResultPanel(
                kicker = HonestStrings.VerdictKicker.text(),
                title = summary.verdict.title.text(),
                body = summary.verdict.description.text(),
                primaryAction = HonestStrings.PlayAgain.text(),
                onPrimary = onPlayAgain,
                secondaryAction = HonestStrings.BackToLobby.text(),
                onSecondary = onBack,
            )
            HazardMeter(
                label = HonestStrings.Credibility.text(),
                valueText = "${(summary.credibility * 100).toInt()}%",
                fraction = summary.credibility,
                colors = listOf(MhTheme.accents.violet, MhTheme.accents.blue),
            )
            Column(Modifier.popIn(summary, delayMillis = 200)) {
                Text(
                    HonestStrings.tally(summary.believed, summary.doubted, summary.passed).text(),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            SecondaryAction(HonestStrings.ChangeLength.text(), onClick = onChangeLength)
        }
        ConfettiBurst(trigger = 1, colors = MhTheme.accents.all, modifier = Modifier.matchParentSize(), pieces = 70)
    }
}
