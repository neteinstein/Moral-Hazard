package com.neteinstein.moralhazard.feature.incorrect.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme
import com.neteinstein.moralhazard.feature.incorrect.domain.model.CardType

/** The strip colour of each card type. Colours also differ in lightness, not hue alone. */
@Composable
internal fun CardType.color(): Color = when (this) {
    CardType.Situation -> MhTheme.accents.red
    CardType.Question -> MhTheme.accents.blue
    CardType.Ranking -> MhTheme.accents.yellow
    CardType.Jury -> MhTheme.accents.violet
    CardType.Confession -> MhTheme.accents.teal
    CardType.Dilemma -> MhTheme.accents.orange
}

/** A small bar in a card type's colour, for chips and lists. Decorative. */
@Composable
internal fun TypeSwatch(color: Color, modifier: Modifier = Modifier, width: Dp = 14.dp, height: Dp = 6.dp) {
    Box(modifier.size(width, height).background(color, RoundedCornerShape(2.dp)))
}
