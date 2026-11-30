package com.neteinstein.moralhazard.feature.incorrect.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.components.MhIcons
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme
import com.neteinstein.moralhazard.feature.incorrect.ui.IncorrectStrings
import com.neteinstein.moralhazard.feature.incorrect.ui.screens.IncorrectUiState

private const val URGENT_SECONDS = 10

@Composable
internal fun PlayStep(state: IncorrectUiState, actions: IncorrectActions) {
    val dynamic = state.dynamic ?: return
    val card = state.currentCard ?: return
    StepColumn {
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                SectionLabel(IncorrectStrings.cardOf(state.cardNumber, state.deck.size).text())
                Text(
                    IncorrectStrings.UpNext.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    IncorrectStrings.playerName(state.currentPlayer, state.players[state.currentPlayer]).text(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = playerColor(state.currentPlayer),
                )
            }
            TimerButton(state = state, onClick = actions.startTimer)
        }
        AnimatedContent(
            targetState = card,
            contentKey = { it.id },
            transitionSpec = { (slideInHorizontally { it / 2 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 2 } + fadeOut()) },
            label = "card",
        ) { shown ->
            CardFace(card = shown, footer = IncorrectStrings.AnswerHint.text())
        }
        Text(dynamic.name.text(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(IncorrectStrings.HandsUp.text(), Modifier.weight(1f))
            Text(IncorrectStrings.votesCast(state.votesCast, state.voters).text(), style = MaterialTheme.typography.labelLarge)
            TextButton(onClick = actions.clearVotes, enabled = state.votesCast > 0) { Text(IncorrectStrings.Clear.text()) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            dynamic.voteOptions.forEachIndexed { option, label ->
                VoteButton(
                    label = label.text(),
                    count = state.votes[option],
                    worst = option == dynamic.voteOptions.lastIndex,
                    enabled = !state.votingClosed,
                    onClick = { actions.vote(option) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = actions.passCard,
                modifier = Modifier.heightIn(min = 56.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) { Text(IncorrectStrings.Pass.text()) }
            Button(onClick = actions.nextCard, modifier = Modifier.weight(1f).heightIn(min = 56.dp)) {
                Text(IncorrectStrings.NextCard.text(), style = MaterialTheme.typography.titleMedium)
            }
        }
        TextButton(onClick = actions.finishRound, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(IncorrectStrings.EndRound.text())
        }
    }
}

/** Shows the seconds left; tap to (re)start. Turns red for the last [URGENT_SECONDS]. */
@Composable
private fun TimerButton(state: IncorrectUiState, onClick: () -> Unit) {
    val urgent = state.timerRunning && state.secondsLeft <= URGENT_SECONDS
    val label = "${state.secondsLeft / 60}:${(state.secondsLeft % 60).toString().padStart(2, '0')}"
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 48.dp),
        border = BorderStroke(1.dp, if (urgent) MhTheme.accents.red else MaterialTheme.colorScheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (urgent) MhTheme.accents.red else MaterialTheme.colorScheme.surface,
            contentColor = if (urgent) MhTheme.accents.onAccent else MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Icon(MhIcons.Timer, contentDescription = IncorrectStrings.StartTimer.text(), modifier = Modifier.padding(end = 6.dp))
        Text(label, style = MaterialTheme.typography.titleMedium)
    }
}

/** One vote option with its running count. The "worst" option is outlined in red. */
@Composable
private fun VoteButton(label: String, count: Int, worst: Boolean, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 84.dp),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.5.dp, if (worst) MhTheme.accents.red else MaterialTheme.colorScheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        ),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
            Text(count.toString(), style = MaterialTheme.typography.headlineSmall)
        }
    }
}
