package com.neteinstein.moralhazard.feature.judge.domain.repository

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.judge.domain.model.Case
import com.neteinstein.moralhazard.feature.judge.domain.model.VerdictCopy

interface CaseRepository {
    fun cases(): List<Case>

    /** Lines the court reads once a ruling is handed down. */
    fun aftermaths(): List<Localized>

    fun verdicts(): VerdictCopy
}
