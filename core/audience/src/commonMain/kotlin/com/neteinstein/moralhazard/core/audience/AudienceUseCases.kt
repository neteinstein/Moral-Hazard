package com.neteinstein.moralhazard.core.audience

import kotlinx.coroutines.flow.StateFlow

/** The groups hidden this session. */
class ObserveHiddenAudienceUseCase(private val repository: AudienceRepository) {
    operator fun invoke(): StateFlow<Set<Audience>> = repository.hidden
}

/** Hides every card about [groups] (and shows the rest again). An empty set shows everything. */
class SetHiddenAudienceUseCase(private val repository: AudienceRepository) {
    operator fun invoke(groups: Set<Audience>) = repository.setHidden(groups)
}
