package com.neteinstein.moralhazard.feature.judge.domain.usecase

import com.neteinstein.moralhazard.feature.judge.domain.model.DealtCase
import com.neteinstein.moralhazard.feature.judge.domain.model.Ruling
import com.neteinstein.moralhazard.feature.judge.domain.model.Summary
import com.neteinstein.moralhazard.feature.judge.domain.repository.CaseRepository
import kotlin.random.Random

/** Deals a shuffled docket of distinct cases. */
class DealCasesUseCase(
    private val repository: CaseRepository,
    private val random: Random,
) {
    val packSize: Int get() = repository.cases().size

    /** @param size how many cases to deal; null deals the whole docket. */
    operator fun invoke(size: Int?): List<DealtCase> {
        val pool = repository.cases().shuffled(random)
        val aftermaths = repository.aftermaths()
        return pool.take(size ?: pool.size).map { DealtCase(it, aftermaths.random(random)) }
    }
}

/** Sums up the session: how often the judge actually judged. */
class SummariseRulingsUseCase(private val repository: CaseRepository) {
    operator fun invoke(rulings: List<Ruling>): Summary {
        val copy = repository.verdicts()
        val recused = rulings.count { it.recused }
        val rate = if (rulings.isEmpty()) 1f else recused.toFloat() / rulings.size
        return Summary(
            rulings = rulings,
            recused = recused,
            verdict = when {
                rulings.isNotEmpty() && recused == 0 -> copy.hangingJudge
                rate <= FIRM_HAND_MAX -> copy.firmHand
                rate < 1f -> copy.conflictOfInterest
                else -> copy.recusedForLife
            },
        )
    }

    private companion object {
        const val FIRM_HAND_MAX = 0.25f
    }
}
