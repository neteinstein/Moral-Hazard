package com.neteinstein.moralhazard.feature.agegate.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.neteinstein.moralhazard.core.designsystem.ui.components.AccentStrip
import com.neteinstein.moralhazard.core.designsystem.ui.components.AppMark
import com.neteinstein.moralhazard.core.designsystem.ui.components.ConfettiBurst
import com.neteinstein.moralhazard.core.designsystem.ui.components.Stamp
import com.neteinstein.moralhazard.core.designsystem.ui.components.popIn
import com.neteinstein.moralhazard.core.designsystem.ui.components.pressScale
import com.neteinstein.moralhazard.core.designsystem.ui.components.wiggle
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.KickerTextStyle
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MhTheme
import com.neteinstein.moralhazard.feature.agegate.domain.model.Dodge
import com.neteinstein.moralhazard.feature.agegate.domain.model.MinorOption
import com.neteinstein.moralhazard.feature.agegate.domain.model.RetroObject
import com.neteinstein.moralhazard.feature.agegate.domain.model.SHRINK_STEPS
import com.neteinstein.moralhazard.feature.agegate.ui.AgeGateStrings
import com.neteinstein.moralhazard.feature.agegate.ui.screens.AgeGateUiState

@Composable
internal fun AskStep(onAdult: () -> Unit, onNotAdult: () -> Unit) {
    StepColumn {
        Box(Modifier.align(Alignment.CenterHorizontally)) {
            AppMark(size = 120.dp, modifier = Modifier.popIn(Unit))
            Stamp(AgeGateStrings.Stamp.text(), MhTheme.accents.orange, Modifier.align(Alignment.BottomEnd).offset(x = 28.dp, y = 8.dp))
        }
        SectionLabel(AgeGateStrings.Kicker.text(), color = MhTheme.accents.orange)
        Text(AgeGateStrings.Title.text(), style = MaterialTheme.typography.headlineLarge)
        AccentStrip()
        Text(AgeGateStrings.Body.text(), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(AgeGateStrings.Question.text(), style = MaterialTheme.typography.titleLarge)
        PrimaryAction(AgeGateStrings.Adult.text(), onClick = onAdult)
        SecondaryAction(AgeGateStrings.NotAdult.text(), onClick = onNotAdult)
    }
}

@Composable
internal fun QuizStep(state: AgeGateUiState, onAnswer: (Int) -> Unit) {
    StepColumn {
        SectionLabel(AgeGateStrings.QuizKicker.text(), color = MhTheme.accents.orange)
        Text(AgeGateStrings.QuizTitle.text(), style = MaterialTheme.typography.headlineLarge)
        AnimatedContent(
            targetState = AgeGateStrings.quizMiss(state.misses) ?: AgeGateStrings.QuizBody,
            transitionSpec = { (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut()) },
            label = "miss",
        ) { line ->
            Text(
                line.text(),
                style = if (state.misses == 0) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleMedium,
                color = if (state.misses == 0) MaterialTheme.colorScheme.onSurfaceVariant else MhTheme.accents.orange,
                modifier = Modifier.wiggle(state.misses),
            )
        }
        AnimatedContent(
            targetState = state.quizIndex,
            transitionSpec = { (slideInHorizontally { it } + fadeIn()) togetherWith (slideOutHorizontally { -it } + fadeOut()) },
            label = "object",
        ) { index ->
            val question = state.quiz.getOrNull(index)
            if (question != null) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        AgeGateStrings.quizProgress(index + 1, state.quiz.size).text().uppercase(),
                        style = KickerTextStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(196.dp)
                            .clip(MaterialTheme.shapes.large)
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
                        contentAlignment = Alignment.Center,
                    ) {
                        RetroDrawing(
                            item = question.item,
                            colors = RetroInk(body = question.item.accent(), ink = Color.Black, paper = Color.White),
                            description = AgeGateStrings.MysteryObject.text(),
                            modifier = Modifier.size(176.dp).popIn(index),
                        )
                    }
                    question.answers.forEachIndexed { answer, text -> OptionButton(text.text(), onClick = { onAnswer(answer) }) }
                }
            }
        }
    }
}

@Composable
private fun RetroObject.accent(): Color = when (this) {
    RetroObject.FloppyDisk -> MhTheme.accents.blue
    RetroObject.Cassette -> MhTheme.accents.orange
    RetroObject.Walkman -> MhTheme.accents.teal
    RetroObject.RotaryPhone -> MhTheme.accents.red
    RetroObject.VhsTape -> MhTheme.accents.violet
}

@Composable
internal fun TooYoungStep(onRetry: () -> Unit, onAdmit: () -> Unit) {
    StepColumn {
        Stamp("?!", MhTheme.accents.orange, Modifier.align(Alignment.CenterHorizontally))
        Text(AgeGateStrings.TooYoungTitle.text(), style = MaterialTheme.typography.headlineLarge, modifier = Modifier.popIn(Unit))
        Text(
            AgeGateStrings.TooYoungBody.text(),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        PrimaryAction(AgeGateStrings.TooYoungRetry.text(), onClick = onRetry)
        SecondaryAction(AgeGateStrings.TooYoungAdmit.text(), onClick = onAdmit)
    }
}

@Composable
internal fun MinorStep(state: AgeGateUiState, onChoose: (MinorOption) -> Unit) {
    StepColumn {
        SectionLabel(AgeGateStrings.MinorTitle.text(), color = MhTheme.accents.orange)
        Text(AgeGateStrings.MinorPrompt.text(), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.popIn(Unit))
        AnimatedContent(
            targetState = AgeGateStrings.taunt(state.totalAttempts).text(),
            transitionSpec = { (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut()) },
            label = "taunt",
        ) { taunt ->
            Text(
                taunt,
                style = MaterialTheme.typography.titleMedium,
                color = MhTheme.accents.orange,
                modifier = Modifier.wiggle(state.totalAttempts),
            )
        }
        MinorOption.entries.forEach { option ->
            val attempts = state.attemptsOf(option)
            when (option.dodge) {
                Dodge.RunAway -> RunAwayOption(AgeGateStrings.option(option, attempts).text(), attempts) { onChoose(option) }

                Dodge.Rewrite -> RewriteOption(AgeGateStrings.option(option, attempts).text()) { onChoose(option) }

                Dodge.Shrink -> ShrinkOption(AgeGateStrings.option(option, attempts).text(), attempts, state.isGone(option)) {
                    onChoose(option)
                }

                Dodge.None -> OptionButton(AgeGateStrings.option(option, attempts).text(), onClick = { onChoose(option) })
            }
        }
    }
}

/** Jumps somewhere else every time it's tapped, and on the Web as soon as the mouse comes near. */
@Composable
private fun RunAwayOption(text: String, attempts: Int, onDodge: () -> Unit) {
    val spot = RunAwaySpots[attempts % RunAwaySpots.size]
    val x by animateDpAsState(
        spot.x.dp,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "x"
    )
    val y by animateDpAsState(
        spot.y.dp,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "y"
    )
    val tilt by animateFloatAsState(if (attempts % 2 == 0) 0f else 5f, label = "tilt")
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        OptionButton(
            text = text,
            onClick = onDodge,
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .offset(x = x, y = y)
                .graphicsLayer { rotationZ = tilt }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            if (awaitPointerEvent().type == PointerEventType.Enter) onDodge()
                        }
                    }
                },
        )
    }
}

/** Swaps its text for something that is not a way in, with a little slot-machine roll. */
@Composable
private fun RewriteOption(text: String, onRewrite: () -> Unit) {
    AnimatedContent(
        targetState = text,
        transitionSpec = { (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut()) },
        label = "rewrite",
    ) { shown ->
        OptionButton(shown, onClick = onRewrite)
    }
}

/** Gets smaller with every try, then leaves. */
@Composable
private fun ShrinkOption(text: String, attempts: Int, gone: Boolean, onShrink: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = (1f - attempts.toFloat() / SHRINK_STEPS).coerceAtLeast(0f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "shrink",
    )
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        if (!gone) {
            OptionButton(
                text,
                onClick = onShrink,
                modifier = Modifier.graphicsLayer {
                    scaleX = scale.coerceAtLeast(MIN_SCALE)
                    scaleY = scale.coerceAtLeast(MIN_SCALE)
                },
            )
        }
        AnimatedVisibility(visible = gone, enter = fadeIn()) {
            Text(
                AgeGateStrings.TinyPeekGone.text(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OptionButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        interactionSource = interaction,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp).pressScale(interaction),
    ) {
        Text(text, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun SeeYouLaterStep(onTryAgain: () -> Unit) {
    Box {
        StepColumn {
            Stamp(AgeGateStrings.Stamp.text(), MhTheme.accents.teal, Modifier.align(Alignment.CenterHorizontally))
            Text(AgeGateStrings.SeeYouTitle.text(), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.popIn(Unit))
            Text(
                AgeGateStrings.SeeYouBody.text(),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SecondaryAction(AgeGateStrings.TryAgain.text(), onClick = onTryAgain)
        }
        ConfettiBurst(
            trigger = 1,
            colors = MhTheme.accents.all,
            modifier = Modifier.matchParentSize(),
            origin = Offset(0.5f, 0.2f),
            pieces = 60
        )
    }
}

/** Where the runaway button goes next, in dp from the centre. */
private val RunAwaySpots = listOf(
    Offset(0f, 0f),
    Offset(60f, -6f),
    Offset(-64f, 10f),
    Offset(38f, 14f),
    Offset(-46f, -8f),
    Offset(70f, 6f),
)

private const val MIN_SCALE = 0.15f
