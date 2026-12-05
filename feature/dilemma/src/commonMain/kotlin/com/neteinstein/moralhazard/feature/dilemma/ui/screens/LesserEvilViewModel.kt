package com.neteinstein.moralhazard.feature.dilemma.ui.screens

import androidx.lifecycle.ViewModel
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Answer
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Deck
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Portrait
import com.neteinstein.moralhazard.feature.dilemma.domain.model.RoundCard
import com.neteinstein.moralhazard.feature.dilemma.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.dilemma.domain.usecase.DrawPortraitUseCase
import com.neteinstein.moralhazard.feature.dilemma.domain.usecase.GetDeckSizesUseCase
import com.neteinstein.moralhazard.feature.dilemma.domain.usecase.StartRoundUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class Phase { Setup, Playing, Portrait }

data class LesserEvilUiState(
    val phase: Phase = Phase.Setup,
    val deckSizes: Map<Deck, Int> = emptyMap(),
    val decks: Set<Deck> = Deck.entries.toSet(),
    val roundLength: RoundLength = RoundLength.Medium,
    val round: List<RoundCard> = emptyList(),
    val index: Int = 0,
    /** Answers so far; the last one belongs to the current card once the player has answered it. */
    val answers: List<Answer> = emptyList(),
    val portrait: Portrait? = null,
) {
    val current: RoundCard? get() = round.getOrNull(index)

    /** The answer to the current card, or null while the player is still deciding. */
    val currentAnswer: Answer? get() = answers.getOrNull(index)
    val hasAnswered: Boolean get() = currentAnswer != null
    val isLast: Boolean get() = index == round.lastIndex
    val questionNumber: Int get() = index + 1
    val progress: Float get() = if (round.isEmpty()) 0f else answers.size.toFloat() / round.size

    /** How many dilemmas the chosen decks hold, capped by the round length. */
    val plannedSize: Int get() = decks.sumOf { deckSizes[it] ?: 0 }.let { total -> roundLength.size?.coerceAtMost(total) ?: total }
}

class LesserEvilViewModel(
    private val startRound: StartRoundUseCase,
    private val drawPortrait: DrawPortraitUseCase,
    getDeckSizes: GetDeckSizesUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(LesserEvilUiState(deckSizes = getDeckSizes()))
    val state: StateFlow<LesserEvilUiState> = _state.asStateFlow()

    /** Switches a deck on or off. The last remaining deck can't be switched off. */
    fun toggleDeck(deck: Deck) = _state.update { state ->
        val decks = if (deck in state.decks) state.decks - deck else state.decks + deck
        if (state.phase != Phase.Setup || decks.isEmpty()) state else state.copy(decks = decks)
    }

    fun selectRoundLength(length: RoundLength) = _state.update { state ->
        if (state.phase != Phase.Setup) state else state.copy(roundLength = length)
    }

    /** Deals a fresh round with the chosen decks and length. Also used for "play again" from the portrait. */
    fun start() = _state.update { state ->
        val round = startRound(state.decks, state.roundLength.size)
        if (round.isEmpty()) {
            state
        } else {
            state.copy(phase = Phase.Playing, round = round, index = 0, answers = emptyList(), portrait = null)
        }
    }

    /** Picks option [optionIndex] of the current dilemma. Ignored once the card is answered. */
    fun choose(optionIndex: Int) = answer { card -> card.dilemma.options.getOrNull(optionIndex)?.let { Answer(card.dilemma, it) } }

    /** Declines to choose. Counts as an answer: refusing is also a choice. */
    fun refuse() = answer { card -> Answer(card.dilemma, option = null) }

    fun next() = _state.update { state ->
        when {
            state.phase != Phase.Playing || !state.hasAnswered -> state
            state.isLast -> state.copy(phase = Phase.Portrait, portrait = drawPortrait(state.answers))
            else -> state.copy(index = state.index + 1)
        }
    }

    fun backToSetup() = _state.update { LesserEvilUiState(deckSizes = it.deckSizes, decks = it.decks, roundLength = it.roundLength) }

    private fun answer(build: (RoundCard) -> Answer?) = _state.update { state ->
        val card = state.current
        val answer = card?.let(build)
        if (state.phase != Phase.Playing || state.hasAnswered || answer == null) state else state.copy(answers = state.answers + answer)
    }
}
