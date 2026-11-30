package com.neteinstein.moralhazard.feature.incorrect

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.incorrect.domain.model.Card
import com.neteinstein.moralhazard.feature.incorrect.domain.model.CardType
import com.neteinstein.moralhazard.feature.incorrect.domain.model.GameDynamic
import com.neteinstein.moralhazard.feature.incorrect.domain.model.Penalty
import com.neteinstein.moralhazard.feature.incorrect.domain.repository.CardRepository
import com.neteinstein.moralhazard.feature.incorrect.domain.usecase.BuildDeckUseCase
import com.neteinstein.moralhazard.feature.incorrect.domain.usecase.ScoreboardUseCase
import com.neteinstein.moralhazard.feature.incorrect.ui.screens.IncorrectStep
import com.neteinstein.moralhazard.feature.incorrect.ui.screens.IncorrectUiState
import com.neteinstein.moralhazard.feature.incorrect.ui.screens.IncorrectViewModel
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class IncorrectViewModelTest {
    private val scheduler = TestCoroutineScheduler()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher(scheduler))

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun startsOnModeSelectWithFirstDynamicPicked() {
        val state = viewModel().state.value
        assertEquals(IncorrectStep.Mode, state.step)
        assertEquals("situations", state.dynamicId)
        assertEquals(mapOf(CardType.Situation to 3, CardType.Jury to 2), state.typeCounts)
    }

    @Test
    fun playersCanBeAddedRenamedAndRemovedWithinLimits() {
        val viewModel = viewModel()
        viewModel.choosePhoneMode()
        assertEquals(IncorrectStep.Players, viewModel.state.value.step)

        repeat(20) { viewModel.addPlayer() }
        assertEquals(IncorrectUiState.MAX_PLAYERS, viewModel.state.value.players.size)

        repeat(20) { viewModel.removePlayer(0) }
        assertEquals(IncorrectUiState.MIN_PLAYERS, viewModel.state.value.players.size)

        viewModel.renamePlayer(1, "x".repeat(50))
        viewModel.renamePlayer(9, "ignored")
        assertEquals(IncorrectUiState.MAX_NAME_LENGTH, viewModel.state.value.players[1].length)
    }

    @Test
    fun setupOnlyDealsTheDynamicsTypesThatAreSwitchedOn() {
        val viewModel = viewModel()
        viewModel.choosePhoneMode()
        viewModel.confirmPlayers()
        viewModel.selectDynamic("mixed")
        viewModel.selectDynamic("unknown") // ignored
        viewModel.confirmDynamic()
        assertEquals(IncorrectStep.Setup, viewModel.state.value.step)
        assertEquals(5, viewModel.state.value.playableCount)

        viewModel.toggleType(CardType.Jury)
        assertEquals(3, viewModel.state.value.playableCount)
        viewModel.toggleType(CardType.Situation)
        assertFalse(viewModel.state.value.canStart)
        viewModel.startGame() // ignored: nothing to deal
        assertEquals(IncorrectStep.Setup, viewModel.state.value.step)

        viewModel.toggleType(CardType.Jury)
        viewModel.selectPenalty(Penalty.Silence)
        viewModel.startGame()
        val state = viewModel.state.value
        assertEquals(IncorrectStep.Play, state.step)
        assertEquals(Penalty.Silence, state.penalty)
        assertTrue(state.deck.all { it.type == CardType.Jury })
    }

    @Test
    fun votesAreCappedAtEveryoneButTheAnsweringPlayer() {
        val viewModel = playing(players = 3)
        viewModel.vote(2)
        viewModel.vote(2)
        viewModel.vote(0) // ignored: both other players have voted
        assertEquals(listOf(0, 0, 2), viewModel.state.value.votes)
        assertTrue(viewModel.state.value.votingClosed)

        viewModel.clearVotes()
        assertEquals(0, viewModel.state.value.votesCast)
        viewModel.vote(7) // ignored: no such option
        assertEquals(0, viewModel.state.value.votesCast)
    }

    @Test
    fun nextCardBanksVotesAndRotatesTurnsPassKeepsTheSamePlayer() {
        val viewModel = playing(players = 2)
        viewModel.vote(2)
        viewModel.nextCard()
        var state = viewModel.state.value
        assertEquals(1, state.currentPlayer)
        assertEquals(listOf(0, 0, 1), state.tallies[0])
        assertEquals(0, state.votesCast)

        viewModel.vote(1)
        viewModel.passCard() // skipped: votes dropped, same player
        state = viewModel.state.value
        assertEquals(1, state.currentPlayer)
        assertEquals(listOf(0, 0, 0), state.tallies[1])
        assertEquals(2, state.deckIndex)
    }

    @Test
    fun runningOutOfCardsEndsTheRoundWithAScoreboard() {
        val viewModel = playing(players = 2)
        viewModel.vote(2)
        viewModel.nextCard()
        viewModel.nextCard()
        viewModel.vote(2)
        viewModel.nextCard() // last of the three Situation cards

        val state = viewModel.state.value
        assertEquals(IncorrectStep.Results, state.step)
        val board = assertNotNull(state.scoreboard)
        assertEquals(listOf(0), board.worstPlayers)
        assertEquals(listOf(0, 0, 2), board.rows.first().votes)

        viewModel.playAgain()
        assertEquals(IncorrectStep.Play, viewModel.state.value.step)
        assertNull(viewModel.state.value.scoreboard)
        assertEquals(listOf(0, 0, 0), viewModel.state.value.tallies[0])
    }

    @Test
    fun finishingEarlyBanksTheCurrentVotes() {
        val viewModel = playing(players = 2)
        viewModel.vote(1)
        viewModel.finishRound()
        val board = assertNotNull(viewModel.state.value.scoreboard)
        assertEquals(listOf(0, 1, 0), board.rows.first { it.player == 0 }.votes)
        assertTrue(board.worstPlayers.isEmpty())

        viewModel.changeDynamic()
        assertEquals(IncorrectStep.Dynamics, viewModel.state.value.step)
    }

    @Test
    fun timerCountsDownAndStopsWhenTheCardChanges() = runTest(scheduler) {
        val viewModel = playing(players = 2)
        assertEquals(10, viewModel.state.value.secondsLeft)

        viewModel.startTimer()
        assertTrue(viewModel.state.value.timerRunning)
        advanceTimeBy(3_500)
        assertEquals(7, viewModel.state.value.secondsLeft)

        viewModel.nextCard()
        runCurrent()
        assertFalse(viewModel.state.value.timerRunning)
        assertEquals(10, viewModel.state.value.secondsLeft)
        advanceTimeBy(5_000)
        assertEquals(10, viewModel.state.value.secondsLeft)

        viewModel.startTimer()
        advanceTimeBy(11_000)
        assertEquals(0, viewModel.state.value.secondsLeft)
        assertFalse(viewModel.state.value.timerRunning)
    }

    @Test
    fun backWalksTheStepsAndReportsTheFirstScreen() {
        val viewModel = playing(players = 2)
        assertTrue(viewModel.back())
        assertEquals(IncorrectStep.Setup, viewModel.state.value.step)
        assertTrue(viewModel.back())
        assertEquals(IncorrectStep.Dynamics, viewModel.state.value.step)
        assertTrue(viewModel.back())
        assertEquals(IncorrectStep.Players, viewModel.state.value.step)
        assertTrue(viewModel.back())
        assertEquals(IncorrectStep.Mode, viewModel.state.value.step)
        assertFalse(viewModel.back())
    }

    @Test
    fun offlineReaderFiltersWrapsAndShuffles() {
        val viewModel = viewModel()
        viewModel.chooseOfflineMode()
        var state = viewModel.state.value
        assertEquals(IncorrectStep.Reader, state.step)
        assertEquals(5, state.readerDeck.size)

        viewModel.readerPrevious()
        assertEquals(4, viewModel.state.value.readerIndex)
        viewModel.readerNext()
        assertEquals(0, viewModel.state.value.readerIndex)

        viewModel.toggleReaderType(CardType.Situation)
        state = viewModel.state.value
        assertEquals(2, state.readerDeck.size)
        assertTrue(state.readerDeck.all { it.type == CardType.Jury })

        viewModel.toggleReaderType(CardType.Jury)
        assertNull(viewModel.state.value.readerCard)
        viewModel.readerNext() // no cards: stays put
        assertEquals(0, viewModel.state.value.readerIndex)

        viewModel.toggleReaderType(CardType.Jury)
        viewModel.readerNext()
        viewModel.readerShuffle()
        assertEquals(0, viewModel.state.value.readerIndex)
        assertTrue(viewModel.back())
        assertEquals(IncorrectStep.Mode, viewModel.state.value.step)
    }

    /** A game already on the Play step with the Situation-only dynamic (3 cards). */
    private fun playing(players: Int): IncorrectViewModel = viewModel().apply {
        choosePhoneMode()
        while (state.value.players.size > players) removePlayer(0)
        confirmPlayers()
        selectDynamic("situations")
        confirmDynamic()
        startGame()
    }

    private fun viewModel() = IncorrectViewModel(
        repository = FakeRepository,
        buildDeck = BuildDeckUseCase(FakeRepository, Random(1)),
        rankPlayers = ScoreboardUseCase(),
    )

    private object FakeRepository : CardRepository {
        override fun cards() = listOf(
            Card(1, CardType.Situation, Localized("s1")),
            Card(2, CardType.Situation, Localized("s2")),
            Card(3, CardType.Situation, Localized("s3")),
            Card(4, CardType.Jury, Localized("j1")),
            Card(5, CardType.Jury, Localized("j2")),
        )

        override fun dynamics() = listOf(
            dynamic("situations", setOf(CardType.Situation)),
            dynamic("mixed", setOf(CardType.Situation, CardType.Jury)),
        )

        override fun houseRules() = listOf(Localized("be nice-ish"))

        private fun dynamic(id: String, types: Set<CardType>) =
            GameDynamic(id, Localized(id), Localized(id), types, List(GameDynamic.VOTE_OPTIONS) { Localized("v$it") }, timerSeconds = 10)
    }
}
