package com.neteinstein.moralhazard.feature.ranking.domain.repository

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.ranking.domain.model.Ranking
import com.neteinstein.moralhazard.feature.ranking.domain.model.VerdictCopy

interface RankingRepository {
    fun rankings(): List<Ranking>

    /** Lines that ask the player to justify a ranking once it's locked in. */
    fun justifyPrompts(): List<Localized>

    fun verdicts(): VerdictCopy
}
