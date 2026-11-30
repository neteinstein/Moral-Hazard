package com.neteinstein.moralhazard.feature.incorrect.data

import com.neteinstein.moralhazard.core.i18n.Localized
import com.neteinstein.moralhazard.feature.incorrect.domain.model.Card
import com.neteinstein.moralhazard.feature.incorrect.domain.model.GameDynamic
import com.neteinstein.moralhazard.feature.incorrect.domain.repository.CardRepository

/**
 * The Incorrect Questions pack, in memory. Unlike the other games, this content is imported from the author's
 * own printed pack and deliberately covers sensitive themes (see AGENTS.md "Content").
 */
class InMemoryCardRepository : CardRepository {
    override fun cards(): List<Card> = CARDS

    override fun dynamics(): List<GameDynamic> = DYNAMICS

    override fun houseRules(): List<Localized> = HOUSE_RULES
}
