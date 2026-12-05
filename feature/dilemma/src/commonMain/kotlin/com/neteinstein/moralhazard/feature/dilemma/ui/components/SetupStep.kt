package com.neteinstein.moralhazard.feature.dilemma.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.components.AccentStrip
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Deck
import com.neteinstein.moralhazard.feature.dilemma.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.dilemma.ui.DilemmaStrings
import com.neteinstein.moralhazard.feature.dilemma.ui.screens.LesserEvilUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SetupStep(
    state: LesserEvilUiState,
    onToggleDeck: (Deck) -> Unit,
    onSelectLength: (RoundLength) -> Unit,
    onStart: () -> Unit,
) {
    StepColumn {
        Text(DilemmaStrings.SetupHeadline.text(), style = MaterialTheme.typography.headlineMedium)
        AccentStrip()
        Text(
            DilemmaStrings.SetupIntro.text(),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SectionLabel(DilemmaStrings.DecksLabel.text())
        Deck.entries.forEach { deck ->
            DeckToggle(
                deck = deck,
                count = state.deckSizes[deck] ?: 0,
                enabled = deck in state.decks,
                onClick = { onToggleDeck(deck) },
            )
        }
        SectionLabel(DilemmaStrings.LengthLabel.text())
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoundLength.entries.forEach { length ->
                FilterChip(
                    selected = state.roundLength == length,
                    onClick = { onSelectLength(length) },
                    label = { Text(DilemmaStrings.roundLength(length).text()) },
                )
            }
        }
        PrimaryAction(
            "${DilemmaStrings.Start.text()} (${DilemmaStrings.dilemmaCount(state.plannedSize).text()})",
            onClick = onStart,
            enabled = state.plannedSize > 0,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            DilemmaStrings.Disclaimer.text(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** A deck switch drawn like a card: colour strip on top, dimmed when switched off. */
@Composable
private fun DeckToggle(deck: Deck, count: Int, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().semantics {
            role = Role.Switch
            toggleableState = ToggleableState(enabled)
        },
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (enabled) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surface,
            contentColor = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        border = BorderStroke(1.dp, if (enabled) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(if (enabled) deck.color() else MaterialTheme.colorScheme.outlineVariant),
        )
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(DilemmaStrings.deck(deck).text(), style = MaterialTheme.typography.titleMedium)
            Text(DilemmaStrings.deckBlurb(deck).text(), style = MaterialTheme.typography.bodySmall)
            Text(DilemmaStrings.dilemmaCount(count).text(), style = MaterialTheme.typography.labelSmall)
        }
    }
}
