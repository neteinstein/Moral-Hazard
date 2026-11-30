package com.neteinstein.moralhazard.feature.incorrect.domain.repository

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.incorrect.domain.model.Card
import com.neteinstein.moralhazard.feature.incorrect.domain.model.GameDynamic

interface CardRepository {
    fun cards(): List<Card>

    fun dynamics(): List<GameDynamic>

    /** The pack's ground rules, shown before anyone plays. */
    fun houseRules(): List<Localized>
}
