package com.neteinstein.moralhazard.feature.agegate.ui.screens

import androidx.lifecycle.ViewModel
import com.neteinstein.moralhazard.feature.agegate.domain.model.DealtRetroQuestion
import com.neteinstein.moralhazard.feature.agegate.domain.model.Dodge
import com.neteinstein.moralhazard.feature.agegate.domain.model.MinorOption
import com.neteinstein.moralhazard.feature.agegate.domain.model.SHRINK_STEPS
import com.neteinstein.moralhazard.feature.agegate.domain.usecase.ConfirmAdultUseCase
import com.neteinstein.moralhazard.feature.agegate.domain.usecase.DealRetroQuizUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AgeGatePhase {
    /** "Are you an adult?" */
    Ask,

    /** "What is this?": old objects, one at a time, until the player names one. */
    Quiz,

    /** Every object of the quiz went unnamed. */
    TooYoung,

    /** The un-winnable dilemma for minors. */
    Minor,

    /** The minor picked the only answer that works. */
    SeeYouLater,

    /** An adult: the app lets them in. */
    Admitted,
}

data class AgeGateUiState(
    val phase: AgeGatePhase = AgeGatePhase.Ask,
    /** How many times each sneaky option has been tried. */
    val attempts: Map<MinorOption, Int> = emptyMap(),
    /** The quiz dealt after "I'm an adult": every object, in order. */
    val quiz: List<DealtRetroQuestion> = emptyList(),
    /** Which object of [quiz] is on screen. */
    val quizIndex: Int = 0,
    /** Wrong answers in this round of the quiz. */
    val misses: Int = 0,
) {
    val currentQuestion: DealtRetroQuestion? get() = quiz.getOrNull(quizIndex)

    fun attemptsOf(option: MinorOption): Int = attempts[option] ?: 0

    val totalAttempts: Int get() = attempts.values.sum()

    /** A shrinking option is gone after [SHRINK_STEPS] tries. */
    fun isGone(option: MinorOption): Boolean = option.dodge == Dodge.Shrink && attemptsOf(option) >= SHRINK_STEPS
}

class AgeGateViewModel(
    private val confirmAdult: ConfirmAdultUseCase,
    private val dealQuiz: DealRetroQuizUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(AgeGateUiState())
    val state: StateFlow<AgeGateUiState> = _state.asStateFlow()

    /** "I'm an adult": prove it. */
    fun iAmAnAdult() = _state.update { if (it.phase == AgeGatePhase.Ask) it.startQuiz() else it }

    /**
     * The player picked answer [index] for the object on screen. Right: they're in, and remembered. Wrong: the
     * next object, or once every object has been missed, [AgeGatePhase.TooYoung].
     */
    fun answer(index: Int) {
        val state = _state.value
        val question = state.currentQuestion
        if (state.phase != AgeGatePhase.Quiz || question == null || index !in question.answers.indices) return
        when {
            index == question.correct -> {
                confirmAdult()
                _state.value = state.copy(phase = AgeGatePhase.Admitted)
            }

            state.quizIndex == state.quiz.lastIndex -> _state.value = state.copy(phase = AgeGatePhase.TooYoung, misses = state.misses + 1)

            else -> _state.value = state.copy(quizIndex = state.quizIndex + 1, misses = state.misses + 1)
        }
    }

    /** "Too young?" Another round, with the objects and answers reshuffled. */
    fun retryQuiz() = _state.update { if (it.phase == AgeGatePhase.TooYoung) it.startQuiz() else it }

    /** "Too young?" "Yes." Off to the page for minors. */
    fun admitTooYoung() = _state.update { if (it.phase == AgeGatePhase.TooYoung) it.copy(phase = AgeGatePhase.Minor) else it }

    private fun AgeGateUiState.startQuiz() = copy(phase = AgeGatePhase.Quiz, quiz = dealQuiz(), quizIndex = 0, misses = 0)

    fun iAmNotAnAdult() = _state.update { if (it.phase == AgeGatePhase.Ask) it.copy(phase = AgeGatePhase.Minor) else it }

    /**
     * The minor tried [option]. Any option that would let them in dodges instead (and the attempt is counted);
     * only [MinorOption.ComeBackAt18] is accepted. There is deliberately no way from here to the app.
     */
    fun choose(option: MinorOption) = _state.update { state ->
        when {
            state.phase != AgeGatePhase.Minor || state.isGone(option) -> state
            option.dodge == Dodge.None -> state.copy(phase = AgeGatePhase.SeeYouLater)
            else -> state.copy(attempts = state.attempts + (option to state.attemptsOf(option) + 1))
        }
    }

    /** Back to the dilemma from the goodbye screen, in case they want to keep trying. It won't help. */
    fun tryAgain() = _state.update { if (it.phase == AgeGatePhase.SeeYouLater) it.copy(phase = AgeGatePhase.Minor) else it }
}
