package com.neteinstein.moralhazard.feature.honest.domain.usecase

import com.neteinstein.moralhazard.feature.honest.domain.model.DealtConfession
import com.neteinstein.moralhazard.feature.honest.domain.model.Reaction
import com.neteinstein.moralhazard.feature.honest.domain.model.Response
import com.neteinstein.moralhazard.feature.honest.domain.model.Summary
import com.neteinstein.moralhazard.feature.honest.domain.repository.ConfessionRepository
import kotlin.random.Random

/** Deals a shuffled round of distinct confessions. */
class DealConfessionsUseCase(
    private val repository: ConfessionRepository,
    private val random: Random,
) {
    val packSize: Int get() = repository.confessions().size

    /** @param size how many cards to deal; null deals the whole pack. */
    operator fun invoke(size: Int?): List<DealtConfession> {
        val pool = repository.confessions().shuffled(random)
        val prompts = repository.roomPrompts()
        return pool.take(size ?: pool.size).map { DealtConfession(it, prompts.random(random)) }
    }
}

/** Turns the room's reactions into a verdict on how honest the player really is. */
class SummariseConfessionsUseCase(private val repository: ConfessionRepository) {
    operator fun invoke(responses: List<Response>): Summary {
        val copy = repository.verdicts()
        val believed = responses.count { it.reaction == Reaction.Believed }
        val doubted = responses.count { it.reaction == Reaction.Doubted }
        val passed = responses.count { it.reaction == Reaction.Passed }
        val made = believed + doubted
        val credibility = if (made == 0) 0f else believed.toFloat() / made
        val passRate = if (responses.isEmpty()) 0f else passed.toFloat() / responses.size
        return Summary(
            total = responses.size,
            believed = believed,
            doubted = doubted,
            passed = passed,
            verdict = when {
                made == 0 || passRate > HALF -> copy.witnessProtection
                credibility >= HONEST_MIN -> copy.brutallyHonest
                credibility >= SINCERE_MIN -> copy.selectivelySincere
                else -> copy.professionalLiar
            },
        )
    }

    private companion object {
        const val HALF = 0.5f
        const val HONEST_MIN = 0.75f
        const val SINCERE_MIN = 0.4f
    }
}
