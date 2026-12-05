package com.neteinstein.moralhazard.feature.home.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.components.GameGlyph
import com.neteinstein.moralhazard.core.designsystem.ui.components.GlyphKind
import com.neteinstein.moralhazard.core.designsystem.ui.components.pressScale
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme
import com.neteinstein.moralhazard.feature.home.domain.model.GameAccent
import com.neteinstein.moralhazard.feature.home.domain.model.GameId
import com.neteinstein.moralhazard.feature.home.domain.model.GameInfo

/** A lobby entry: dark card with the game's colour strip across the top, like every card in the app. */
@Composable
internal fun GameCard(game: GameInfo, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val accent = game.accent.color()
    val interaction = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        interactionSource = interaction,
        modifier = modifier.fillMaxWidth().pressScale(interaction),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(Modifier.fillMaxWidth().height(8.dp).background(accent))
        Row(
            Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Box(
                Modifier.size(64.dp).background(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center,
            ) {
                GameGlyph(kind = game.id.glyph(), color = accent, size = 40.dp)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(game.title.text(), style = MaterialTheme.typography.titleLarge)
                Text(game.tagline.text(), style = MaterialTheme.typography.bodyMedium, color = accent)
                Text(
                    game.description.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun GameAccent.color(): Color = when (this) {
    GameAccent.Red -> MhTheme.accents.red
    GameAccent.Yellow -> MhTheme.accents.yellow
    GameAccent.Teal -> MhTheme.accents.teal
    GameAccent.Violet -> MhTheme.accents.violet
    GameAccent.Blue -> MhTheme.accents.blue
    GameAccent.Orange -> MhTheme.accents.orange
}

private fun GameId.glyph(): GlyphKind = when (this) {
    GameId.LesserEvil -> GlyphKind.Fork
    GameId.Judge -> GlyphKind.Gavel
    GameId.Honest -> GlyphKind.Horns
    GameId.Ranking -> GlyphKind.Podium
    GameId.YesOrNo -> GlyphKind.Cards
}
