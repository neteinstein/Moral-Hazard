package com.neteinstein.moralhazard.feature.dilemma.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.components.AccentStrip
import com.neteinstein.moralhazard.core.designsystem.ui.components.ConfettiBurst
import com.neteinstein.moralhazard.core.designsystem.ui.components.HazardMeter
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Answer
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Portrait
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Verdict
import com.neteinstein.moralhazard.feature.dilemma.ui.DilemmaStrings

@Composable
internal fun PortraitStep(
    portrait: Portrait,
    answers: List<Answer>,
    onPlayAgain: () -> Unit,
    onChangeDecks: () -> Unit,
    onBack: () -> Unit,
) {
    Box {
        StepColumn {
            SectionLabel(DilemmaStrings.YourPortrait.text())
            AccentStrip()

            portrait.norm?.let { norm ->
                StripCard(accent = MhTheme.accents.violet) {
                    SectionLabel(DilemmaStrings.NormKicker.text(), color = MhTheme.accents.violet)
                    HazardMeter(
                        label = DilemmaStrings.PickedTheNorm.text(),
                        valueText = "${(norm.fraction * 100).toInt()}%",
                        fraction = norm.fraction,
                        colors = listOf(MhTheme.accents.blue, MhTheme.accents.violet),
                    )
                    Text(DilemmaStrings.normDetail(norm.picked, norm.eligible).text(), style = MaterialTheme.typography.bodyMedium)
                    VerdictText(norm.verdict)
                    Text(
                        DilemmaStrings.FlipTest.text(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            portrait.valueVerdict?.let { verdict ->
                val top = portrait.values.firstOrNull()?.count?.coerceAtLeast(1) ?: 1
                StripCard(accent = MhTheme.accents.red) {
                    SectionLabel(DilemmaStrings.ValuesKicker.text(), color = MhTheme.accents.red)
                    VerdictText(verdict)
                    portrait.values.forEach { (value, count) ->
                        HazardMeter(
                            label = "${DilemmaStrings.value(value).text()} - ${DilemmaStrings.valueBlurb(value).text()}",
                            valueText = "$count",
                            fraction = count.toFloat() / top,
                            colors = listOf(value.color(), value.color()),
                        )
                    }
                }
            }

            if (portrait.refused > 0) {
                StripCard(accent = MhTheme.accents.yellow) {
                    SectionLabel(DilemmaStrings.RefusalsKicker.text(), color = MhTheme.accents.yellow)
                    Text(DilemmaStrings.refusals(portrait.refused, portrait.total).text(), style = MaterialTheme.typography.titleMedium)
                    portrait.refusalVerdict?.let { VerdictText(it) }
                }
            }

            SectionLabel(DilemmaStrings.YourAnswers.text())
            answers.forEach { answer ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(answer.dilemma.title.text(), style = MaterialTheme.typography.titleSmall, color = answer.dilemma.deck.color())
                    Text(
                        (answer.option?.text ?: DilemmaStrings.YouRefused).text(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            PrimaryAction(DilemmaStrings.PlayAgain.text(), onClick = onPlayAgain)
            SecondaryAction(DilemmaStrings.ChangeDecks.text(), onClick = onChangeDecks)
            SecondaryAction(DilemmaStrings.BackToLobby.text(), onClick = onBack)
        }
        ConfettiBurst(trigger = 1, colors = MhTheme.accents.all, modifier = Modifier.matchParentSize(), pieces = 70)
    }
}

@Composable
private fun VerdictText(verdict: Verdict) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(verdict.title.text(), style = MaterialTheme.typography.headlineSmall)
        Text(verdict.description.text(), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
