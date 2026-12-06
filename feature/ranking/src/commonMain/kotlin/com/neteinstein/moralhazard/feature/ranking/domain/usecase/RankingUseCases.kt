package com.neteinstein.moralhazard.feature.ranking.domain.usecase

import com.neteinstein.moralhazard.core.audience.AudienceRepository
import com.neteinstein.moralhazard.core.audience.visibleTo
import com.neteinstein.moralhazard.feature.ranking.domain.model.DealtRanking
import com.neteinstein.moralhazard.feature.ranking.domain.model.RankingResult
import com.neteinstein.moralhazard.feature.ranking.domain.model.Summary
import com.neteinstein.moralhazard.feature.ranking.domain.repository.RankingRepository
import kotlin.random.Random

/**
 * Deals a shuffled round of distinct cards, each with its items shuffled too, leaving out the ones about
 * groups hidden this session.
 */
class DealRankingsUseCase(
    private val repository: RankingRepository,
    private val audience: AudienceRepository,
    private val random: Random,
) {
    /** How many cards the pack holds once the hidden groups' cards are left out. */
    val packSize: Int get() = visible().size

    /** @param size how many cards to deal; null deals every card. */
    operator fun invoke(size: Int?): List<DealtRanking> {
        val pool = visible().shuffled(random)
        val prompts = repository.justifyPrompts()
        return pool.take(size ?: pool.size).map { ranking ->
            DealtRanking(ranking, ranking.items.indices.shuffled(random), prompts.random(random))
        }
    }

    private fun visible() = repository.rankings().visibleTo(audience.hidden.value)
}

/** Turns a round's rankings into a summary: how much of what you were dealt you bothered to change. */
class SummariseRankingsUseCase(private val repository: RankingRepository) {
    operator fun invoke(results: List<RankingResult>): Summary {
        val copy = repository.verdicts()
        val places = results.sumOf { it.order.size }
        val rearranged = if (places == 0) 0f else results.sumOf { it.moved }.toFloat() / places
        return Summary(
            results = results,
            rearranged = rearranged,
            verdict = when {
                rearranged == 0f -> copy.asDealt
                rearranged <= LIGHT_TOUCH_MAX -> copy.lightTouch
                rearranged <= STRONG_OPINIONS_MAX -> copy.strongOpinions
                else -> copy.totalOverhaul
            },
        )
    }

    private companion object {
        const val LIGHT_TOUCH_MAX = 1f / 3
        const val STRONG_OPINIONS_MAX = 2f / 3
    }
}
