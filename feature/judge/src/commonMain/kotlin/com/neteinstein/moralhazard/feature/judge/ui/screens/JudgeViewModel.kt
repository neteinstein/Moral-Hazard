package com.neteinstein.moralhazard.feature.judge.ui.screens

import androidx.lifecycle.ViewModel
import com.neteinstein.moralhazard.feature.judge.domain.model.DealtCase
import com.neteinstein.moralhazard.feature.judge.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.judge.domain.model.Ruling
import com.neteinstein.moralhazard.feature.judge.domain.model.Side
import com.neteinstein.moralhazard.feature.judge.domain.model.Summary
import com.neteinstein.moralhazard.feature.judge.domain.usecase.DealCasesUseCase
import com.neteinstein.moralhazard.feature.judge.domain.usecase.SummariseRulingsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class JudgePhase { Setup, Playing, Summary }

data class JudgeUiState(
    val phase: JudgePhase = JudgePhase.Setup,
    val packSize: Int = 0,
    val roundLength: RoundLength = RoundLength.Medium,
    val round: List<DealtCase> = emptyList(),
    val index: Int = 0,
    val rulings: List<Ruling> = emptyList(),
    val summary: Summary? = null,
) {
    val current: DealtCase? get() = round.getOrNull(index)
    val currentRuling: Ruling? get() = rulings.getOrNull(index)
    val hasRuled: Boolean get() = currentRuling != null
    val isLast: Boolean get() = index == round.lastIndex
    val caseNumber: Int get() = index + 1
    val progress: Float get() = if (round.isEmpty()) 0f else rulings.size.toFloat() / round.size
    val plannedSize: Int get() = roundLength.size?.coerceAtMost(packSize) ?: packSize
}

class JudgeViewModel(
    private val deal: DealCasesUseCase,
    private val summarise: SummariseRulingsUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(JudgeUiState(packSize = deal.packSize))
    val state: StateFlow<JudgeUiState> = _state.asStateFlow()

    fun selectRoundLength(length: RoundLength) = _state.update { state ->
        if (state.phase != JudgePhase.Setup) state else state.copy(roundLength = length)
    }

    /** Deals a fresh docket. Also used for "new docket" from the summary. */
    fun start() = _state.update { state ->
        val round = deal(state.roundLength.size)
        if (round.isEmpty()) {
            state
        } else {
            state.copy(phase = JudgePhase.Playing, round = round, index = 0, rulings = emptyList(), summary = null)
        }
    }

    fun rule(side: Side) = record(side)

    fun recuse() = record(null)

    fun next() = _state.update { state ->
        when {
            state.phase != JudgePhase.Playing || !state.hasRuled -> state
            state.isLast -> state.copy(phase = JudgePhase.Summary, summary = summarise(state.rulings))
            else -> state.copy(index = state.index + 1)
        }
    }

    fun backToSetup() = _state.update { JudgeUiState(packSize = it.packSize, roundLength = it.roundLength) }

    private fun record(side: Side?) = _state.update { state ->
        val card = state.current
        if (state.phase != JudgePhase.Playing || state.hasRuled ||
            card == null
        ) {
            state
        } else {
            state.copy(rulings = state.rulings + Ruling(card.case, side))
        }
    }
}
