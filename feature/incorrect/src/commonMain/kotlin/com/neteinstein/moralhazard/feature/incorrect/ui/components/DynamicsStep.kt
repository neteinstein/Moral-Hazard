package com.neteinstein.moralhazard.feature.incorrect.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.feature.incorrect.domain.model.GameDynamic
import com.neteinstein.moralhazard.feature.incorrect.ui.IncorrectStrings
import com.neteinstein.moralhazard.feature.incorrect.ui.screens.IncorrectUiState

@Composable
internal fun DynamicsStep(state: IncorrectUiState, actions: IncorrectActions) {
    StepColumn {
        Text(IncorrectStrings.DynamicsTitle.text(), style = MaterialTheme.typography.headlineMedium)
        state.dynamics.forEachIndexed { index, dynamic ->
            DynamicCard(
                number = index + 1,
                dynamic = dynamic,
                selected = dynamic.id == state.dynamicId,
                onClick = { actions.selectDynamic(dynamic.id) },
            )
        }
        val selected = state.dynamic
        if (selected != null) {
            PrimaryAction(IncorrectStrings.play(selected.name).text(), onClick = actions.confirmDynamic)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DynamicCard(number: Int, dynamic: GameDynamic, selected: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().semantics { this.selected = selected },
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainer,
        ),
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                number.toString().padStart(2, '0'),
                modifier = Modifier.width(24.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(dynamic.name.text(), style = MaterialTheme.typography.titleMedium)
                Text(dynamic.rules.text(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    dynamic.cardTypes.sortedBy { it.ordinal }.forEach { type ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TypeSwatch(type.color())
                            Text(IncorrectStrings.type(type).text(), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
