package com.neteinstein.moralhazard.feature.incorrect.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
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
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.feature.incorrect.domain.model.CardType
import com.neteinstein.moralhazard.feature.incorrect.domain.model.Penalty
import com.neteinstein.moralhazard.feature.incorrect.ui.IncorrectStrings
import com.neteinstein.moralhazard.feature.incorrect.ui.screens.IncorrectUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SetupStep(state: IncorrectUiState, actions: IncorrectActions) {
    val dynamic = state.dynamic ?: return
    StepColumn {
        Text(IncorrectStrings.SetupTitle.text(), style = MaterialTheme.typography.headlineMedium)
        Text(dynamic.name.text(), style = MaterialTheme.typography.titleMedium)
        SectionLabel(IncorrectStrings.deckCount(state.playableCount).text())
        dynamic.cardTypes.sortedBy { it.ordinal }.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { type ->
                    TypeToggle(
                        type = type,
                        count = state.typeCounts[type] ?: 0,
                        enabled = type in state.enabledTypes,
                        onClick = { actions.toggleType(type) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) Box(Modifier.weight(1f))
            }
        }
        if (!state.canStart) {
            Text(IncorrectStrings.NoCards.text(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        SectionLabel(IncorrectStrings.PenaltyLabel.text())
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Penalty.entries.forEach { penalty ->
                FilterChip(
                    selected = state.penalty == penalty,
                    onClick = { actions.selectPenalty(penalty) },
                    label = { Text(IncorrectStrings.penalty(penalty).text()) },
                )
            }
        }
        PrimaryAction(
            IncorrectStrings.Shuffle.text(),
            onClick = actions.startGame,
            enabled = state.canStart,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            IncorrectStrings.Consent.text(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** A card-type switch drawn like a mini card: colour strip on top, dimmed when switched off. */
@Composable
private fun TypeToggle(type: CardType, count: Int, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val name = IncorrectStrings.type(type).text()
    Card(
        onClick = onClick,
        modifier = modifier.semantics {
            role = Role.Switch
            toggleableState = ToggleableState(enabled)
        },
        shape = MaterialTheme.shapes.small,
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
                .background(if (enabled) type.color() else MaterialTheme.colorScheme.outlineVariant),
        )
        Column(Modifier.padding(12.dp)) {
            Text(name, style = MaterialTheme.typography.titleSmall)
            Text(IncorrectStrings.cards(count).text(), style = MaterialTheme.typography.labelSmall)
        }
    }
}
