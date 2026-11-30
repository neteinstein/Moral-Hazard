package com.neteinstein.moralhazard.feature.incorrect.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.KickerTextStyle
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme
import com.neteinstein.moralhazard.feature.incorrect.ui.IncorrectStrings
import com.neteinstein.moralhazard.feature.incorrect.ui.screens.IncorrectUiState

@Composable
internal fun ResultsStep(state: IncorrectUiState, actions: IncorrectActions) {
    val board = state.scoreboard ?: return
    val dynamic = state.dynamic ?: return
    StepColumn {
        SectionLabel(IncorrectStrings.RoundOver.text())
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Box(Modifier.fillMaxWidth().height(10.dp).background(MhTheme.accents.red))
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(IncorrectStrings.WorstOfTheNight.text(), style = KickerTextStyle, color = MhTheme.accents.red)
                if (board.worstPlayers.isEmpty()) {
                    Text(IncorrectStrings.NobodyWorst.text(), style = MaterialTheme.typography.headlineMedium)
                    Text(IncorrectStrings.NobodyWorstBody.text(), style = MaterialTheme.typography.bodyMedium)
                } else {
                    val names = board.worstPlayers.map { IncorrectStrings.playerName(it, state.players.getOrElse(it) { "" }).text() }
                    val votes = board.rows.first { it.player == board.worstPlayers.first() }.worst
                    Text(names.joinToString(" & "), style = MaterialTheme.typography.headlineMedium)
                    Text(
                        IncorrectStrings.worstBody(votes, dynamic.voteOptions.last(), state.penalty).text(),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        ScoreTable(state)
        PrimaryAction(IncorrectStrings.AnotherRound.text(), onClick = actions.playAgain, modifier = Modifier.padding(top = 8.dp))
        SecondaryAction(IncorrectStrings.ChangeMode.text(), onClick = actions.changeDynamic)
    }
}

@Composable
private fun ScoreTable(state: IncorrectUiState) {
    val board = state.scoreboard ?: return
    val dynamic = state.dynamic ?: return
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.padding(horizontal = 14.dp)) {
            Text(
                IncorrectStrings.Player.text(),
                Modifier.weight(1.4f),
                style = KickerTextStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            dynamic.voteOptions.forEach { option ->
                Text(
                    option.text().uppercase(),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                )
            }
        }
        board.rows.forEach { row ->
            val isWorst = row.player in board.worstPlayers
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(
                        if (isWorst) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainer,
                        MaterialTheme.shapes.small,
                    )
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    Modifier.weight(1.4f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TypeSwatch(playerColor(row.player), width = 10.dp, height = 10.dp)
                    Text(
                        IncorrectStrings.playerName(row.player, state.players.getOrElse(row.player) { "" }).text(),
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                row.votes.forEachIndexed { index, count ->
                    Text(
                        count.toString(),
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall,
                        textAlign = TextAlign.End,
                        color = if (index == row.votes.lastIndex) MhTheme.accents.red else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
