package com.neteinstein.moralhazard.feature.dilemma.ui.screens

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
import com.neteinstein.moralhazard.feature.dilemma.data.InMemoryDilemmaRepository
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Deck
import com.neteinstein.moralhazard.feature.dilemma.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.dilemma.domain.usecase.GetDeckSizesUseCase
import com.neteinstein.moralhazard.feature.dilemma.domain.usecase.StartRoundUseCase
import com.neteinstein.moralhazard.feature.dilemma.ui.DilemmaStrings
import com.neteinstein.moralhazard.feature.dilemma.ui.components.PlayStep
import com.neteinstein.moralhazard.feature.dilemma.ui.components.PortraitStep
import com.neteinstein.moralhazard.feature.dilemma.ui.components.SetupStep
import kotlin.random.Random
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LesserEvilScreen(onBack: () -> Unit, viewModel: LesserEvilViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LesserEvilContent(
        state = state,
        onBack = onBack,
        onToggleDeck = viewModel::toggleDeck,
        onSelectLength = viewModel::selectRoundLength,
        onStart = viewModel::start,
        onChoose = viewModel::choose,
        onRefuse = viewModel::refuse,
        onNext = viewModel::next,
        onChangeDecks = viewModel::backToSetup,
    )
}

@Composable
fun LesserEvilContent(
    state: LesserEvilUiState,
    onBack: () -> Unit,
    onToggleDeck: (Deck) -> Unit,
    onSelectLength: (RoundLength) -> Unit,
    onStart: () -> Unit,
    onChoose: (Int) -> Unit,
    onRefuse: () -> Unit,
    onNext: () -> Unit,
    onChangeDecks: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MhBackground(modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { MhTopBar(title = DilemmaStrings.Title.text(), onBack = onBack) },
        ) { padding ->
            AnimatedContent(
                targetState = state.phase,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.fillMaxSize().padding(padding),
                label = "phase",
            ) { phase ->
                when (phase) {
                    Phase.Setup -> SetupStep(state = state, onToggleDeck = onToggleDeck, onSelectLength = onSelectLength, onStart = onStart)

                    Phase.Playing -> PlayStep(state = state, onChoose = onChoose, onRefuse = onRefuse, onNext = onNext)

                    Phase.Portrait -> state.portrait?.let { portrait ->
                        PortraitStep(
                            portrait = portrait,
                            answers = state.answers,
                            onPlayAgain = onStart,
                            onChangeDecks = onChangeDecks,
                            onBack = onBack,
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun LesserEvilPlayingPreview() {
    val repository = InMemoryDilemmaRepository()
    val round = StartRoundUseCase(repository, SessionAudienceRepository(), Random(1))(Deck.entries.toSet(), size = 3)
    MoralHazardTheme(darkTheme = true) {
        LesserEvilContent(
            state = LesserEvilUiState(
                phase = Phase.Playing,
                deckSizes = GetDeckSizesUseCase(repository, SessionAudienceRepository())(),
                round = round
            ),
            onBack = {},
            onToggleDeck = {},
            onSelectLength = {},
            onStart = {},
            onChoose = {},
            onRefuse = {},
            onNext = {},
            onChangeDecks = {},
        )
    }
}

@Preview
@Composable
private fun LesserEvilSetupPreview() {
    MoralHazardTheme(darkTheme = true) {
        LesserEvilContent(
            state = LesserEvilUiState(deckSizes = GetDeckSizesUseCase(InMemoryDilemmaRepository(), SessionAudienceRepository())()),
            onBack = {},
            onToggleDeck = {},
            onSelectLength = {},
            onStart = {},
            onChoose = {},
            onRefuse = {},
            onNext = {},
            onChangeDecks = {},
        )
    }
}
