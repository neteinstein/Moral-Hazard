package com.neteinstein.moralhazard.feature.incorrect.domain.model

import com.neteinstein.moralhazard.core.i18n.Localized

/** The six kinds of card in the pack. Each has its own strip colour in the UI. */
enum class CardType { Situation, Question, Ranking, Jury, Confession, Dilemma }

/** One printed card. [id] is the number on the physical card (1..272), so players can cross-reference. */
data class Card(val id: Int, val type: CardType, val text: Localized)

/**
 * A way to play (the pack's "dinâmicas"). [voteOptions] are the three things the table can vote after an
 * answer, mildest first: the last one is the "worst" verdict and is what the end-of-round title counts.
 */
data class GameDynamic(
    val id: String,
    val name: Localized,
    val rules: Localized,
    val cardTypes: Set<CardType>,
    val voteOptions: List<Localized>,
    val timerSeconds: Int = DEFAULT_TIMER_SECONDS,
) {
    init {
        require(cardTypes.isNotEmpty()) { "$id: a dynamic needs at least one card type" }
        require(voteOptions.size == VOTE_OPTIONS) { "$id: exactly $VOTE_OPTIONS vote options" }
        require(timerSeconds > 0) { "$id: timer must be positive" }
    }

    companion object {
        const val VOTE_OPTIONS = 3
        const val DEFAULT_TIMER_SECONDS = 30
    }
}

/** What the loser of a round has to do. */
enum class Penalty { Drink, Dare, Silence }
