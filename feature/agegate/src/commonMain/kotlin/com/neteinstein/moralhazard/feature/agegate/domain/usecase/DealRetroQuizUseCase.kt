package com.neteinstein.moralhazard.feature.agegate.domain.usecase

import com.neteinstein.moralhazard.feature.agegate.domain.model.DealtRetroQuestion
import com.neteinstein.moralhazard.feature.agegate.domain.repository.RetroQuizRepository
import kotlin.random.Random

/** Deals the whole quiz: every object once, in a shuffled order, each with its answers shuffled. */
class DealRetroQuizUseCase(
    private val repository: RetroQuizRepository,
    private val random: Random,
) {
    operator fun invoke(): List<DealtRetroQuestion> = repository.questions().shuffled(random).map { question ->
        val answers = (question.decoys + question.answer).shuffled(random)
        DealtRetroQuestion(question.item, answers, correct = answers.indexOf(question.answer))
    }
}
