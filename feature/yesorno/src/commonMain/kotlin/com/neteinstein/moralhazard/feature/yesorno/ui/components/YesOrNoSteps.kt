package com.neteinstein.moralhazard.feature.yesorno.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.components.AccentStrip
import com.neteinstein.moralhazard.core.designsystem.ui.components.ChoiceCard
import com.neteinstein.moralhazard.core.designsystem.ui.components.ConfettiBurst
import com.neteinstein.moralhazard.core.designsystem.ui.components.HazardMeter
import com.neteinstein.moralhazard.core.designsystem.ui.components.ResultPanel
import com.neteinstein.moralhazard.core.designsystem.ui.components.popIn
import com.neteinstein.moralhazard.core.designsystem.ui.components.wiggle
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme
import com.neteinstein.moralhazard.feature.yesorno.domain.model.DealtQuestion
import com.neteinstein.moralhazard.feature.yesorno.domain.model.Response
import com.neteinstein.moralhazard.feature.yesorno.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.yesorno.domain.model.Summary
import com.neteinstein.moralhazard.feature.yesorno.ui.YesOrNoStrings
import com.neteinstein.moralhazard.feature.yesorno.ui.screens.YesOrNoUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SetupStep(state: YesOrNoUiState, onSelectLength: (RoundLength) -> Unit, onStart: () -> Unit) {
    StepColumn {
        Text(YesOrNoStrings.SetupHeadline.text(), style = MaterialTheme.typography.headlineMedium)
        AccentStrip()
        Text(
            YesOrNoStrings.SetupIntro.text(),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SectionLabel(YesOrNoStrings.LengthLabel.text())
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoundLength.entries.forEach { length ->
                FilterChip(
                    selected = state.roundLength == length,
                    onClick = { onSelectLength(length) },
                    label = { Text(YesOrNoStrings.roundLength(length).text()) },
                )
            }
        }
        PrimaryAction(
            "${YesOrNoStrings.Start.text()} (${YesOrNoStrings.cardCount(state.plannedSize).text()})",
            onClick = onStart,
            enabled = state.plannedSize > 0,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            YesOrNoStrings.Disclaimer.text(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun PlayStep(
    state: YesOrNoUiState,
    onAnswer: (Int) -> Unit,
    onAnsweredOutLoud: () -> Unit,
    onPass: () -> Unit,
    onNext: () -> Unit,
) {
    val card = state.current ?: return
    StepColumn {
        HazardMeter(
            label = YesOrNoStrings.Progress.text(),
            valueText = "${state.responses.size}/${state.round.size}",
            fraction = state.progress,
            colors = listOf(MhTheme.accents.yellow, MhTheme.accents.orange),
        )
        AnimatedContent(
            targetState = card,
            transitionSpec = {
                (slideInHorizontally { it / 2 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 2 } + fadeOut())
            },
            contentKey = { it.question.id },
            label = "card",
        ) { shown ->
            QuestionCard(
                card = shown,
                number = state.cardNumber,
                total = state.round.size,
                response = state.currentResponse?.takeIf { it.question.id == shown.question.id },
                onAnswer = onAnswer,
                onAnsweredOutLoud = onAnsweredOutLoud,
                onPass = onPass,
            )
        }
        AnimatedVisibility(visible = state.hasAnswered, enter = fadeIn() + expandVertically()) {
            PrimaryAction((if (state.isLast) YesOrNoStrings.SeeVerdict else YesOrNoStrings.NextCard).text(), onClick = onNext)
        }
    }
}

@Composable
private fun QuestionCard(
    card: DealtQuestion,
    number: Int,
    total: Int,
    response: Response?,
    onAnswer: (Int) -> Unit,
    onAnsweredOutLoud: () -> Unit,
    onPass: () -> Unit,
) {
    val question = card.question
    val accent = MhTheme.accents.yellow
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionLabel(YesOrNoStrings.cardOf(number, total).text(), color = accent)
        Text(
            question.text.text(),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.wiggle(
                response?.takeIf {
                    it.passed
                }
            )
        )
        if (question.isOpen) {
            Text(
                YesOrNoStrings.OpenHint.text(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ChoiceCard(
                text = YesOrNoStrings.AnsweredOutLoud.text(),
                onClick = onAnsweredOutLoud,
                revealed = response != null,
                chosen = response != null && !response.passed,
            )
        } else {
            question.answers.forEachIndexed { index, answer ->
                ChoiceCard(
                    text = answer.text(),
                    onClick = { onAnswer(index) },
                    revealed = response != null,
                    chosen = response?.answer == answer,
                )
            }
        }
        if (response == null) {
            TextButton(onClick = onPass, modifier = Modifier.fillMaxWidth()) {
                Text(YesOrNoStrings.Pass.text())
            }
        }
        AnimatedVisibility(visible = response != null, enter = fadeIn() + expandVertically()) {
            StripCard(accent = accent, modifier = Modifier.popIn(response)) {
                SectionLabel((if (response?.passed == true) YesOrNoStrings.YouPassed else YesOrNoStrings.Why).text(), color = accent)
                Text(
                    (if (response?.passed == true) YesOrNoStrings.PassReflection else card.why).text(),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
internal fun SummaryStep(summary: Summary, onPlayAgain: () -> Unit, onChangeLength: () -> Unit, onBack: () -> Unit) {
    Box {
        StepColumn {
            ResultPanel(
                kicker = YesOrNoStrings.VerdictKicker.text(),
                title = summary.verdict.title.text(),
                body = summary.verdict.description.text(),
                primaryAction = YesOrNoStrings.PlayAgain.text(),
                onPrimary = onPlayAgain,
                secondaryAction = YesOrNoStrings.BackToLobby.text(),
                onSecondary = onBack,
            )
            StripCard(accent = MhTheme.accents.yellow) {
                Text(YesOrNoStrings.tally(summary.answered, summary.passed).text(), style = MaterialTheme.typography.titleMedium)
                if (summary.yesNoAnswered > 0) {
                    Text(
                        YesOrNoStrings.yesTally(summary.yes, summary.yesNoAnswered).text(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            SecondaryAction(YesOrNoStrings.ChangeLength.text(), onClick = onChangeLength)
        }
        ConfettiBurst(
            trigger = 1,
            colors = listOf(MhTheme.accents.yellow, MhTheme.accents.orange, MhTheme.accents.violet),
            modifier = Modifier.matchParentSize(),
            pieces = 70
        )
    }
}
