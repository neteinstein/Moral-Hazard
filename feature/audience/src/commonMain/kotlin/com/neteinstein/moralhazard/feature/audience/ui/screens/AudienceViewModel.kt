package com.neteinstein.moralhazard.feature.audience.ui.screens

import androidx.lifecycle.ViewModel
import com.neteinstein.moralhazard.core.audience.Audience
import com.neteinstein.moralhazard.core.audience.ObserveHiddenAudienceUseCase
import com.neteinstein.moralhazard.core.audience.SetHiddenAudienceUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AudiencePhase {
    /** "Do you want to filter according to your audience?" */
    Ask,

    /** The checklist of groups to hide. */
    Pick,
}

data class AudienceUiState(
    val phase: AudiencePhase = AudiencePhase.Ask,
    /** Opened from Settings to change the choice, rather than asked once the age gate lets the players in. */
    val editing: Boolean = false,
    /** The groups ticked in the checklist. */
    val selected: Set<Audience> = emptySet(),
    /** The choice is saved: the app moves on (to the lobby, or back to Settings). */
    val done: Boolean = false,
) {
    /** Every group the checklist offers, in order. */
    val groups: List<Audience> get() = Audience.entries
}

/**
 * Asks the players whether to hide cards about some groups for the session, then lets them pick which. From
 * Settings ([editing]) it goes straight to the checklist, with the current choice ticked.
 */
class AudienceViewModel(
    observeHidden: ObserveHiddenAudienceUseCase,
    private val setHidden: SetHiddenAudienceUseCase,
    editing: Boolean,
) : ViewModel() {
    private val _state = MutableStateFlow(
        AudienceUiState(
            phase = if (editing) AudiencePhase.Pick else AudiencePhase.Ask,
            editing = editing,
            selected = observeHidden().value,
        ),
    )
    val state: StateFlow<AudienceUiState> = _state.asStateFlow()

    /** "Yes": on to the checklist. */
    fun filter() = _state.update { if (it.phase == AudiencePhase.Ask && !it.done) it.copy(phase = AudiencePhase.Pick) else it }

    /** "No": nothing is hidden this session. */
    fun showEverything() = finish(AudiencePhase.Ask) { emptySet() }

    fun toggle(group: Audience) = _state.update { state ->
        when {
            state.phase != AudiencePhase.Pick || state.done -> state
            group in state.selected -> state.copy(selected = state.selected - group)
            else -> state.copy(selected = state.selected + group)
        }
    }

    fun clear() = _state.update { if (it.phase == AudiencePhase.Pick && !it.done) it.copy(selected = emptySet()) else it }

    /** From the checklist back to the question. Not offered from Settings, which has its own back. */
    fun backToQuestion() = _state.update {
        if (it.phase == AudiencePhase.Pick && !it.editing && !it.done) it.copy(phase = AudiencePhase.Ask) else it
    }

    /** Hides the ticked groups (none ticked shows everything). */
    fun confirm() = finish(AudiencePhase.Pick) { it.selected }

    private fun finish(from: AudiencePhase, hidden: (AudienceUiState) -> Set<Audience>) {
        val state = _state.value
        if (state.phase != from || state.done) return
        setHidden(hidden(state))
        _state.value = state.copy(done = true)
    }
}
