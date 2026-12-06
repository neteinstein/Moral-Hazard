package com.neteinstein.moralhazard.feature.judge.ui.screens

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
import com.neteinstein.moralhazard.feature.judge.data.InMemoryCaseRepository
import com.neteinstein.moralhazard.feature.judge.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.judge.domain.model.Side
import com.neteinstein.moralhazard.feature.judge.domain.usecase.DealCasesUseCase
import com.neteinstein.moralhazard.feature.judge.ui.JudgeStrings
import com.neteinstein.moralhazard.feature.judge.ui.components.PlayStep
import com.neteinstein.moralhazard.feature.judge.ui.components.SetupStep
import com.neteinstein.moralhazard.feature.judge.ui.components.SummaryStep
import kotlin.random.Random
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun JudgeScreen(onBack: () -> Unit, viewModel: JudgeViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    JudgeContent(
        state = state,
        onBack = onBack,
        onSelectLength = viewModel::selectRoundLength,
        onStart = viewModel::start,
        onRule = viewModel::rule,
        onRecuse = viewModel::recuse,
        onNext = viewModel::next,
        onChangeLength = viewModel::backToSetup,
    )
}

@Composable
fun JudgeContent(
    state: JudgeUiState,
    onBack: () -> Unit,
    onSelectLength: (RoundLength) -> Unit,
    onStart: () -> Unit,
    onRule: (Side) -> Unit,
    onRecuse: () -> Unit,
    onNext: () -> Unit,
    onChangeLength: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MhBackground(modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { MhTopBar(title = JudgeStrings.Title.text(), onBack = onBack) },
        ) { padding ->
            AnimatedContent(
                targetState = state.phase,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.fillMaxSize().padding(padding),
                label = "phase",
            ) { phase ->
                when (phase) {
                    JudgePhase.Setup -> SetupStep(state = state, onSelectLength = onSelectLength, onStart = onStart)

                    JudgePhase.Playing -> PlayStep(state = state, onRule = onRule, onRecuse = onRecuse, onNext = onNext)

                    JudgePhase.Summary -> state.summary?.let { summary ->
                        SummaryStep(summary = summary, onPlayAgain = onStart, onChangeLength = onChangeLength, onBack = onBack)
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun JudgePlayingPreview() {
    val round = DealCasesUseCase(InMemoryCaseRepository(), SessionAudienceRepository(), Random(1))(size = 3)
    MoralHazardTheme(darkTheme = true) {
        JudgeContent(
            state = JudgeUiState(phase = JudgePhase.Playing, packSize = 40, round = round),
            onBack = {},
            onSelectLength = {},
            onStart = {},
            onRule = {},
            onRecuse = {},
            onNext = {},
            onChangeLength = {},
        )
    }
}

@Preview
@Composable
private fun JudgeSetupPreview() {
    MoralHazardTheme(darkTheme = true) {
        JudgeContent(
            state = JudgeUiState(packSize = 40),
            onBack = {},
            onSelectLength = {},
            onStart = {},
            onRule = {},
            onRecuse = {},
            onNext = {},
            onChangeLength = {},
        )
    }
}
