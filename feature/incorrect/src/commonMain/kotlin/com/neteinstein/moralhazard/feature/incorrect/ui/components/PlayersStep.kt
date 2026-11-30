package com.neteinstein.moralhazard.feature.incorrect.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.components.MhIcons
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme
import com.neteinstein.moralhazard.feature.incorrect.ui.IncorrectStrings
import com.neteinstein.moralhazard.feature.incorrect.ui.screens.IncorrectUiState

@Composable
internal fun PlayersStep(state: IncorrectUiState, actions: IncorrectActions) {
    StepColumn {
        Text(IncorrectStrings.PlayersTitle.text(), style = MaterialTheme.typography.headlineMedium)
        Text(
            IncorrectStrings.PlayersHint.text(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        SectionLabel(IncorrectStrings.playerCount(state.players.size).text())
        state.players.forEachIndexed { index, typed ->
            val placeholder = IncorrectStrings.playerName(index, "")
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TypeSwatch(playerColor(index), width = 12.dp, height = 12.dp)
                OutlinedTextField(
                    value = typed,
                    onValueChange = { actions.renamePlayer(index, it) },
                    modifier = Modifier.weight(1f),
                    label = { Text(placeholder.text()) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                )
                IconButton(onClick = { actions.removePlayer(index) }, enabled = state.canRemovePlayer) {
                    Icon(
                        MhIcons.Close,
                        contentDescription = IncorrectStrings.removePlayer(IncorrectStrings.playerName(index, typed)).text()
                    )
                }
            }
        }
        OutlinedButton(
            onClick = actions.addPlayer,
            enabled = state.canAddPlayer,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Icon(MhIcons.Add, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
            Text(IncorrectStrings.AddPlayer.text())
        }
        PrimaryAction(IncorrectStrings.PickMode.text(), onClick = actions.confirmPlayers, modifier = Modifier.padding(top = 8.dp))
        Text(
            IncorrectStrings.StaysOnPhone.text(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Each seat gets a strip colour, so players can spot their row. */
@Composable
internal fun playerColor(index: Int) = MhTheme.accents.all[index % MhTheme.accents.all.size]
