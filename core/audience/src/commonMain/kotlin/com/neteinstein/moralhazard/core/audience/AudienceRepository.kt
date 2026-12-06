package com.neteinstein.moralhazard.core.audience

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The groups whose cards the players chose to hide. Every game deals only cards about none of them. */
interface AudienceRepository {
    /** Empty means every card is shown. */
    val hidden: StateFlow<Set<Audience>>

    /** Replaces the hidden groups with [groups]. */
    fun setHidden(groups: Set<Audience>)
}

/**
 * Kept in memory on purpose: the players hide groups "for the session", for the people in the room right
 * now, so the next session starts with everything shown and asks again.
 */
class SessionAudienceRepository : AudienceRepository {
    private val _hidden = MutableStateFlow<Set<Audience>>(emptySet())
    override val hidden: StateFlow<Set<Audience>> = _hidden.asStateFlow()

    override fun setHidden(groups: Set<Audience>) {
        _hidden.value = groups.toSet()
    }
}
