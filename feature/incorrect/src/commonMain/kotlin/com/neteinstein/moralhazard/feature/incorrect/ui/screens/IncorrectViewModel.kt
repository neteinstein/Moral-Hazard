package com.neteinstein.moralhazard.feature.incorrect.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.incorrect.domain.model.Card
import com.neteinstein.moralhazard.feature.incorrect.domain.model.CardType
import com.neteinstein.moralhazard.feature.incorrect.domain.model.GameDynamic
import com.neteinstein.moralhazard.feature.incorrect.domain.model.Penalty
import com.neteinstein.moralhazard.feature.incorrect.domain.model.PlayerTally
import com.neteinstein.moralhazard.feature.incorrect.domain.model.Scoreboard
import com.neteinstein.moralhazard.feature.incorrect.domain.repository.CardRepository
import com.neteinstein.moralhazard.feature.incorrect.domain.usecase.BuildDeckUseCase
import com.neteinstein.moralhazard.feature.incorrect.domain.usecase.ScoreboardUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Screens of the game. Phone mode: Mode -> Players -> Dynamics -> Setup -> Play -> Results.
 * Offline mode: Mode -> Reader. Everything happens on one phone; nothing leaves the device.
 */
enum class IncorrectStep { Mode, Players, Dynamics, Setup, Play, Results, Reader }

data class IncorrectUiState(
    val step: IncorrectStep = IncorrectStep.Mode,
    val houseRules: List<Localized> = emptyList(),
    val dynamics: List<GameDynamic> = emptyList(),
    val typeCounts: Map<CardType, Int> = emptyMap(),
    /** Raw names as typed; blank means "Player N" in the UI. */
    val players: List<String> = List(DEFAULT_PLAYERS) { "" },
    val dynamicId: String? = null,
    val enabledTypes: Set<CardType> = CardType.entries.toSet(),
    val penalty: Penalty = Penalty.Drink,
    val deck: List<Card> = emptyList(),
    val deckIndex: Int = 0,
    val turn: Int = 0,
    /** Show-of-hands count for the current card, one entry per vote option. */
    val votes: List<Int> = noVotes(),
    val secondsLeft: Int = 0,
    val timerRunning: Boolean = false,
    /** Per-player totals for the round, indexed like [players]. */
    val tallies: List<List<Int>> = emptyList(),
    val scoreboard: Scoreboard? = null,
    val readerTypes: Set<CardType> = CardType.entries.toSet(),
    val readerDeck: List<Card> = emptyList(),
    val readerIndex: Int = 0,
) {
    val dynamic: GameDynamic? get() = dynamics.firstOrNull { it.id == dynamicId }

    /** Card types that will actually be dealt: the ones this dynamic uses, minus any switched off. */
    val playableTypes: Set<CardType> get() = enabledTypes intersect (dynamic?.cardTypes ?: emptySet())
    val playableCount: Int get() = playableTypes.sumOf { typeCounts[it] ?: 0 }
    val canStart: Boolean get() = dynamic != null && playableCount > 0
    val canAddPlayer: Boolean get() = players.size < MAX_PLAYERS
    val canRemovePlayer: Boolean get() = players.size > MIN_PLAYERS

    val currentCard: Card? get() = deck.getOrNull(deckIndex)
    val currentPlayer: Int get() = if (players.isEmpty()) 0 else turn % players.size
    val cardNumber: Int get() = deckIndex + 1

    /** Everyone except whoever is answering votes. */
    val voters: Int get() = (players.size - 1).coerceAtLeast(1)
    val votesCast: Int get() = votes.sum()
    val votingClosed: Boolean get() = votesCast >= voters

    val readerCard: Card? get() = readerDeck.getOrNull(readerIndex)

    companion object {
        const val MIN_PLAYERS = 2
        const val MAX_PLAYERS = 12
        const val DEFAULT_PLAYERS = 4
        const val MAX_NAME_LENGTH = 20

        fun noVotes(): List<Int> = List(GameDynamic.VOTE_OPTIONS) { 0 }
    }
}

class IncorrectViewModel(
    repository: CardRepository,
    private val buildDeck: BuildDeckUseCase,
    private val rankPlayers: ScoreboardUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(
        IncorrectUiState(
            houseRules = repository.houseRules(),
            dynamics = repository.dynamics(),
            typeCounts = buildDeck.countsByType(),
            dynamicId = repository.dynamics().firstOrNull()?.id,
        ),
    )
    val state: StateFlow<IncorrectUiState> = _state.asStateFlow()

    // Lives in viewModelScope, so it is cancelled with the ViewModel when the player leaves the game.
    private var timer: Job? = null

    // Mode

    fun choosePhoneMode() = _state.update { it.copy(step = IncorrectStep.Players) }

    fun chooseOfflineMode() = _state.update {
        it.copy(step = IncorrectStep.Reader, readerDeck = buildDeck(it.readerTypes), readerIndex = 0)
    }

    // Players

    fun addPlayer() = _state.update { if (it.canAddPlayer) it.copy(players = it.players + "") else it }

    fun removePlayer(index: Int) = _state.update {
        if (it.canRemovePlayer && index in it.players.indices) it.copy(players = it.players.filterIndexed { i, _ -> i != index }) else it
    }

    fun renamePlayer(index: Int, name: String) = _state.update {
        if (index !in it.players.indices) {
            it
        } else {
            it.copy(players = it.players.toMutableList().apply { set(index, name.take(IncorrectUiState.MAX_NAME_LENGTH)) })
        }
    }

    fun confirmPlayers() = _state.update { it.copy(step = IncorrectStep.Dynamics) }

    // Dynamics and setup

    fun selectDynamic(id: String) = _state.update { state ->
        if (state.dynamics.any { it.id == id }) state.copy(dynamicId = id) else state
    }

    fun confirmDynamic() = _state.update { if (it.dynamic != null) it.copy(step = IncorrectStep.Setup) else it }

    fun toggleType(type: CardType) = _state.update {
        it.copy(enabledTypes = if (type in it.enabledTypes) it.enabledTypes - type else it.enabledTypes + type)
    }

    fun selectPenalty(penalty: Penalty) = _state.update { it.copy(penalty = penalty) }

    fun startGame() {
        stopTimer()
        _state.update { state ->
            if (!state.canStart) {
                state
            } else {
                state.copy(
                    step = IncorrectStep.Play,
                    deck = buildDeck(state.playableTypes),
                    deckIndex = 0,
                    turn = 0,
                    votes = IncorrectUiState.noVotes(),
                    tallies = List(state.players.size) { IncorrectUiState.noVotes() },
                    scoreboard = null,
                    secondsLeft = state.dynamic?.timerSeconds ?: 0,
                    timerRunning = false,
                )
            }
        }
    }

    // Play

    fun startTimer() {
        val seconds = _state.value.dynamic?.timerSeconds ?: return
        stopTimer()
        _state.update { it.copy(secondsLeft = seconds, timerRunning = true) }
        timer = viewModelScope.launch {
            while (_state.value.secondsLeft > 0) {
                delay(TICK_MS)
                _state.update { it.copy(secondsLeft = (it.secondsLeft - 1).coerceAtLeast(0)) }
            }
            _state.update { it.copy(timerRunning = false) }
        }
    }

    /** One more raised hand for [option]. Ignored once everyone who can vote has voted. */
    fun vote(option: Int) = _state.update {
        if (it.step != IncorrectStep.Play || it.votingClosed || option !in it.votes.indices) {
            it
        } else {
            it.copy(votes = it.votes.toMutableList().apply { set(option, get(option) + 1) })
        }
    }

    fun clearVotes() = _state.update { it.copy(votes = IncorrectUiState.noVotes()) }

    /** Banks this card's votes for the answering player and passes the phone to the next one. */
    fun nextCard() = advance(commitVotes = true, nextPlayer = true)

    /** Skips the card: no votes counted, same player gets another one. */
    fun passCard() = advance(commitVotes = false, nextPlayer = false)

    fun finishRound() {
        stopTimer()
        _state.update { it.withVotesBanked().toResults() }
    }

    // Results

    fun playAgain() = startGame()

    fun changeDynamic() {
        stopTimer()
        _state.update { it.copy(step = IncorrectStep.Dynamics) }
    }

    // Offline reader

    fun toggleReaderType(type: CardType) = _state.update {
        val types = if (type in it.readerTypes) it.readerTypes - type else it.readerTypes + type
        it.copy(readerTypes = types, readerDeck = buildDeck(types), readerIndex = 0)
    }

    fun readerNext() = _state.update { it.copy(readerIndex = wrap(it.readerIndex + 1, it.readerDeck.size)) }

    fun readerPrevious() = _state.update { it.copy(readerIndex = wrap(it.readerIndex - 1, it.readerDeck.size)) }

    fun readerShuffle() = _state.update { it.copy(readerDeck = buildDeck(it.readerTypes), readerIndex = 0) }

    /**
     * Steps back inside the game. Returns false on the first screen, where the caller should leave the game.
     */
    fun back(): Boolean {
        val previous = when (_state.value.step) {
            IncorrectStep.Mode -> return false
            IncorrectStep.Players, IncorrectStep.Reader -> IncorrectStep.Mode
            IncorrectStep.Dynamics -> IncorrectStep.Players
            IncorrectStep.Setup -> IncorrectStep.Dynamics
            IncorrectStep.Play, IncorrectStep.Results -> IncorrectStep.Setup
        }
        stopTimer()
        _state.update { it.copy(step = previous) }
        return true
    }

    private fun advance(commitVotes: Boolean, nextPlayer: Boolean) {
        stopTimer()
        _state.update { state ->
            if (state.step != IncorrectStep.Play) return@update state
            val banked = if (commitVotes) state.withVotesBanked() else state
            if (state.deckIndex + 1 >= state.deck.size) {
                banked.toResults()
            } else {
                banked.copy(
                    deckIndex = state.deckIndex + 1,
                    turn = if (nextPlayer) state.turn + 1 else state.turn,
                    votes = IncorrectUiState.noVotes(),
                    secondsLeft = state.dynamic?.timerSeconds ?: 0,
                )
            }
        }
    }

    private fun IncorrectUiState.withVotesBanked(): IncorrectUiState {
        if (votesCast == 0 || currentPlayer !in tallies.indices) return copy(votes = IncorrectUiState.noVotes())
        val updated = tallies.toMutableList()
        updated[currentPlayer] = tallies[currentPlayer].zip(votes) { total, add -> total + add }
        return copy(tallies = updated, votes = IncorrectUiState.noVotes())
    }

    private fun IncorrectUiState.toResults(): IncorrectUiState = copy(
        step = IncorrectStep.Results,
        timerRunning = false,
        scoreboard = rankPlayers(tallies.mapIndexed { player, votes -> PlayerTally(player, votes) }),
    )

    private fun stopTimer() {
        timer?.cancel()
        timer = null
        if (_state.value.timerRunning) _state.update { it.copy(timerRunning = false) }
    }

    private fun wrap(index: Int, size: Int): Int = if (size == 0) 0 else ((index % size) + size) % size

    private companion object {
        const val TICK_MS = 1_000L
    }
}
