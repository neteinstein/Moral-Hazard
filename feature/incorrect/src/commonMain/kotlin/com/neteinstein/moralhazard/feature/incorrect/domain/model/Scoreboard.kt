package com.neteinstein.moralhazard.feature.incorrect.domain.model

/** Votes a player collected over a round, one count per vote option (mildest first). */
data class PlayerTally(val player: Int, val votes: List<Int>) {
    /** Votes for the last ("worst") option. */
    val worst: Int get() = votes.lastOrNull() ?: 0
}

/**
 * End-of-round standings, worst first. [worstPlayers] holds everyone tied on the most "worst" votes,
 * and is empty when nobody got any.
 */
data class Scoreboard(val rows: List<PlayerTally>, val worstPlayers: List<Int>)
