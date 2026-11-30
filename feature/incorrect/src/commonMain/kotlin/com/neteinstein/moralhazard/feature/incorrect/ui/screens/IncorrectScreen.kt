package com.neteinstein.moralhazard.feature.incorrect.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neteinstein.moralhazard.core.designsystem.ui.components.MhBackground
import com.neteinstein.moralhazard.core.designsystem.ui.components.MhTopBar
import com.neteinstein.moralhazard.core.designsystem.ui.i18n.text
import com.neteinstein.moralhazard.core.designsystem.ui.theme.MoralHazardTheme
import com.neteinstein.moralhazard.feature.incorrect.data.InMemoryCardRepository
import com.neteinstein.moralhazard.feature.incorrect.domain.model.CardType
import com.neteinstein.moralhazard.feature.incorrect.ui.IncorrectStrings
import com.neteinstein.moralhazard.feature.incorrect.ui.components.DynamicsStep
import com.neteinstein.moralhazard.feature.incorrect.ui.components.IncorrectActions
import com.neteinstein.moralhazard.feature.incorrect.ui.components.ModeStep
import com.neteinstein.moralhazard.feature.incorrect.ui.components.PlayStep
import com.neteinstein.moralhazard.feature.incorrect.ui.components.PlayersStep
import com.neteinstein.moralhazard.feature.incorrect.ui.components.ReaderStep
import com.neteinstein.moralhazard.feature.incorrect.ui.components.ResultsStep
import com.neteinstein.moralhazard.feature.incorrect.ui.components.SetupStep
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun IncorrectScreen(onBack: () -> Unit, viewModel: IncorrectViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val actions = remember(viewModel, onBack) {
        IncorrectActions(
            back = { if (!viewModel.back()) onBack() },
            choosePhoneMode = viewModel::choosePhoneMode,
            chooseOfflineMode = viewModel::chooseOfflineMode,
            addPlayer = viewModel::addPlayer,
            removePlayer = viewModel::removePlayer,
            renamePlayer = viewModel::renamePlayer,
            confirmPlayers = viewModel::confirmPlayers,
            selectDynamic = viewModel::selectDynamic,
            confirmDynamic = viewModel::confirmDynamic,
            toggleType = viewModel::toggleType,
            selectPenalty = viewModel::selectPenalty,
            startGame = viewModel::startGame,
            startTimer = viewModel::startTimer,
            vote = viewModel::vote,
            clearVotes = viewModel::clearVotes,
            nextCard = viewModel::nextCard,
            passCard = viewModel::passCard,
            finishRound = viewModel::finishRound,
            playAgain = viewModel::playAgain,
            changeDynamic = viewModel::changeDynamic,
            toggleReaderType = viewModel::toggleReaderType,
            readerNext = viewModel::readerNext,
            readerPrevious = viewModel::readerPrevious,
            readerShuffle = viewModel::readerShuffle,
        )
    }
    IncorrectContent(state = state, actions = actions)
}

/** Stateless: one top bar, then the current step. The top bar's back arrow steps back through the game. */
@Composable
fun IncorrectContent(state: IncorrectUiState, actions: IncorrectActions, modifier: Modifier = Modifier) {
    MhBackground(modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { MhTopBar(title = stepTitle(state.step), onBack = actions.back) },
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                AnimatedContent(
                    targetState = state.step,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "step",
                ) { step ->
                    when (step) {
                        IncorrectStep.Mode -> ModeStep(state, actions)
                        IncorrectStep.Players -> PlayersStep(state, actions)
                        IncorrectStep.Dynamics -> DynamicsStep(state, actions)
                        IncorrectStep.Setup -> SetupStep(state, actions)
                        IncorrectStep.Play -> PlayStep(state, actions)
                        IncorrectStep.Results -> ResultsStep(state, actions)
                        IncorrectStep.Reader -> ReaderStep(state, actions)
                    }
                }
            }
        }
    }
}

@Composable
private fun stepTitle(step: IncorrectStep): String = when (step) {
    IncorrectStep.Mode -> ""
    IncorrectStep.Reader -> IncorrectStrings.ReaderTitle.text()
    else -> IncorrectStrings.PhoneMode.text()
}

@Preview
@Composable
private fun IncorrectContentPreview() {
    val repository = InMemoryCardRepository()
    val dynamic = repository.dynamics().first()
    MoralHazardTheme(darkTheme = true) {
        IncorrectContent(
            state = IncorrectUiState(
                step = IncorrectStep.Play,
                dynamics = repository.dynamics(),
                dynamicId = dynamic.id,
                deck = repository.cards().filter { it.type == CardType.Situation },
                tallies = List(4) { IncorrectUiState.noVotes() },
                secondsLeft = dynamic.timerSeconds,
                votes = listOf(1, 0, 2),
            ),
            actions = IncorrectActions(),
        )
    }
}
