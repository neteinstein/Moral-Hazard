package com.neteinstein.moralhazard.feature.yesorno.ui.screens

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
import com.neteinstein.moralhazard.feature.yesorno.data.InMemoryQuestionRepository
import com.neteinstein.moralhazard.feature.yesorno.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.yesorno.domain.usecase.DealQuestionsUseCase
import com.neteinstein.moralhazard.feature.yesorno.ui.YesOrNoStrings
import com.neteinstein.moralhazard.feature.yesorno.ui.components.PlayStep
import com.neteinstein.moralhazard.feature.yesorno.ui.components.SetupStep
import com.neteinstein.moralhazard.feature.yesorno.ui.components.SummaryStep
import kotlin.random.Random
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun YesOrNoScreen(onBack: () -> Unit, viewModel: YesOrNoViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    YesOrNoContent(
        state = state,
        onBack = onBack,
        onSelectLength = viewModel::selectRoundLength,
        onStart = viewModel::start,
        onAnswer = viewModel::answer,
        onAnsweredOutLoud = viewModel::answeredOutLoud,
        onPass = viewModel::pass,
        onNext = viewModel::next,
        onChangeLength = viewModel::backToSetup,
    )
}

@Composable
fun YesOrNoContent(
    state: YesOrNoUiState,
    onBack: () -> Unit,
    onSelectLength: (RoundLength) -> Unit,
    onStart: () -> Unit,
    onAnswer: (Int) -> Unit,
    onAnsweredOutLoud: () -> Unit,
    onPass: () -> Unit,
    onNext: () -> Unit,
    onChangeLength: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MhBackground(modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { MhTopBar(title = YesOrNoStrings.Title.text(), onBack = onBack) },
        ) { padding ->
            AnimatedContent(
                targetState = state.phase,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.fillMaxSize().padding(padding),
                label = "phase",
            ) { phase ->
                when (phase) {
                    YesOrNoPhase.Setup -> SetupStep(state = state, onSelectLength = onSelectLength, onStart = onStart)

                    YesOrNoPhase.Playing -> PlayStep(
                        state = state,
                        onAnswer = onAnswer,
                        onAnsweredOutLoud = onAnsweredOutLoud,
                        onPass = onPass,
                        onNext = onNext,
                    )

                    YesOrNoPhase.Summary -> state.summary?.let { summary ->
                        SummaryStep(summary = summary, onPlayAgain = onStart, onChangeLength = onChangeLength, onBack = onBack)
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun YesOrNoPlayingPreview() {
    val round = DealQuestionsUseCase(InMemoryQuestionRepository(), SessionAudienceRepository(), Random(1))(size = 3)
    MoralHazardTheme(darkTheme = true) {
        YesOrNoContent(
            state = YesOrNoUiState(phase = YesOrNoPhase.Playing, packSize = 68, round = round),
            onBack = {},
            onSelectLength = {},
            onStart = {},
            onAnswer = {},
            onAnsweredOutLoud = {},
            onPass = {},
            onNext = {},
            onChangeLength = {},
        )
    }
}

@Preview
@Composable
private fun YesOrNoSetupPreview() {
    MoralHazardTheme(darkTheme = true) {
        YesOrNoContent(
            state = YesOrNoUiState(packSize = 68),
            onBack = {},
            onSelectLength = {},
            onStart = {},
            onAnswer = {},
            onAnsweredOutLoud = {},
            onPass = {},
            onNext = {},
            onChangeLength = {},
        )
    }
}
