package com.neteinstein.moralhazard.feature.incorrect.domain.usecase

import com.neteinstein.moralhazard.feature.incorrect.domain.model.Card
import com.neteinstein.moralhazard.feature.incorrect.domain.model.CardType
import com.neteinstein.moralhazard.feature.incorrect.domain.model.PlayerTally
import com.neteinstein.moralhazard.feature.incorrect.domain.model.Scoreboard
import com.neteinstein.moralhazard.feature.incorrect.domain.repository.CardRepository
import kotlin.random.Random

/** Shuffles the cards whose type is in [types]. Used by both the game and the offline reader. */
class BuildDeckUseCase(
    private val repository: CardRepository,
    private val random: Random,
) {
    operator fun invoke(types: Set<CardType>): List<Card> = repository.cards().filter { it.type in types }.shuffled(random)

    /** How many cards of each type exist, for the setup screen's counters. */
    fun countsByType(): Map<CardType, Int> = repository.cards().groupingBy { it.type }.eachCount()
}

/** Ranks players by "worst" votes (then by total votes) and finds who takes the title. */
class ScoreboardUseCase {
    operator fun invoke(tallies: List<PlayerTally>): Scoreboard {
        val rows = tallies.sortedWith(
            compareByDescending<PlayerTally> {
                it.worst
            }.thenByDescending { it.votes.sum() }.thenBy { it.player }
        )
        val top = rows.maxOfOrNull { it.worst } ?: 0
        val worstPlayers = if (top == 0) emptyList() else rows.filter { it.worst == top }.map { it.player }
        return Scoreboard(rows = rows, worstPlayers = worstPlayers)
    }
}
