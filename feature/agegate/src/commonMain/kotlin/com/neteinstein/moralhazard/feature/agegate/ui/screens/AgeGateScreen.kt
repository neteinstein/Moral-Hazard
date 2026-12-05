package com.neteinstein.moralhazard.feature.agegate.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neteinstein.moralhazard.core.designsystem.ui.components.MhBackground
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MoralHazardTheme
import com.neteinstein.moralhazard.feature.agegate.domain.model.MinorOption
import com.neteinstein.moralhazard.feature.agegate.ui.components.AskStep
import com.neteinstein.moralhazard.feature.agegate.ui.components.MinorStep
import com.neteinstein.moralhazard.feature.agegate.ui.components.SeeYouLaterStep
import org.koin.compose.viewmodel.koinViewModel

/** The 18+ gate shown before the lobby. [onAdmitted] fires once the player confirms they're an adult. */
@Composable
fun AgeGateScreen(onAdmitted: () -> Unit, viewModel: AgeGateViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.phase) {
        if (state.phase == AgeGatePhase.Admitted) onAdmitted()
    }
    AgeGateContent(
        state = state,
        onAdult = viewModel::iAmAnAdult,
        onNotAdult = viewModel::iAmNotAnAdult,
        onChoose = viewModel::choose,
        onTryAgain = viewModel::tryAgain,
    )
}

@Composable
fun AgeGateContent(
    state: AgeGateUiState,
    onAdult: () -> Unit,
    onNotAdult: () -> Unit,
    onChoose: (MinorOption) -> Unit,
    onTryAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MhBackground(modifier) {
        Scaffold(containerColor = Color.Transparent) { padding ->
            AnimatedContent(
                targetState = state.phase,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.fillMaxSize().padding(padding),
                label = "phase",
            ) { phase ->
                when (phase) {
                    AgeGatePhase.Ask, AgeGatePhase.Admitted -> AskStep(onAdult = onAdult, onNotAdult = onNotAdult)
                    AgeGatePhase.Minor -> MinorStep(state = state, onChoose = onChoose)
                    AgeGatePhase.SeeYouLater -> SeeYouLaterStep(onTryAgain = onTryAgain)
                }
            }
        }
    }
}

@Preview
@Composable
private fun AgeGateAskPreview() {
    MoralHazardTheme(darkTheme = true) {
        AgeGateContent(state = AgeGateUiState(), onAdult = {}, onNotAdult = {}, onChoose = {}, onTryAgain = {})
    }
}

@Preview
@Composable
private fun AgeGateMinorPreview() {
    MoralHazardTheme(darkTheme = true) {
        AgeGateContent(
            state = AgeGateUiState(phase = AgeGatePhase.Minor, attempts = mapOf(MinorOption.ParentsSaidSo to 2, MinorOption.TinyPeek to 3)),
            onAdult = {},
            onNotAdult = {},
            onChoose = {},
            onTryAgain = {},
        )
    }
}
