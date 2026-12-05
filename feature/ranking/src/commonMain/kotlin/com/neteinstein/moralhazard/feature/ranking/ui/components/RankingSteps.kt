package com.neteinstein.moralhazard.feature.ranking.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.components.AccentStrip
import com.neteinstein.moralhazard.core.designsystem.ui.components.ConfettiBurst
import com.neteinstein.moralhazard.core.designsystem.ui.components.HazardMeter
import com.neteinstein.moralhazard.core.designsystem.ui.components.ResultPanel
import com.neteinstein.moralhazard.core.designsystem.ui.components.popIn
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme
import com.neteinstein.moralhazard.feature.ranking.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.ranking.domain.model.Summary
import com.neteinstein.moralhazard.feature.ranking.ui.RankingStrings
import com.neteinstein.moralhazard.feature.ranking.ui.screens.RankingUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SetupStep(state: RankingUiState, onSelectLength: (RoundLength) -> Unit, onStart: () -> Unit) {
    StepColumn {
        Text(RankingStrings.SetupHeadline.text(), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.popIn(Unit))
        AccentStrip()
        Text(
            RankingStrings.SetupIntro.text(),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SectionLabel(RankingStrings.LengthLabel.text())
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoundLength.entries.forEach { length ->
                FilterChip(
                    selected = state.roundLength == length,
                    onClick = { onSelectLength(length) },
                    label = { Text(RankingStrings.roundLength(length).text()) },
                )
            }
        }
        PrimaryAction(
            "${RankingStrings.Start.text()} (${RankingStrings.cardCount(state.plannedSize).text()})",
            onClick = onStart,
            enabled = state.plannedSize > 0,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            RankingStrings.Disclaimer.text(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun PlayStep(state: RankingUiState, onMove: (Int, Int) -> Unit, onLockIn: () -> Unit, onNext: () -> Unit) {
    val card = state.current ?: return
    val ranking = card.ranking
    val accent = MhTheme.accents.teal
    Box {
        StepColumn {
            HazardMeter(
                label = RankingStrings.Progress.text(),
                valueText = "${state.results.size}/${state.round.size}",
                fraction = state.progress,
                colors = listOf(MhTheme.accents.teal, MhTheme.accents.blue),
            )
            Column(Modifier.popIn(ranking.id), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionLabel(RankingStrings.cardOf(state.cardNumber, state.round.size).text(), color = accent)
                Text(ranking.instruction.text(), style = MaterialTheme.typography.headlineSmall)
                if (!state.isLocked) {
                    Text(
                        RankingStrings.DragHint.text(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SectionLabel(ranking.top.text(), color = accent)
                ReorderableList(
                    labels = state.order.map { ranking.items[it].text() },
                    keys = state.order,
                    enabled = !state.isLocked,
                    accent = accent,
                    moveUpLabel = RankingStrings.MoveUp.text(),
                    moveDownLabel = RankingStrings.MoveDown.text(),
                    onMove = onMove,
                )
                SectionLabel(ranking.bottom.text())
            }
            if (!state.isLocked) {
                PrimaryAction(RankingStrings.LockIn.text(), onClick = onLockIn)
            }
            AnimatedVisibility(visible = state.isLocked, enter = fadeIn() + expandVertically()) {
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    StripCard(accent = accent, modifier = Modifier.popIn(state.results.size)) {
                        SectionLabel(RankingStrings.Justify.text(), color = accent)
                        Text(card.justify.text(), style = MaterialTheme.typography.titleMedium)
                    }
                    PrimaryAction((if (state.isLast) RankingStrings.SeeVerdict else RankingStrings.NextCard).text(), onClick = onNext)
                }
            }
        }
        ConfettiBurst(
            trigger = state.results.size,
            colors = listOf(MhTheme.accents.teal, MhTheme.accents.blue, MhTheme.accents.yellow, MhTheme.accents.violet),
            modifier = Modifier.matchParentSize(),
        )
    }
}

@Composable
internal fun SummaryStep(summary: Summary, onPlayAgain: () -> Unit, onChangeLength: () -> Unit, onBack: () -> Unit) {
    Box {
        StepColumn {
            ResultPanel(
                kicker = RankingStrings.VerdictKicker.text(),
                title = summary.verdict.title.text(),
                body = summary.verdict.description.text(),
                primaryAction = RankingStrings.PlayAgain.text(),
                onPrimary = onPlayAgain,
                secondaryAction = RankingStrings.BackToLobby.text(),
                onSecondary = onBack,
            )
            Text(
                RankingStrings.rearranged((summary.rearranged * 100).toInt()).text(),
                style = MaterialTheme.typography.titleMedium,
            )
            SectionLabel(RankingStrings.YourRankings.text())
            summary.results.forEachIndexed { index, result ->
                StripCard(accent = MhTheme.accents.teal, modifier = Modifier.popIn(result.ranking.id, delayMillis = 120 * index)) {
                    Text(result.ranking.instruction.text(), style = MaterialTheme.typography.titleSmall)
                    Text(RankingStrings.firstPlace(result.first).text(), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        RankingStrings.lastPlace(result.last).text(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            SecondaryAction(RankingStrings.ChangeLength.text(), onClick = onChangeLength, modifier = Modifier.fillMaxWidth())
        }
        ConfettiBurst(
            trigger = 1,
            colors = MhTheme.accents.all,
            modifier = Modifier.matchParentSize(),
            origin = Offset(0.5f, 0.15f),
            pieces = 70,
        )
    }
}
