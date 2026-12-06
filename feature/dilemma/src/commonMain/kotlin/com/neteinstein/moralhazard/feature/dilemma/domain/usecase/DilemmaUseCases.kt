package com.neteinstein.moralhazard.feature.dilemma.domain.usecase

import com.neteinstein.moralhazard.core.audience.AudienceRepository
import com.neteinstein.moralhazard.core.audience.visibleTo
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Answer
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Deck
import com.neteinstein.moralhazard.feature.dilemma.domain.model.MoralValue
import com.neteinstein.moralhazard.feature.dilemma.domain.model.NormLeaning
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Portrait
import com.neteinstein.moralhazard.feature.dilemma.domain.model.RoundCard
import com.neteinstein.moralhazard.feature.dilemma.domain.model.ValueCount
import com.neteinstein.moralhazard.feature.dilemma.domain.model.Verdict
import com.neteinstein.moralhazard.feature.dilemma.domain.model.VerdictCopy
import com.neteinstein.moralhazard.feature.dilemma.domain.repository.DilemmaRepository
import kotlin.random.Random

/**
 * Deals a shuffled round of distinct dilemmas from the chosen [Deck]s, leaving out the ones about groups
 * hidden this session. Options are shuffled too, so the "normative" candidate isn't always in the same spot,
 * and each card gets a reflection question.
 */
class StartRoundUseCase(
    private val repository: DilemmaRepository,
    private val audience: AudienceRepository,
    private val random: Random,
) {
    /** @param size how many dilemmas to deal; null deals every dilemma in the chosen decks. */
    operator fun invoke(decks: Set<Deck>, size: Int?): List<RoundCard> {
        val pool = repository.dilemmas().visibleTo(audience.hidden.value).filter { it.deck in decks }.shuffled(random)
        return pool.take(size ?: pool.size).map { dilemma ->
            RoundCard(
                dilemma = dilemma.copy(options = dilemma.options.shuffled(random)),
                reflection = repository.reflections(dilemma.deck).random(random),
            )
        }
    }
}

/**
 * How many dilemmas each deck holds once the hidden groups' cards are left out, for the setup screen. Every
 * deck is present, even if empty.
 */
class GetDeckSizesUseCase(
    private val repository: DilemmaRepository,
    private val audience: AudienceRepository,
) {
    operator fun invoke(): Map<Deck, Int> {
        val counts = repository.dilemmas().visibleTo(audience.hidden.value).groupingBy { it.deck }.eachCount()
        return Deck.entries.associateWith { counts[it] ?: 0 }
    }
}

/** Turns a round's answers into a portrait: norm leaning, hierarchy of values and how often you dodged. */
class DrawPortraitUseCase(private val repository: DilemmaRepository) {
    operator fun invoke(answers: List<Answer>): Portrait {
        val copy = repository.verdicts()
        val chosen = answers.mapNotNull { answer -> answer.option?.let { answer.dilemma to it } }
        val pickedNorm = chosen.filter { (dilemma, _) ->
            dilemma.deck == Deck.Prejudice && dilemma.hasNorm
        }.map { (_, option) -> option.normative }
        val values = valueCounts(chosen.mapNotNull { (_, option) -> option.value })
        val refused = answers.count { it.refused }
        return Portrait(
            total = answers.size,
            refused = refused,
            norm = normLeaning(pickedNorm, copy),
            values = values,
            valueVerdict = valueVerdict(values, copy),
            refusalVerdict = refusalVerdict(refused, answers.size, copy),
        )
    }

    private fun normLeaning(pickedNorm: List<Boolean>, copy: VerdictCopy): NormLeaning? {
        if (pickedNorm.isEmpty()) return null
        val picked = pickedNorm.count { it }
        val fraction = picked.toFloat() / pickedNorm.size
        val verdict = when {
            fraction <= AGAINST_THE_GRAIN -> copy.againstTheGrain
            fraction < COMFORT_ZONE -> copy.splitDownTheMiddle
            fraction < FACTORY_SETTINGS -> copy.comfortZone
            else -> copy.factorySettings
        }
        return NormLeaning(picked = picked, eligible = pickedNorm.size, verdict = verdict)
    }

    private fun valueCounts(values: List<MoralValue>): List<ValueCount> {
        if (values.isEmpty()) return emptyList()
        val counts = values.groupingBy { it }.eachCount()
        // sortedByDescending is stable, so ties keep the enum's order.
        return MoralValue.entries.map { ValueCount(it, counts[it] ?: 0) }.sortedByDescending { it.count }
    }

    private fun valueVerdict(values: List<ValueCount>, copy: VerdictCopy): Verdict? {
        val top = values.firstOrNull() ?: return null
        val runnerUp = values.getOrNull(1)
        return if (runnerUp != null && runnerUp.count == top.count) copy.torn else copy.values.getValue(top.value)
    }

    private fun refusalVerdict(refused: Int, total: Int, copy: VerdictCopy): Verdict? = when {
        total == 0 || refused == 0 -> null
        refused == total -> copy.conscientiousObjector
        refused.toFloat() / total >= FENCE_SITTER -> copy.fenceSitter
        else -> null
    }

    companion object {
        const val AGAINST_THE_GRAIN = 0.25f
        const val COMFORT_ZONE = 0.6f
        const val FACTORY_SETTINGS = 0.85f
        const val FENCE_SITTER = 0.3f
    }
}
