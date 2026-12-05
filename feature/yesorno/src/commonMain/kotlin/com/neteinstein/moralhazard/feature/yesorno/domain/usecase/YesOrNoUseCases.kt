package com.neteinstein.moralhazard.feature.yesorno.domain.usecase

import com.neteinstein.moralhazard.feature.yesorno.domain.model.DealtQuestion
import com.neteinstein.moralhazard.feature.yesorno.domain.model.Response
import com.neteinstein.moralhazard.feature.yesorno.domain.model.Summary
import com.neteinstein.moralhazard.feature.yesorno.domain.repository.QuestionRepository
import kotlin.random.Random

/** Deals a shuffled round of distinct cards. */
class DealQuestionsUseCase(
    private val repository: QuestionRepository,
    private val random: Random,
) {
    /** How many cards the whole pack holds. */
    val packSize: Int get() = repository.questions().size

    /** @param size how many cards to deal; null deals the whole pack. */
    operator fun invoke(size: Int?): List<DealtQuestion> {
        val pool = repository.questions().shuffled(random)
        val prompts = repository.whyPrompts()
        return pool.take(size ?: pool.size).map { DealtQuestion(it, prompts.random(random)) }
    }
}

/** Turns a round's responses into a summary: how much you answered, how often you said yes, how often you passed. */
class SummariseUseCase(private val repository: QuestionRepository) {
    operator fun invoke(responses: List<Response>): Summary {
        val copy = repository.verdicts()
        val yes = repository.yes()
        val passed = responses.count { it.passed }
        val yesNo = responses.filter { !it.passed && yes in it.question.answers }
        val passRate = if (responses.isEmpty()) 0f else passed.toFloat() / responses.size
        return Summary(
            total = responses.size,
            answered = responses.size - passed,
            passed = passed,
            yes = yesNo.count { it.answer == yes },
            yesNoAnswered = yesNo.size,
            verdict = when {
                passed == 0 -> copy.openBook
                passRate <= MOSTLY_HONEST_MAX -> copy.mostlyHonest
                passRate < 1f -> copy.selectiveMemory
                else -> copy.pleadTheFifth
            },
        )
    }

    private companion object {
        const val MOSTLY_HONEST_MAX = 0.25f
    }
}
