package com.neteinstein.moralhazard.feature.agegate.ui.screens

import androidx.lifecycle.ViewModel
import com.neteinstein.moralhazard.feature.agegate.domain.model.Dodge
import com.neteinstein.moralhazard.feature.agegate.domain.model.MinorOption
import com.neteinstein.moralhazard.feature.agegate.domain.model.SHRINK_STEPS
import com.neteinstein.moralhazard.feature.agegate.domain.usecase.ConfirmAdultUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AgeGatePhase {
    /** "Are you an adult?" */
    Ask,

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
) {
    fun attemptsOf(option: MinorOption): Int = attempts[option] ?: 0

    val totalAttempts: Int get() = attempts.values.sum()

    /** A shrinking option is gone after [SHRINK_STEPS] tries. */
    fun isGone(option: MinorOption): Boolean = option.dodge == Dodge.Shrink && attemptsOf(option) >= SHRINK_STEPS
}

class AgeGateViewModel(private val confirmAdult: ConfirmAdultUseCase) : ViewModel() {
    private val _state = MutableStateFlow(AgeGateUiState())
    val state: StateFlow<AgeGateUiState> = _state.asStateFlow()

    fun iAmAnAdult() {
        if (_state.value.phase != AgeGatePhase.Ask) return
        confirmAdult()
        _state.update { it.copy(phase = AgeGatePhase.Admitted) }
    }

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
