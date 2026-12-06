package com.neteinstein.moralhazard.feature.audience.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.designsystem.ui.components.AccentStrip
import com.neteinstein.moralhazard.core.designsystem.ui.components.popIn
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme
import com.neteinstein.moralhazard.feature.audience.ui.AudienceStrings
import com.neteinstein.moralhazard.feature.audience.ui.screens.AudienceUiState

@Composable
internal fun AskStep(onYes: () -> Unit, onNo: () -> Unit) {
    StepColumn {
        AudienceGlyph(Modifier.align(Alignment.CenterHorizontally).size(width = 168.dp, height = 96.dp).popIn(Unit))
        SectionLabel(AudienceStrings.Kicker.text(), color = MhTheme.accents.teal)
        Text(AudienceStrings.Title.text(), style = MaterialTheme.typography.headlineLarge)
        AccentStrip()
        Text(AudienceStrings.Body.text(), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(AudienceStrings.Question.text(), style = MaterialTheme.typography.titleLarge)
        PrimaryAction(AudienceStrings.Yes.text(), onClick = onYes)
        SecondaryAction(AudienceStrings.No.text(), onClick = onNo)
    }
}

@Composable
internal fun PickStep(
    state: AudienceUiState,
    onToggle: (Audience) -> Unit,
    onClear: () -> Unit,
    onBackToQuestion: () -> Unit,
    onConfirm: () -> Unit,
) {
    StepColumn {
        if (!state.editing) SectionLabel(AudienceStrings.PickKicker.text(), color = MhTheme.accents.teal)
        Text(AudienceStrings.PickTitle.text(), style = MaterialTheme.typography.headlineSmall)
        Text(
            (if (state.editing) AudienceStrings.EditBody else AudienceStrings.PickBody).text(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.groups.forEach { group -> GroupRow(group, checked = group in state.selected, onToggle = { onToggle(group) }) }
        }
        PrimaryAction(AudienceStrings.confirm(state.selected.size, state.editing).text(), onClick = onConfirm)
        if (state.selected.isNotEmpty()) SecondaryAction(AudienceStrings.ClearAll.text(), onClick = onClear)
        if (!state.editing) SecondaryAction(AudienceStrings.Back.text(), onClick = onBackToQuestion)
    }
}

/** One group of the checklist: the whole row toggles it. */
@Composable
private fun GroupRow(group: Audience, checked: Boolean, onToggle: () -> Unit) {
    val accent = MhTheme.accents.teal
    val shape = MaterialTheme.shapes.medium
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (checked) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, if (checked) accent else MaterialTheme.colorScheme.outlineVariant, shape)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(
                checkedColor = accent,
                checkmarkColor = MhTheme.accents.onAccent,
                uncheckedColor = MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier.padding(8.dp),
        )
        Column(Modifier.weight(1f).padding(start = 4.dp, end = 8.dp)) {
            Text(group.label.text(), style = MaterialTheme.typography.titleSmall)
            group.examples?.let {
                Text(it.text(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Three people side by side, each in a different strip colour: the audience. */
@Composable
private fun AudienceGlyph(modifier: Modifier = Modifier) {
    val colors = listOf(MhTheme.accents.violet, MhTheme.accents.teal, MhTheme.accents.orange)
    Canvas(modifier) {
        val unit = size.height
        person(Offset(size.width * 0.22f, unit * 0.58f), unit * 0.78f, colors[0])
        person(Offset(size.width * 0.78f, unit * 0.58f), unit * 0.78f, colors[2])
        person(Offset(size.width * 0.5f, unit * 0.5f), unit, colors[1])
    }
}

// A head over a pair of shoulders, centred on [centre] and [height] tall.
private fun DrawScope.person(centre: Offset, height: Float, color: Color) {
    val head = height * 0.2f
    drawCircle(color, radius = head, center = Offset(centre.x, centre.y - height * 0.22f))
    drawArc(
        color = color,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(centre.x - height * 0.36f, centre.y + height * 0.06f),
        size = Size(height * 0.72f, height * 0.72f),
    )
}
