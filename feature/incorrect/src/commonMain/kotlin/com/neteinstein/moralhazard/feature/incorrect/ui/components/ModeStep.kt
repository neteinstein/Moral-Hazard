package com.neteinstein.moralhazard.feature.incorrect.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.components.AccentStrip
import com.neteinstein.moralhazard.core.designsystem.ui.components.MhIcons
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme
import com.neteinstein.moralhazard.feature.incorrect.ui.IncorrectStrings
import com.neteinstein.moralhazard.feature.incorrect.ui.screens.IncorrectUiState

@Composable
internal fun ModeStep(state: IncorrectUiState, actions: IncorrectActions) {
    StepColumn {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(IncorrectStrings.Title.text(), style = MaterialTheme.typography.displaySmall)
            AccentStrip()
            Text(IncorrectStrings.Tagline.text(), style = MaterialTheme.typography.bodyLarge)
            SectionLabel(IncorrectStrings.Audience.text())
        }
        SectionLabel(IncorrectStrings.HowToPlay.text(), Modifier.padding(top = 8.dp))
        ModeCard(
            title = IncorrectStrings.PhoneMode.text(),
            body = IncorrectStrings.PhoneModeBody.text(),
            highlighted = true,
            onClick = actions.choosePhoneMode,
        )
        ModeCard(
            title = IncorrectStrings.OfflineMode.text(),
            body = IncorrectStrings.OfflineModeBody.text(),
            highlighted = false,
            onClick = actions.chooseOfflineMode,
        )
        SectionLabel(IncorrectStrings.HouseRules.text(), Modifier.padding(top = 8.dp))
        state.houseRules.forEachIndexed { index, rule ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TypeSwatch(MhTheme.accents.all[index % MhTheme.accents.all.size], Modifier.padding(top = 9.dp))
                Text(rule.text(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(
            IncorrectStrings.NotForTheFaintHearted.text(),
            style = MaterialTheme.typography.bodySmall,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** A big tappable choice. The highlighted one is filled, so the default path is obvious. */
@Composable
private fun ModeCard(title: String, body: String, highlighted: Boolean, onClick: () -> Unit) {
    val container = if (highlighted) MaterialTheme.colorScheme.primary else Color.Transparent
    val content = if (highlighted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = container, contentColor = content),
        border = if (highlighted) null else BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(body, style = MaterialTheme.typography.bodySmall, color = content.copy(alpha = 0.75f))
            }
            // The back arrow, mirrored, reads as "go".
            Icon(MhIcons.ArrowBack, contentDescription = null, modifier = Modifier.padding(start = 4.dp).graphicsMirror())
        }
    }
}
