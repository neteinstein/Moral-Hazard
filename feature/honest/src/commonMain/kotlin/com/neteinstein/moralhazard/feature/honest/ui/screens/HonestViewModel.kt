package com.neteinstein.moralhazard.feature.honest.ui.screens

import androidx.lifecycle.ViewModel
import com.neteinstein.moralhazard.feature.honest.domain.model.DealtConfession
import com.neteinstein.moralhazard.feature.honest.domain.model.Reaction
import com.neteinstein.moralhazard.feature.honest.domain.model.Response
import com.neteinstein.moralhazard.feature.honest.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.honest.domain.model.Summary
import com.neteinstein.moralhazard.feature.honest.domain.usecase.DealConfessionsUseCase
import com.neteinstein.moralhazard.feature.honest.domain.usecase.SummariseConfessionsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class HonestPhase { Setup, Playing, Summary }

data class HonestUiState(
    val phase: HonestPhase = HonestPhase.Setup,
    val packSize: Int = 0,
    val roundLength: RoundLength = RoundLength.Medium,
    val round: List<DealtConfession> = emptyList(),
    val index: Int = 0,
    val responses: List<Response> = emptyList(),
    val summary: Summary? = null,
) {
    val current: DealtConfession? get() = round.getOrNull(index)
    val currentReaction: Reaction? get() = responses.getOrNull(index)?.reaction
    val hasReacted: Boolean get() = currentReaction != null
    val isLast: Boolean get() = index == round.lastIndex
    val cardNumber: Int get() = index + 1
    val progress: Float get() = if (round.isEmpty()) 0f else responses.size.toFloat() / round.size
    val plannedSize: Int get() = roundLength.size?.coerceAtMost(packSize) ?: packSize
}

class HonestViewModel(
    private val deal: DealConfessionsUseCase,
    private val summarise: SummariseConfessionsUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(HonestUiState(packSize = deal.packSize))
    val state: StateFlow<HonestUiState> = _state.asStateFlow()

    fun selectRoundLength(length: RoundLength) = _state.update { state ->
        if (state.phase != HonestPhase.Setup) state else state.copy(roundLength = length)
    }

    /** Deals a fresh round. Also used for "confess again" from the summary. */
    fun start() = _state.update { state ->
        val round = deal(state.roundLength.size)
        if (round.isEmpty()) {
            state
        } else {
            state.copy(phase = HonestPhase.Playing, round = round, index = 0, responses = emptyList(), summary = null)
        }
    }

    /** Records how the room took the current confession (or that the player passed). Once per card. */
    fun react(reaction: Reaction) = _state.update { state ->
        val card = state.current
        if (state.phase != HonestPhase.Playing || state.hasReacted || card == null) {
            state
        } else {
            state.copy(responses = state.responses + Response(card.confession, reaction))
        }
    }

    fun next() = _state.update { state ->
        when {
            state.phase != HonestPhase.Playing || !state.hasReacted -> state
            state.isLast -> state.copy(phase = HonestPhase.Summary, summary = summarise(state.responses))
            else -> state.copy(index = state.index + 1)
        }
    }

    fun backToSetup() = _state.update { HonestUiState(packSize = it.packSize, roundLength = it.roundLength) }
}
