package com.neteinstein.moralhazard.feature.dilemma.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.components.ChoiceCard
import com.neteinstein.moralhazard.core.designsystem.ui.components.HazardMeter
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Answer
import com.neteinstein.moralhazard.feature.dilemma.domain.model.RoundCard
import com.neteinstein.moralhazard.feature.dilemma.ui.DilemmaStrings
import com.neteinstein.moralhazard.feature.dilemma.ui.screens.LesserEvilUiState

@Composable
internal fun PlayStep(
    state: LesserEvilUiState,
    onChoose: (Int) -> Unit,
    onRefuse: () -> Unit,
    onNext: () -> Unit,
) {
    val card = state.current ?: return
    StepColumn {
        HazardMeter(
            label = DilemmaStrings.Progress.text(),
            valueText = "${state.answers.size}/${state.round.size}",
            fraction = state.progress,
            colors = listOf(MhTheme.accents.violet, MhTheme.accents.red),
        )
        AnimatedContent(
            targetState = card,
            transitionSpec = {
                (slideInHorizontally { it / 2 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 2 } + fadeOut())
            },
            contentKey = { it.dilemma.id },
            label = "dilemma",
        ) { shown ->
            DilemmaCard(
                card = shown,
                number = state.questionNumber,
                total = state.round.size,
                answer = state.currentAnswer?.takeIf { it.dilemma.id == shown.dilemma.id },
                onChoose = onChoose,
                onRefuse = onRefuse,
            )
        }
        AnimatedVisibility(visible = state.hasAnswered, enter = fadeIn() + expandVertically()) {
            PrimaryAction(
                (if (state.isLast) DilemmaStrings.FaceJudgement else DilemmaStrings.NextDilemma).text(),
                onClick = onNext,
            )
        }
    }
}

@Composable
private fun DilemmaCard(
    card: RoundCard,
    number: Int,
    total: Int,
    answer: Answer?,
    onChoose: (Int) -> Unit,
    onRefuse: () -> Unit,
) {
    val dilemma = card.dilemma
    val accent = dilemma.deck.color()
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionLabel("${DilemmaStrings.dilemmaOf(number, total).text()}  -  ${DilemmaStrings.deck(dilemma.deck).text()}", color = accent)
        Text(dilemma.title.text(), style = MaterialTheme.typography.headlineSmall)
        Text(dilemma.prompt.text(), style = MaterialTheme.typography.bodyLarge)
        dilemma.options.forEachIndexed { index, option ->
            ChoiceCard(
                text = option.text.text(),
                onClick = { onChoose(index) },
                revealed = answer != null,
                chosen = answer?.option == option,
            )
        }
        if (answer == null) {
            TextButton(onClick = onRefuse, modifier = Modifier.fillMaxWidth()) {
                Text(DilemmaStrings.Refuse.text())
            }
        }
        AnimatedVisibility(visible = answer != null, enter = fadeIn() + expandVertically()) {
            StripCard(accent = accent) {
                SectionLabel(
                    if (answer?.refused ==
                        true
                    ) {
                        DilemmaStrings.YouRefused.text()
                    } else {
                        DilemmaStrings.ThinkAboutIt.text()
                    },
                    color = accent
                )
                Text(
                    (if (answer?.refused == true) DilemmaStrings.RefusalReflection else card.reflection).text(),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
