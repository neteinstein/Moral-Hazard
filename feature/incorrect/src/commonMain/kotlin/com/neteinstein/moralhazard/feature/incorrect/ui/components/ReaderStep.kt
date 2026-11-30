package com.neteinstein.moralhazard.feature.incorrect.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.components.MhIcons
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.feature.incorrect.domain.model.CardType
import com.neteinstein.moralhazard.feature.incorrect.ui.IncorrectStrings
import com.neteinstein.moralhazard.feature.incorrect.ui.screens.IncorrectUiState

/** Offline mode: one phone in the middle of the table, used only to read cards. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ReaderStep(state: IncorrectUiState, actions: IncorrectActions) {
    StepColumn {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CardType.entries.forEach { type ->
                val on = type in state.readerTypes
                FilterChip(
                    selected = on,
                    onClick = { actions.toggleReaderType(type) },
                    label = { Text(IncorrectStrings.type(type).text()) },
                    leadingIcon = { TypeSwatch(if (on) type.color() else MaterialTheme.colorScheme.outlineVariant) },
                )
            }
        }
        val card = state.readerCard
        if (card == null) {
            Box(
                Modifier.fillMaxWidth().heightIn(min = 320.dp).padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    IncorrectStrings.ReaderEmpty.text(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            CardFace(
                card = card,
                modifier = Modifier.heightIn(min = 360.dp),
                footer = IncorrectStrings.TapToAdvance.text(),
                onClick = actions.readerNext,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedIconButton(
                onClick = actions.readerPrevious,
                enabled = card != null,
                modifier = Modifier.size(56.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Icon(MhIcons.ChevronLeft, contentDescription = IncorrectStrings.Previous.text())
            }
            OutlinedIconButton(
                onClick = actions.readerShuffle,
                enabled = card != null,
                modifier = Modifier.size(56.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Icon(MhIcons.Shuffle, contentDescription = IncorrectStrings.ShuffleDeck.text())
            }
            Button(onClick = actions.readerNext, enabled = card != null, modifier = Modifier.weight(1f).heightIn(min = 56.dp)) {
                val label = if (card == null) IncorrectStrings.Next else IncorrectStrings.next(state.readerIndex + 1, state.readerDeck.size)
                Text(label.text(), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
