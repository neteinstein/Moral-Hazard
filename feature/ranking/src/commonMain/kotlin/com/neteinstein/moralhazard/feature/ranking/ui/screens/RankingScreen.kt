package com.neteinstein.moralhazard.feature.ranking.ui.screens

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
import com.neteinstein.moralhazard.feature.ranking.data.InMemoryRankingRepository
import com.neteinstein.moralhazard.feature.ranking.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.ranking.domain.usecase.DealRankingsUseCase
import com.neteinstein.moralhazard.feature.ranking.ui.RankingStrings
import com.neteinstein.moralhazard.feature.ranking.ui.components.PlayStep
import com.neteinstein.moralhazard.feature.ranking.ui.components.SetupStep
import com.neteinstein.moralhazard.feature.ranking.ui.components.SummaryStep
import kotlin.random.Random
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RankingScreen(onBack: () -> Unit, viewModel: RankingViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    RankingContent(
        state = state,
        onBack = onBack,
        onSelectLength = viewModel::selectRoundLength,
        onStart = viewModel::start,
        onMove = viewModel::move,
        onLockIn = viewModel::lockIn,
        onNext = viewModel::next,
        onChangeLength = viewModel::backToSetup,
    )
}

@Composable
fun RankingContent(
    state: RankingUiState,
    onBack: () -> Unit,
    onSelectLength: (RoundLength) -> Unit,
    onStart: () -> Unit,
    onMove: (Int, Int) -> Unit,
    onLockIn: () -> Unit,
    onNext: () -> Unit,
    onChangeLength: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MhBackground(modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { MhTopBar(title = RankingStrings.Title.text(), onBack = onBack) },
        ) { padding ->
            AnimatedContent(
                targetState = state.phase,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.fillMaxSize().padding(padding),
                label = "phase",
            ) { phase ->
                when (phase) {
                    RankingPhase.Setup -> SetupStep(state = state, onSelectLength = onSelectLength, onStart = onStart)

                    RankingPhase.Playing -> PlayStep(state = state, onMove = onMove, onLockIn = onLockIn, onNext = onNext)

                    RankingPhase.Summary -> state.summary?.let { summary ->
                        SummaryStep(summary = summary, onPlayAgain = onStart, onChangeLength = onChangeLength, onBack = onBack)
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun RankingPlayingPreview() {
    val round = DealRankingsUseCase(InMemoryRankingRepository(), SessionAudienceRepository(), Random(1))(size = 3)
    MoralHazardTheme(darkTheme = true) {
        RankingContent(
            state = RankingUiState(phase = RankingPhase.Playing, packSize = 16, round = round, order = round.first().dealt),
            onBack = {},
            onSelectLength = {},
            onStart = {},
            onMove = { _, _ -> },
            onLockIn = {},
            onNext = {},
            onChangeLength = {},
        )
    }
}
