package com.neteinstein.moralhazard.feature.honest.domain.repository

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.honest.domain.model.Confession
import com.neteinstein.moralhazard.feature.honest.domain.model.VerdictCopy

interface ConfessionRepository {
    fun confessions(): List<Confession>

    /** Lines for the room, asking them to judge the confession they just heard. */
    fun roomPrompts(): List<Localized>

    fun verdicts(): VerdictCopy
}
