package com.neteinstein.moralhazard.feature.ranking.ui.screens

import androidx.lifecycle.ViewModel
import com.neteinstein.moralhazard.feature.ranking.domain.model.DealtRanking
import com.neteinstein.moralhazard.feature.ranking.domain.model.RankingResult
import com.neteinstein.moralhazard.feature.ranking.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.ranking.domain.model.Summary
import com.neteinstein.moralhazard.feature.ranking.domain.model.moved
import com.neteinstein.moralhazard.feature.ranking.domain.usecase.DealRankingsUseCase
import com.neteinstein.moralhazard.feature.ranking.domain.usecase.SummariseRankingsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class RankingPhase { Setup, Playing, Summary }

data class RankingUiState(
    val phase: RankingPhase = RankingPhase.Setup,
    val packSize: Int = 0,
    val roundLength: RoundLength = RoundLength.Medium,
    val round: List<DealtRanking> = emptyList(),
    val index: Int = 0,
    /** The current card's working order: indices into its items, first place first. */
    val order: List<Int> = emptyList(),
    /** Locked-in rankings so far; the last one belongs to the current card once it's locked. */
    val results: List<RankingResult> = emptyList(),
    val summary: Summary? = null,
) {
    val current: DealtRanking? get() = round.getOrNull(index)
    val isLocked: Boolean get() = results.size > index
    val isLast: Boolean get() = index == round.lastIndex
    val cardNumber: Int get() = index + 1
    val progress: Float get() = if (round.isEmpty()) 0f else results.size.toFloat() / round.size
    val plannedSize: Int get() = roundLength.size?.coerceAtMost(packSize) ?: packSize
}

class RankingViewModel(
    private val deal: DealRankingsUseCase,
    private val summarise: SummariseRankingsUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(RankingUiState(packSize = deal.packSize))
    val state: StateFlow<RankingUiState> = _state.asStateFlow()

    fun selectRoundLength(length: RoundLength) = _state.update { state ->
        if (state.phase != RankingPhase.Setup) state else state.copy(roundLength = length)
    }

    /** Deals a fresh round. Also used for "deal again" from the summary. */
    fun start() = _state.update { state ->
        val round = deal(state.roundLength.size)
        if (round.isEmpty()) {
            state
        } else {
            state.copy(
                phase = RankingPhase.Playing,
                round = round,
                index = 0,
                order = round.first().dealt,
                results = emptyList(),
                summary = null
            )
        }
    }

    /** Moves the item at place [from] to place [to] on the current card. Ignored once the card is locked. */
    fun move(from: Int, to: Int) = _state.update { state ->
        if (state.phase != RankingPhase.Playing || state.isLocked) state else state.copy(order = state.order.moved(from, to))
    }

    fun lockIn() = _state.update { state ->
        val card = state.current
        if (state.phase != RankingPhase.Playing || state.isLocked || card == null) {
            state
        } else {
            state.copy(results = state.results + RankingResult(card.ranking, card.dealt, state.order))
        }
    }

    fun next() = _state.update { state ->
        when {
            state.phase != RankingPhase.Playing || !state.isLocked -> state
            state.isLast -> state.copy(phase = RankingPhase.Summary, summary = summarise(state.results))
            else -> state.copy(index = state.index + 1, order = state.round[state.index + 1].dealt)
        }
    }

    fun backToSetup() = _state.update { RankingUiState(packSize = it.packSize, roundLength = it.roundLength) }
}
