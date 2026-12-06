package com.neteinstein.moralhazard.feature.honest.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neteinstein.moralhazard.core.audience.SessionAudienceRepository
import com.neteinstein.moralhazard.core.designsystem.ui.components.MhBackground
import com.neteinstein.moralhazard.core.designsystem.ui.components.MhTopBar
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MoralHazardTheme
import com.neteinstein.moralhazard.feature.honest.data.InMemoryConfessionRepository
import com.neteinstein.moralhazard.feature.honest.domain.model.Reaction
import com.neteinstein.moralhazard.feature.honest.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.honest.domain.usecase.DealConfessionsUseCase
import com.neteinstein.moralhazard.feature.honest.ui.HonestStrings
import com.neteinstein.moralhazard.feature.honest.ui.components.PlayStep
import com.neteinstein.moralhazard.feature.honest.ui.components.SetupStep
import com.neteinstein.moralhazard.feature.honest.ui.components.SummaryStep
import kotlin.random.Random
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HonestScreen(onBack: () -> Unit, viewModel: HonestViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HonestContent(
        state = state,
        onBack = onBack,
        onSelectLength = viewModel::selectRoundLength,
        onStart = viewModel::start,
        onReact = viewModel::react,
        onNext = viewModel::next,
        onChangeLength = viewModel::backToSetup,
    )
}

@Composable
fun HonestContent(
    state: HonestUiState,
    onBack: () -> Unit,
    onSelectLength: (RoundLength) -> Unit,
    onStart: () -> Unit,
    onReact: (Reaction) -> Unit,
    onNext: () -> Unit,
    onChangeLength: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MhBackground(modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { MhTopBar(title = HonestStrings.Title.text(), onBack = onBack) },
        ) { padding ->
            AnimatedContent(
                targetState = state.phase,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.fillMaxSize().padding(padding),
                label = "phase",
            ) { phase ->
                when (phase) {
                    HonestPhase.Setup -> SetupStep(state = state, onSelectLength = onSelectLength, onStart = onStart)

                    HonestPhase.Playing -> PlayStep(state = state, onReact = onReact, onNext = onNext)

                    HonestPhase.Summary -> state.summary?.let { summary ->
                        SummaryStep(summary = summary, onPlayAgain = onStart, onChangeLength = onChangeLength, onBack = onBack)
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun HonestPlayingPreview() {
    val round = DealConfessionsUseCase(InMemoryConfessionRepository(), SessionAudienceRepository(), Random(1))(size = 3)
    MoralHazardTheme(darkTheme = true) {
        HonestContent(
            state = HonestUiState(phase = HonestPhase.Playing, packSize = 38, round = round),
            onBack = {},
            onSelectLength = {},
            onStart = {},
            onReact = {},
            onNext = {},
            onChangeLength = {},
        )
    }
}

@Preview
@Composable
private fun HonestSetupPreview() {
    MoralHazardTheme(darkTheme = true) {
        HonestContent(
            state = HonestUiState(packSize = 38),
            onBack = {},
            onSelectLength = {},
            onStart = {},
            onReact = {},
            onNext = {},
            onChangeLength = {},
        )
    }
}
