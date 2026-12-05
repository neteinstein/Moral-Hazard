package com.neteinstein.moralhazard.feature.yesorno.ui.screens

import androidx.lifecycle.ViewModel
import com.neteinstein.moralhazard.feature.yesorno.domain.model.DealtQuestion
import com.neteinstein.moralhazard.feature.yesorno.domain.model.Question
import com.neteinstein.moralhazard.feature.yesorno.domain.model.Response
import com.neteinstein.moralhazard.feature.yesorno.domain.model.RoundLength
import com.neteinstein.moralhazard.feature.yesorno.domain.model.Summary
import com.neteinstein.moralhazard.feature.yesorno.domain.usecase.DealQuestionsUseCase
import com.neteinstein.moralhazard.feature.yesorno.domain.usecase.SummariseUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class YesOrNoPhase { Setup, Playing, Summary }

data class YesOrNoUiState(
    val phase: YesOrNoPhase = YesOrNoPhase.Setup,
    val packSize: Int = 0,
    val roundLength: RoundLength = RoundLength.Medium,
    val round: List<DealtQuestion> = emptyList(),
    val index: Int = 0,
    /** Responses so far; the last one belongs to the current card once the player has answered it. */
    val responses: List<Response> = emptyList(),
    val summary: Summary? = null,
) {
    val current: DealtQuestion? get() = round.getOrNull(index)
    val currentResponse: Response? get() = responses.getOrNull(index)
    val hasAnswered: Boolean get() = currentResponse != null
    val isLast: Boolean get() = index == round.lastIndex
    val cardNumber: Int get() = index + 1
    val progress: Float get() = if (round.isEmpty()) 0f else responses.size.toFloat() / round.size
    val plannedSize: Int get() = roundLength.size?.coerceAtMost(packSize) ?: packSize
}

class YesOrNoViewModel(
    private val deal: DealQuestionsUseCase,
    private val summarise: SummariseUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(YesOrNoUiState(packSize = deal.packSize))
    val state: StateFlow<YesOrNoUiState> = _state.asStateFlow()

    fun selectRoundLength(length: RoundLength) = _state.update { state ->
        if (state.phase != YesOrNoPhase.Setup) state else state.copy(roundLength = length)
    }

    /** Deals a fresh round. Also used for "deal again" from the summary. */
    fun start() = _state.update { state ->
        val round = deal(state.roundLength.size)
        if (round.isEmpty()) {
            state
        } else {
            state.copy(phase = YesOrNoPhase.Playing, round = round, index = 0, responses = emptyList(), summary = null)
        }
    }

    /** Picks answer [answerIndex] on the current card. Ignored on open cards and once the card is answered. */
    fun answer(answerIndex: Int) = respond { question -> question.answers.getOrNull(answerIndex)?.let { Response(question, it) } }

    /** Marks an open card as answered out loud. Ignored on cards with buttons. */
    fun answeredOutLoud() = respond { question -> if (question.isOpen) Response(question, answer = null) else null }

    fun pass() = respond { question -> Response(question, answer = null, passed = true) }

    fun next() = _state.update { state ->
        when {
            state.phase != YesOrNoPhase.Playing || !state.hasAnswered -> state
            state.isLast -> state.copy(phase = YesOrNoPhase.Summary, summary = summarise(state.responses))
            else -> state.copy(index = state.index + 1)
        }
    }

    fun backToSetup() = _state.update { YesOrNoUiState(packSize = it.packSize, roundLength = it.roundLength) }

    private fun respond(build: (Question) -> Response?) = _state.update { state ->
        val response = state.current?.question?.let(build)
        if (state.phase != YesOrNoPhase.Playing || state.hasAnswered ||
            response == null
        ) {
            state
        } else {
            state.copy(responses = state.responses + response)
        }
    }
}
